import type { Response, NextFunction } from "express";
import type { AuthRequest } from "../middleware/auth";
import { User } from "../models/User";
import { FriendRequest } from "../models/FriendRequest";
import { Types } from "mongoose";

export async function getFriends(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const filter = typeof req.query.filter === "string" ? req.query.filter : "all";
    const user = await User.findById(req.userId).populate(
      "friends",
      "name username email avatar bio lastSeen createdAt"
    );

    if (!user) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    let friends = [...(user.friends as any[])];
    if (filter === "recent") {
      friends = friends.reverse();
    }

    res.json(friends);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function getFriendRequests(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const currentUser = await User.findById(userId).select("friends");
    const myFriends = new Set((currentUser?.friends ?? []).map((id) => id.toString()));

    const [incomingDocs, outgoingDocs] = await Promise.all([
      FriendRequest.find({ to: userId, status: "pending" })
        .populate("from", "name username avatar bio friends")
        .sort({ createdAt: -1 }),
      FriendRequest.find({ from: userId, status: "pending" })
        .populate("to", "name username avatar bio friends")
        .sort({ createdAt: -1 }),
    ]);

    const formatWithMutual = (doc: any, userField: "from" | "to") => {
      const other = doc[userField];
      const otherFriends: string[] = (other?.friends ?? []).map((id: any) => id.toString());
      const mutualFriends = otherFriends.filter((id) => myFriends.has(id)).length;
      return {
        _id: doc._id,
        user: other
          ? {
              _id: other._id,
              name: other.name,
              username: other.username,
              avatar: other.avatar,
              bio: other.bio,
            }
          : null,
        mutualFriends,
        status: doc.status,
        createdAt: doc.createdAt,
      };
    };

    res.json({
      incoming: incomingDocs.map((d) => formatWithMutual(d, "from")),
      outgoing: outgoingDocs.map((d) => formatWithMutual(d, "to")),
    });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function sendFriendRequest(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const fromId = req.userId!;
    const { userId: toId } = req.params;

    if (!toId || !Types.ObjectId.isValid(toId)) {
      res.status(400).json({ message: "Invalid user ID" });
      return;
    }
    if (fromId === toId) {
      res.status(400).json({ message: "Cannot send a friend request to yourself" });
      return;
    }

    const [me, target] = await Promise.all([User.findById(fromId), User.findById(toId)]);
    if (!me || !target) {
      res.status(404).json({ message: "User not found" });
      return;
    }

    if (me.friends.some((f) => f.toString() === toId)) {
      res.status(400).json({ message: "Already friends" });
      return;
    }

    const existing = await FriendRequest.findOne({ from: fromId, to: toId });
    if (existing) {
      existing.status = "pending";
      await existing.save();
      res.json(existing);
      return;
    }

    const request = await FriendRequest.create({ from: fromId, to: toId, status: "pending" });
    res.status(201).json(request);
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function acceptFriendRequest(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { requestId } = req.params;

    if (!requestId || !Types.ObjectId.isValid(requestId)) {
      res.status(400).json({ message: "Invalid request ID" });
      return;
    }

    const request = await FriendRequest.findOne({ _id: requestId, to: userId, status: "pending" });
    if (!request) {
      res.status(404).json({ message: "Friend request not found" });
      return;
    }

    request.status = "accepted";
    await request.save();

    await Promise.all([
      User.findByIdAndUpdate(userId, { $addToSet: { friends: request.from } }),
      User.findByIdAndUpdate(request.from, { $addToSet: { friends: userId } }),
    ]);

    res.json({ message: "Friend request accepted", request });
  } catch (error) {
    res.status(500);
    next(error);
  }
}

export async function declineFriendRequest(req: AuthRequest, res: Response, next: NextFunction) {
  try {
    const userId = req.userId!;
    const { requestId } = req.params;

    if (!requestId || !Types.ObjectId.isValid(requestId)) {
      res.status(400).json({ message: "Invalid request ID" });
      return;
    }

    const request = await FriendRequest.findOne({
      _id: requestId,
      $or: [{ to: userId }, { from: userId }],
      status: "pending",
    });

    if (!request) {
      res.status(404).json({ message: "Friend request not found" });
      return;
    }

    request.status = "declined";
    await request.save();

    res.json({ message: "Friend request declined" });
  } catch (error) {
    res.status(500);
    next(error);
  }
}
