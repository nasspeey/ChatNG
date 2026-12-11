import type { Response, NextFunction } from "express";
import type { AuthRequest } from "../middleware/auth";
import { User } from "../models/User";
import { Types } from "mongoose";

export async function getUsers(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const q = typeof req.query.q === "string" ? req.query.q.trim() : "";

    const currentUser = await User.findById(userId).select("friends blockedUsers");
    const friendSet = new Set((currentUser?.friends ?? []).map((id) => id.toString()));
    const blockedSet = new Set((currentUser?.blockedUsers ?? []).map((id) => id.toString()));

    const filter: any = { _id: { $ne: userId } };
    if (q) {
      filter.$or = [
        { name: { $regex: q, $options: "i" } },
        { username: { $regex: q, $options: "i" } },
        { email: { $regex: q, $options: "i" } },
      ];
    }

    const users = await User.find(filter)
      .select("name username email avatar bio lastSeen privacySettings")
      .limit(50);

    const visibleUsers = users
      .filter((u) => !blockedSet.has(u._id.toString()))
      .map((u) => ({
        _id: u._id,
        name: u.name,
        username: u.username,
        email: u.email,
        avatar: u.avatar,
        bio: u.bio,
        lastSeen: u.lastSeen,
        isFriend: friendSet.has(u._id.toString()),
      }));

    res.json(visibleUsers);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function updateProfile(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const { name, username, bio, avatar, phone } = req.body as {
      name?: string;
      username?: string;
      bio?: string;
      avatar?: string;
      phone?: string;
    };

    const updates: Record<string, any> = {};
    if (name !== undefined && name.trim()) updates.name = name.trim();
    if (username !== undefined && username.trim()) {
      updates.username = username.trim().toLowerCase().replace(/^@/, "");
    }
    if (bio !== undefined) updates.bio = bio.trim();
    if (avatar !== undefined) updates.avatar = avatar.trim();
    if (phone !== undefined) updates.phone = phone.trim();

    const user = await User.findByIdAndUpdate(req.userId, updates, { new: true });
    if (!user) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    res.json({
      _id: user._id,
      name: user.name,
      username: user.username,
      email: user.email,
      avatar: user.avatar,
      bio: user.bio,
      phone: user.phone,
      postsCount: user.postsCount,
      followersCount: user.followersCount,
      friendsCount: user.friends.length,
      lastSeen: user.lastSeen,
      themeMode: user.themeMode,
      privacySettings: user.privacySettings,
      notificationSettings: user.notificationSettings,
    });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function updateSettings(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const { themeMode, privacySettings, notificationSettings } = req.body as {
      themeMode?: "light" | "dark";
      privacySettings?: Record<string, any>;
      notificationSettings?: Record<string, any>;
    };

    const user = await User.findById(req.userId);
    if (!user) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    if (themeMode === "light" || themeMode === "dark") {
      user.themeMode = themeMode;
    }
    if (privacySettings) {
      user.privacySettings = { ...user.privacySettings, ...privacySettings };
    }
    if (notificationSettings) {
      user.notificationSettings = { ...user.notificationSettings, ...notificationSettings };
    }

    await user.save();

    res.json({
      themeMode: user.themeMode,
      privacySettings: user.privacySettings,
      notificationSettings: user.notificationSettings,
    });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function getBlockedUsers(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const user = await User.findById(req.userId).populate(
      "blockedUsers",
      "name username email avatar"
    );
    res.json(user?.blockedUsers ?? []);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function toggleBlockUser(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const targetId = req.params.userId;
    if (!targetId || !Types.ObjectId.isValid(targetId)) {
      res.status(400).json({ message: "Invalid user ID" });
      return;
    }

    const user = await User.findById(req.userId);
    if (!user) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    const isBlocked = user.blockedUsers.some((id) => id.toString() === targetId);
    if (isBlocked) {
      user.blockedUsers = user.blockedUsers.filter((id) => id.toString() !== targetId);
    } else {
      user.blockedUsers.push(new Types.ObjectId(targetId));
    }
    await user.save();

    res.json({ blocked: !isBlocked });
  } catch (error) {
    res.status(500);
    next(error);
  }
}
