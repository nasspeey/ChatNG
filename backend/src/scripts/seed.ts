import mongoose from "mongoose";
import { User } from "../models/User";
import { Chat } from "../models/Chat";
import { Message } from "../models/Message";
import { FriendRequest } from "../models/FriendRequest";
import { Story } from "../models/Story";
import { hashPassword } from "../utils/authToken";

async function seed() {
  const mongoURI = process.env.MONGODB_URI || "mongodb://localhost:27017/chatng";
  await mongoose.connect(mongoURI);
  console.log("Connected to MongoDB");

  await Promise.all([
    User.deleteMany({}),
    Chat.deleteMany({}),
    Message.deleteMany({}),
    FriendRequest.deleteMany({}),
    Story.deleteMany({}),
  ]);
  await User.collection.dropIndex("clerkId_1").catch(() => {});

  const demoPasswordHash = hashPassword("password123");

  const usersData = [
    {
      name: "Anass Haruna",
      username: "anassharuna",
      email: "anass@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=12",
      bio: "A tech enthusiast and developer.",
      postsCount: 12,
      followersCount: 18,
    },
    {
      name: "Aisha Bello",
      username: "aishabello",
      email: "aisha@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=47",
      bio: "Product designer & coffee lover.",
    },
    {
      name: "Zainab Ibrahim",
      username: "zainabibrahim",
      email: "zainab@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=45",
      bio: "Community lead at Tech Lovers.",
    },
    {
      name: "Hauwa Yusuf",
      username: "hauwayusuf",
      email: "hauwa@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=32",
      bio: "Mobile engineer & gamer.",
    },
    {
      name: "Abubakar Musa",
      username: "abubakarmusa",
      email: "abubakar@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=15",
      bio: "Cybersecurity researcher.",
    },
    {
      name: "Sadiq Ibrahim",
      username: "sadiqibrahim",
      email: "sadiq@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=11",
      bio: "Always building something cool.",
    },
    {
      name: "Fatima Sani",
      username: "fatimasani",
      email: "fatima@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=25",
      bio: "CS student at Wukari.",
    },
    {
      name: "Hauwa Muhammad",
      username: "hauwamuhammad",
      email: "hauwa.m@chatng.app",
      avatar: "https://i.pravatar.cc/200?img=20",
      bio: "UI/UX & photography.",
    },
  ];

  const users = await User.insertMany(
    usersData.map((u) => ({ ...u, passwordHash: demoPasswordHash }))
  );

  const [anass, aisha, zainab, hauwaY, abubakar, sadiq, fatima, hauwaM] = users;
  if (!anass || !aisha || !zainab || !hauwaY || !abubakar || !sadiq || !fatima || !hauwaM) {
    throw new Error("Failed to seed users");
  }

  // Friendships for Anass
  const friendIds = [aisha._id, zainab._id, sadiq._id, fatima._id, hauwaM._id];
  await User.findByIdAndUpdate(anass._id, { friends: friendIds });
  for (const fid of friendIds) {
    await User.findByIdAndUpdate(fid, { $addToSet: { friends: anass._id } });
  }
  await User.findByIdAndUpdate(hauwaY._id, { friends: [aisha._id, zainab._id] });
  await User.findByIdAndUpdate(abubakar._id, { friends: [aisha._id] });

  // Pending friend requests
  await FriendRequest.insertMany([
    { from: hauwaY._id, to: anass._id, status: "pending" },
    { from: abubakar._id, to: anass._id, status: "pending" },
  ]);

  // Direct Chats
  const dmAisha = await Chat.create({
    isGroup: false,
    participants: [anass._id, aisha._id],
  });
  const m1 = await Message.create({ chat: dmAisha._id, sender: aisha._id, text: "Hello!" });
  const m2 = await Message.create({ chat: dmAisha._id, sender: anass._id, text: "Good morning" });
  const m3 = await Message.create({ chat: dmAisha._id, sender: aisha._id, text: "How are you?" });
  const m4 = await Message.create({ chat: dmAisha._id, sender: anass._id, text: "I'm fine, thanks." });
  const m5 = await Message.create({ chat: dmAisha._id, sender: aisha._id, text: "Hello!" });
  dmAisha.lastMessage = m5._id;
  dmAisha.lastMessageAt = m5.createdAt;
  await dmAisha.save();

  const dmZainab = await Chat.create({ isGroup: false, participants: [anass._id, zainab._id] });
  const mz = await Message.create({ chat: dmZainab._id, sender: zainab._id, text: "Okay 👍" });
  dmZainab.lastMessage = mz._id;
  dmZainab.lastMessageAt = mz.createdAt;
  await dmZainab.save();

  const dmSadiq = await Chat.create({ isGroup: false, participants: [anass._id, sadiq._id] });
  const ms = await Message.create({ chat: dmSadiq._id, sender: sadiq._id, text: "Call me please." });
  dmSadiq.lastMessage = ms._id;
  dmSadiq.lastMessageAt = ms.createdAt;
  await dmSadiq.save();

  // Groups
  const techGroup = await Chat.create({
    isGroup: true,
    groupName: "Tech Lovers",
    groupDescription: "Let's share useful tips and build Android apps!",
    groupAvatar: "https://ui-avatars.com/api/?name=Tech+Lovers&background=1463F3&color=fff&size=200",
    admins: [zainab._id],
    participants: [anass._id, aisha._id, zainab._id, sadiq._id],
  });
  const gm1 = await Message.create({
    chat: techGroup._id,
    sender: zainab._id,
    text: "Welcome to the group! 🎉",
  });
  const gm2 = await Message.create({
    chat: techGroup._id,
    sender: anass._id,
    text: "Great! 👍",
  });
  const gm3 = await Message.create({
    chat: techGroup._id,
    sender: zainab._id,
    text: "Tech Support: Let's share useful tips.",
  });
  techGroup.lastMessage = gm3._id;
  techGroup.lastMessageAt = gm3.createdAt;
  await techGroup.save();

  const wukariGroup = await Chat.create({
    isGroup: true,
    groupName: "Wukari Students",
    groupDescription: "Campus updates, study groups, and events.",
    groupAvatar: "https://ui-avatars.com/api/?name=Wukari+Students&background=10B981&color=fff&size=200",
    admins: [fatima._id],
    participants: [anass._id, fatima._id, zainab._id],
  });
  const wg1 = await Message.create({
    chat: wukariGroup._id,
    sender: fatima._id,
    text: "Check out the timetable update!",
  });
  wukariGroup.lastMessage = wg1._id;
  wukariGroup.lastMessageAt = wg1.createdAt;
  await wukariGroup.save();

  await Chat.create({
    isGroup: true,
    groupName: "Cyber Security",
    groupDescription: "AppSec, network defense & privacy.",
    groupAvatar: "https://ui-avatars.com/api/?name=Cyber+Security&background=0F172A&color=fff&size=200",
    admins: [abubakar._id],
    participants: [abubakar._id, sadiq._id],
  });

  await Chat.create({
    isGroup: true,
    groupName: "Friends Forever",
    groupDescription: "Weekend hangouts and memories.",
    groupAvatar: "https://ui-avatars.com/api/?name=Friends+Forever&background=0EA5E9&color=fff&size=200",
    admins: [hauwaM._id],
    participants: [hauwaM._id, aisha._id],
  });

  // Stories
  await Story.insertMany([
    {
      author: aisha._id,
      caption: "Morning view from the hills 🌄",
      imageUrl: "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=800",
      backgroundColor: "#10B981",
      likesCount: 24,
      viewers: [anass._id, zainab._id],
    },
    {
      author: zainab._id,
      caption: "Building something awesome with Jetpack Compose!",
      imageUrl: "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=800",
      backgroundColor: "#1463F3",
      likesCount: 19,
      viewers: [anass._id],
    },
  ]);

  console.log("Seeded ChatNG demo data! Demo login: anass@chatng.app / password123");
  await mongoose.disconnect();
  process.exit(0);
}

seed().catch((err) => {
  console.error("Seed error:", err);
  process.exit(1);
});
