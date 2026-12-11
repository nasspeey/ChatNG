import type { NextFunction, Request, Response } from "express";
import type { AuthRequest } from "../middleware/auth";
import { User } from "../models/User";
import { hashPassword, signToken, verifyPassword } from "../utils/authToken";

function buildUsername(name: string, email: string): string {
  const base = (name || email.split("@")[0] || "user")
    .toLowerCase()
    .replace(/[^a-z0-9]/g, "")
    .slice(0, 18);
  const suffix = Math.floor(100 + Math.random() * 900);
  return `${base || "user"}${suffix}`;
}

function sanitizeUser(user: any) {
  return {
    _id: user._id,
    name: user.name,
    username: user.username,
    email: user.email,
    avatar: user.avatar,
    bio: user.bio,
    phone: user.phone,
    postsCount: user.postsCount ?? 0,
    followersCount: user.followersCount ?? 0,
    friendsCount: Array.isArray(user.friends) ? user.friends.length : 0,
    lastSeen: user.lastSeen,
    themeMode: user.themeMode,
    privacySettings: user.privacySettings,
    notificationSettings: user.notificationSettings,
  };
}

export async function register(req: Request, res: Response, next: NextFunction) {
  try {
    const { name, email, password } = req.body as {
      name?: string;
      email?: string;
      password?: string;
    };

    const trimmedName = name?.trim();
    const normalizedEmail = email?.trim().toLowerCase();

    if (!trimmedName || !normalizedEmail || !password || password.length < 6) {
      res.status(400).json({
        message: "Full name, valid email, and password (at least 6 characters) are required",
      });
      return;
    }

    const existing = await User.findOne({ email: normalizedEmail });
    if (existing) {
      res.status(409).json({ message: "An account with this email already exists" });
      return;
    }

    const username = buildUsername(trimmedName, normalizedEmail);
    const avatarSeed = encodeURIComponent(trimmedName);
    const user = await User.create({
      name: trimmedName,
      username,
      email: normalizedEmail,
      passwordHash: hashPassword(password),
      avatar: `https://ui-avatars.com/api/?name=${avatarSeed}&background=1463F3&color=fff&size=200`,
    });

    const token = signToken(user._id.toString());
    res.status(201).json({ token, user: sanitizeUser(user) });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function login(req: Request, res: Response, next: NextFunction) {
  try {
    const { email, password } = req.body as { email?: string; password?: string };
    const normalizedEmail = email?.trim().toLowerCase();

    if (!normalizedEmail || !password) {
      res.status(400).json({ message: "Email and password are required" });
      return;
    }

    const user = await User.findOne({ email: normalizedEmail }).select("+passwordHash");
    if (!user || !verifyPassword(password, user.passwordHash)) {
      res.status(401).json({ message: "Invalid email or password" });
      return;
    }

    user.lastSeen = new Date();
    await user.save();

    const token = signToken(user._id.toString());
    res.json({ token, user: sanitizeUser(user) });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function socialAuth(req: Request, res: Response, next: NextFunction) {
  try {
    const { provider, email, name, avatar } = req.body as {
      provider?: "google" | "apple";
      email?: string;
      name?: string;
      avatar?: string;
    };

    const normalizedEmail = (
      email?.trim() || `${provider || "google"}.demo@chatng.app`
    ).toLowerCase();
    let user = await User.findOne({ email: normalizedEmail });

    if (!user) {
      const displayName = name?.trim() || (provider === "apple" ? "Apple User" : "Google User");
      user = await User.create({
        name: displayName,
        username: buildUsername(displayName, normalizedEmail),
        email: normalizedEmail,
        passwordHash: hashPassword(`${provider}-${Date.now()}-${Math.random()}`),
        avatar:
          avatar ||
          `https://ui-avatars.com/api/?name=${encodeURIComponent(displayName)}&background=1463F3&color=fff&size=200`,
      });
    }

    const token = signToken(user._id.toString());
    res.json({ token, user: sanitizeUser(user) });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function forgotPassword(req: Request, res: Response, next: NextFunction) {
  try {
    const { email } = req.body as { email?: string };
    if (!email?.trim()) {
      res.status(400).json({ message: "Email address is required" });
      return;
    }
    res.json({
      message: "If an account exists for that email, reset instructions have been sent.",
    });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function getMe(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const user = await User.findById(req.userId);
    if (!user) {
      res.status(404).json({ message: "User not found" });
      return;
    }
    res.json(sanitizeUser(user));
  } catch (error) {
    res.status(500);
    next(error);
  }
}
