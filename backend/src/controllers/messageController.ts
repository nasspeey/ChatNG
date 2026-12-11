import type { Response, NextFunction } from "express";
import type { AuthRequest } from "../middleware/auth";
import { Message } from "../models/Message";
import { Chat } from "../models/Chat";
import { Types } from "mongoose";
import { getIO } from "../utils/socket";

export async function getMessages(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { chatId } = req.params;

    if (!chatId || !Types.ObjectId.isValid(chatId)) {
      res.status(400).json({ message: "Invalid chat ID" });
      return;
    }

    const chat = await Chat.findOne({ _id: chatId, participants: userId });
    if (!chat) {
      res.status(404).json({ message: "Chat not found" });
      return;
    }

    const messages = await Message.find({ chat: chatId })
      .populate("sender", "name username avatar")
      .sort({ createdAt: 1 });

    res.json(messages);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function sendMessageHttp(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { chatId } = req.params;
    const { text, imageUrl } = req.body as { text?: string; imageUrl?: string };

    if (!chatId || !Types.ObjectId.isValid(chatId)) {
      res.status(400).json({ message: "Invalid chat ID" });
      return;
    }

    const trimmedText = text?.trim() || "";
    const trimmedImage = imageUrl?.trim() || "";
    if (!trimmedText && !trimmedImage) {
      res.status(400).json({ message: "Message text or image is required" });
      return;
    }

    const chat = await Chat.findOne({ _id: chatId, participants: userId });
    if (!chat) {
      res.status(404).json({ message: "Chat not found" });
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

    const io = getIO();
    if (io) {
      io.to(`chat:${chatId}`).emit("new-message", message);
      for (const participantId of chat.participants) {
        io.to(`user:${participantId}`).emit("new-message", message);
      }
    }

    res.status(201).json(message);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function markMessagesRead(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { chatId } = req.params;

    if (!chatId || !Types.ObjectId.isValid(chatId)) {
      res.status(400).json({ message: "Invalid chat ID" });
      return;
    }

    await Message.updateMany(
      { chat: chatId, readBy: { $ne: userId } },
      { $addToSet: { readBy: userId } }
    );

    res.json({ success: true });
  } catch (error) {
    res.status(500);
    next(error);
  }
}
