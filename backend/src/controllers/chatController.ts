import type { NextFunction, Response } from "express";
import type { AuthRequest } from "../middleware/auth";
import { Chat } from "../models/Chat";
import { Types } from "mongoose";

function formatChatForUser(chat: any, userId: string) {
  if (chat.isGroup) {
    return {
      _id: chat._id,
      isGroup: true,
      groupName: chat.groupName,
      groupDescription: chat.groupDescription,
      groupAvatar: chat.groupAvatar,
      memberCount: chat.participants?.length ?? 0,
      participant: null,
      lastMessage: chat.lastMessage,
      lastMessageAt: chat.lastMessageAt,
      createdAt: chat.createdAt,
    };
  }

  const otherParticipant = chat.participants.find((p: any) => p._id.toString() !== userId);
  return {
    _id: chat._id,
    isGroup: false,
    groupName: "",
    groupDescription: "",
    groupAvatar: "",
    memberCount: chat.participants?.length ?? 2,
    participant: otherParticipant ?? null,
    lastMessage: chat.lastMessage,
    lastMessageAt: chat.lastMessageAt,
    createdAt: chat.createdAt,
  };
}

export async function getChats(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const typeFilter = typeof req.query.type === "string" ? req.query.type : "all";

    const query: any = { participants: userId };
    if (typeFilter === "groups") query.isGroup = true;
    if (typeFilter === "direct") query.isGroup = false;

    const chats = await Chat.find(query)
      .populate("participants", "name username email avatar lastSeen")
      .populate({
        path: "lastMessage",
        populate: { path: "sender", select: "name avatar" },
      })
      .sort({ lastMessageAt: -1 });

    res.json(chats.map((chat) => formatChatForUser(chat, userId)));
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function getOrCreateChat(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { participantId } = req.params;

    if (!participantId || !Types.ObjectId.isValid(participantId)) {
      res.status(400).json({ message: "Invalid participant ID" });
      return;
    }

    if (userId === participantId) {
      res.status(400).json({ message: "Cannot create chat with yourself" });
      return;
    }

    let chat = await Chat.findOne({
      isGroup: false,
      participants: { $all: [userId, participantId], $size: 2 },
    })
      .populate("participants", "name username email avatar lastSeen")
      .populate("lastMessage");

    if (!chat) {
      const newChat = new Chat({ isGroup: false, participants: [userId, participantId] });
      await newChat.save();
      chat = await newChat.populate("participants", "name username email avatar lastSeen");
    }

    res.json(formatChatForUser(chat, userId));
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function discoverGroups(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const groups = await Chat.find({ isGroup: true })
      .populate("lastMessage")
      .sort({ lastMessageAt: -1 });

    const formatted = groups.map((g) => ({
      _id: g._id,
      isGroup: true,
      groupName: g.groupName,
      groupDescription: g.groupDescription,
      groupAvatar: g.groupAvatar,
      memberCount: g.participants.length,
      isMember: g.participants.some((p) => p.toString() === userId),
      lastMessage: g.lastMessage,
      lastMessageAt: g.lastMessageAt,
    }));

    res.json(formatted);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function createGroup(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { name, description, avatar, memberIds } = req.body as {
      name?: string;
      description?: string;
      avatar?: string;
      memberIds?: string[];
    };

    if (!name?.trim()) {
      res.status(400).json({ message: "Group name is required" });
      return;
    }

    const validMembers = (memberIds ?? []).filter((id) => Types.ObjectId.isValid(id));
    const participantIds = Array.from(new Set([userId, ...validMembers])).map(
      (id) => new Types.ObjectId(id)
    );

    const group = await Chat.create({
      isGroup: true,
      groupName: name.trim(),
      groupDescription: description?.trim() || "ChatNG Community Group",
      groupAvatar:
        avatar ||
        `https://ui-avatars.com/api/?name=${encodeURIComponent(name.trim())}&background=1463F3&color=fff&size=200`,
      admins: [new Types.ObjectId(userId)],
      participants: participantIds,
    });

    res.status(201).json(formatChatForUser(group, userId));
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function joinGroup(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { chatId } = req.params;

    if (!chatId || !Types.ObjectId.isValid(chatId)) {
      res.status(400).json({ message: "Invalid group ID" });
      return;
    }

    const group = await Chat.findOneAndUpdate(
      { _id: chatId, isGroup: true },
      { $addToSet: { participants: userId } },
      { new: true }
    );

    if (!group) {
      res.status(404).json({ message: "Group not found" });
      return;
    }

    res.json(formatChatForUser(group, userId));
  } catch (error) {
    res.status(500);
    next(error);
  }
}
