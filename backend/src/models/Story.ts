import mongoose, { Schema, type Document } from "mongoose";

export interface IStory extends Document {
  author: mongoose.Types.ObjectId;
  caption: string;
  imageUrl: string;
  backgroundColor: string;
  viewers: mongoose.Types.ObjectId[];
  likesCount: number;
  expiresAt: Date;
  createdAt: Date;
  updatedAt: Date;
}

const StorySchema = new Schema<IStory>(
  {
    author: { type: Schema.Types.ObjectId, ref: "User", required: true },
    caption: { type: String, default: "", trim: true },
    imageUrl: { type: String, default: "" },
    backgroundColor: { type: String, default: "#1463F3" },
    viewers: [{ type: Schema.Types.ObjectId, ref: "User" }],
    likesCount: { type: Number, default: 0 },
    expiresAt: {
      type: Date,
      default: () => new Date(Date.now() + 24 * 60 * 60 * 1000),
    },
  },
  { timestamps: true }
);

export const Story = mongoose.model<IStory>("Story", StorySchema);
