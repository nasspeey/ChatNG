import mongoose, { Schema, type Document } from "mongoose";

export interface IPrivacySettings {
  profileVisibility: "everyone" | "friends" | "nobody";
  lastSeen: "everyone" | "friends" | "nobody";
  showOnlineStatus: boolean;
  readReceipts: boolean;
  whoCanContact: "everyone" | "friends";
  whoCanAddMe: "everyone" | "friends" | "nobody";
}

export interface INotificationSettings {
  messageNotifications: boolean;
  friendRequests: boolean;
  groupNotifications: boolean;
  storyNotifications: boolean;
  sound: string;
  vibrate: boolean;
}

export interface IUser extends Document {
  name: string;
  username: string;
  email: string;
  passwordHash: string;
  avatar: string;
  bio: string;
  phone: string;
  postsCount: number;
  followersCount: number;
  friends: mongoose.Types.ObjectId[];
  blockedUsers: mongoose.Types.ObjectId[];
  lastSeen: Date;
  themeMode: "light" | "dark";
  privacySettings: IPrivacySettings;
  notificationSettings: INotificationSettings;
  createdAt: Date;
  updatedAt: Date;
}

const UserSchema = new Schema<IUser>(
  {
    name: { type: String, required: true, trim: true },
    username: { type: String, required: true, unique: true, lowercase: true, trim: true },
    email: { type: String, required: true, unique: true, lowercase: true, trim: true },
    passwordHash: { type: String, required: true, select: false },
    avatar: { type: String, default: "" },
    bio: { type: String, default: "Hey there! I am using ChatNG." },
    phone: { type: String, default: "" },
    postsCount: { type: Number, default: 0 },
    followersCount: { type: Number, default: 0 },
    friends: [{ type: Schema.Types.ObjectId, ref: "User" }],
    blockedUsers: [{ type: Schema.Types.ObjectId, ref: "User" }],
    lastSeen: { type: Date, default: Date.now },
    themeMode: { type: String, enum: ["light", "dark"], default: "light" },
    privacySettings: {
      profileVisibility: { type: String, enum: ["everyone", "friends", "nobody"], default: "everyone" },
      lastSeen: { type: String, enum: ["everyone", "friends", "nobody"], default: "everyone" },
      showOnlineStatus: { type: Boolean, default: true },
      readReceipts: { type: Boolean, default: true },
      whoCanContact: { type: String, enum: ["everyone", "friends"], default: "everyone" },
      whoCanAddMe: { type: String, enum: ["everyone", "friends", "nobody"], default: "friends" },
    },
    notificationSettings: {
      messageNotifications: { type: Boolean, default: true },
      friendRequests: { type: Boolean, default: true },
      groupNotifications: { type: Boolean, default: true },
      storyNotifications: { type: Boolean, default: true },
      sound: { type: String, default: "Default" },
      vibrate: { type: Boolean, default: true },
    },
  },
  { timestamps: true }
);

export const User = mongoose.model<IUser>("User", UserSchema);
