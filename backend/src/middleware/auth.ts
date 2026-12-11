import type { Request, Response, NextFunction } from "express";
import { verifyAuthToken } from "../utils/authToken";
import { User } from "../models/User";

export type AuthRequest = Request & {
  userId?: string;
};

export const protectRoute = async (req: AuthRequest, res: Response, next: NextFunction) => {
  try {
    const authHeader = req.headers.authorization;
    const token = authHeader?.startsWith("Bearer ") ? authHeader.slice(7).trim() : null;

    if (!token) {
      res.status(401).json({ message: "Unauthorized - missing token" });
      return;
    }

    const verified = verifyAuthToken(token);
    if (!verified) {
      res.status(401).json({ message: "Unauthorized - invalid or expired token" });
      return;
    }

    const userExists = await User.exists({ _id: verified.sub });
    if (!userExists) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    req.userId = verified.sub;
    next();
  } catch (error) {
    res.status(500);
    next(error);
  }
};
