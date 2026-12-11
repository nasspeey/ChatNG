import { Server as SocketServer } from "socket.io";
import { Server as HttpServer } from "http";
import { Types } from "mongoose";
import { verifyAuthToken } from "./authToken";
import { Message } from "../models/Message";
import { Chat } from "../models/Chat";
import { User } from "../models/User";

// Multi-connection presence map: userId -> Set<socketId>
export const onlineUsers: Map<string, Set<string>> = new Map();
let ioInstance: SocketServer | null = null;

export function getIO(): SocketServer | null {
  return ioInstance;
}

export const initializeSocket = (httpServer: HttpServer) => {
  const io = new SocketServer(httpServer, {
    cors: { origin: "*" },
  });
  ioInstance = io;

  io.use(async (socket, next) => {
    const rawToken =
      (socket.handshake.auth?.token as string | undefined) ||
      (socket.handshake.query?.token as string | undefined);
    const token = rawToken?.replace(/^Bearer\s+/i, "").trim();

    if (!token) return next(new Error("Authentication error"));

    const verified = verifyAuthToken(token);
    if (!verified) return next(new Error("Invalid or expired token"));

    const user = await User.findById(verified.sub).select("_id privacySettings");
    if (!user) return next(new Error("User not found"));

    socket.data.userId = user._id.toString();
    socket.data.showOnlineStatus = user.privacySettings?.showOnlineStatus ?? true;
    next();
  });

  io.on("connection", (socket) => {
    const userId = socket.data.userId as string;

    socket.emit("online-users", { userIds: Array.from(onlineUsers.keys()) });

    const existingSockets = onlineUsers.get(userId) ?? new Set<string>();
    const wasOffline = existingSockets.size === 0;
    existingSockets.add(socket.id);
    onlineUsers.set(userId, existingSockets);

    if (wasOffline && socket.data.showOnlineStatus) {
      socket.broadcast.emit("user-online", { userId });
    }

    socket.join(`user:${userId}`);

    socket.on("join-chat", (chatId: string) => {
      if (typeof chatId === "string" && Types.ObjectId.isValid(chatId)) {
        socket.join(`chat:${chatId}`);
      }
    });

    socket.on("leave-chat", (chatId: string) => {
      if (typeof chatId === "string" && Types.ObjectId.isValid(chatId)) {
        socket.leave(`chat:${chatId}`);
      }
    });

    socket.on(
      "send-message",
      async (data: { chatId: string; text?: string; imageUrl?: string }) => {
        try {
          const { chatId, text, imageUrl } = data;
          const trimmedText = typeof text === "string" ? text.trim() : "";
          const trimmedImage = typeof imageUrl === "string" ? imageUrl.trim() : "";

          if (!chatId || !Types.ObjectId.isValid(chatId) || (!trimmedText && !trimmedImage)) {
            socket.emit("socket-error", { message: "Invalid chat ID or empty message" });
            return;
          }

          const chat = await Chat.findOne({ _id: chatId, participants: userId });
          if (!chat) {
            socket.emit("socket-error", { message: "Chat not found" });
            return;
          }

          const message = await Message.create({
            chat: new Types.ObjectId(chatId),
            sender: new Types.ObjectId(userId),
            text: trimmedText,
            imageUrl: trimmedImage,
            readBy: [new Types.ObjectId(userId)],
          });

          chat.lastMessage = message._id;
          chat.lastMessageAt = new Date();
          await chat.save();

          await message.populate("sender", "name username avatar");

          io.to(`chat:${chatId}`).emit("new-message", message);
          for (const participantId of chat.participants) {
            io.to(`user:${participantId}`).emit("new-message", message);
          }
        } catch {
          socket.emit("socket-error", { message: "Failed to send message" });
        }
      }
    );

    socket.on("typing", async (data: { chatId: string; isTyping: boolean }) => {
      if (!data?.chatId || !Types.ObjectId.isValid(data.chatId)) return;
      const typingPayload = {
        userId,
        chatId: data.chatId,
        isTyping: Boolean(data.isTyping),
      };

      socket.to(`chat:${data.chatId}`).emit("typing", typingPayload);
      try {
        const chat = await Chat.findById(data.chatId).select("participants");
        if (chat) {
          for (const p of chat.participants) {
            if (p.toString() !== userId) {
              socket.to(`user:${p.toString()}`).emit("typing", typingPayload);
            }
          }
        }
      } catch {
        // non-critical
      }
    });

    socket.on("disconnect", async () => {
      const sockets = onlineUsers.get(userId);
      if (sockets) {
        sockets.delete(socket.id);
        if (sockets.size === 0) {
          onlineUsers.delete(userId);
          await User.findByIdAndUpdate(userId, { lastSeen: new Date() }).catch(() => {});
          socket.broadcast.emit("user-offline", { userId });
        }
      }
    });
  });

  return io;
};
