import type { Response, NextFunction } from "express";
import type { AuthRequest } from "../middleware/auth";
import { Story } from "../models/Story";
import { Types } from "mongoose";

export async function getStories(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const stories = await Story.find({ expiresAt: { $gt: new Date() } })
      .populate("author", "name username avatar")
      .sort({ createdAt: -1 })
      .limit(50);

    const formatted = stories.map((s) => ({
      _id: s._id,
      author: s.author,
      caption: s.caption,
      imageUrl: s.imageUrl,
      backgroundColor: s.backgroundColor,
      viewsCount: s.viewers.length,
      hasViewed: s.viewers.some((v) => v.toString() === userId),
      likesCount: s.likesCount,
      createdAt: s.createdAt,
      expiresAt: s.expiresAt,
    }));

    res.json(formatted);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function createStory(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { caption, imageUrl, backgroundColor } = req.body as {
      caption?: string;
      imageUrl?: string;
      backgroundColor?: string;
    };

    if (!caption?.trim() && !imageUrl?.trim()) {
      res.status(400).json({ message: "Story caption or image is required" });
      return;
    }

    const story = await Story.create({
      author: userId,
      caption: caption?.trim() || "",
      imageUrl: imageUrl?.trim() || "",
      backgroundColor: backgroundColor || "#1463F3",
    });

    await story.populate("author", "name username avatar");

    res.status(201).json({
      _id: story._id,
      author: story.author,
      caption: story.caption,
      imageUrl: story.imageUrl,
      backgroundColor: story.backgroundColor,
      viewsCount: 0,
      hasViewed: false,
      likesCount: 0,
      createdAt: story.createdAt,
      expiresAt: story.expiresAt,
    });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function likeStory(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { storyId } = req.params;

    if (!storyId || !Types.ObjectId.isValid(storyId)) {
      res.status(400).json({ message: "Invalid story ID" });
      return;
    }

    const story = await Story.findByIdAndUpdate(
      storyId,
      { $inc: { likesCount: 1 }, $addToSet: { viewers: userId } },
      { new: true }
    );

    if (!story) {
      res.status(404).json({ message: "Story not found" });
      return;
    }

    res.json({ likesCount: story.likesCount, viewsCount: story.viewers.length });
  } catch (error) {
    res.status(500);
    next(error);
  }
}
