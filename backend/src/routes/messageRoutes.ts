import { Router } from "express";
import { protectRoute } from "../middleware/auth";
import { getMessages, markMessagesRead, sendMessageHttp } from "../controllers/messageController";

const router = Router();

router.use(protectRoute);
router.get("/chat/:chatId", getMessages);
router.post("/chat/:chatId", sendMessageHttp);
router.post("/chat/:chatId/read", markMessagesRead);

export default router;
