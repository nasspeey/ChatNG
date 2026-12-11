import { Router } from "express";
import { protectRoute } from "../middleware/auth";
import {
  createGroup,
  discoverGroups,
  getChats,
  getOrCreateChat,
  joinGroup,
} from "../controllers/chatController";

const router = Router();

router.use(protectRoute);
router.get("/", getChats);
router.post("/with/:participantId", getOrCreateChat);
router.get("/groups/discover", discoverGroups);
router.post("/groups", createGroup);
router.post("/groups/:chatId/join", joinGroup);

export default router;
