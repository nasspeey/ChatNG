import { Router } from "express";
import { protectRoute } from "../middleware/auth";
import {
  acceptFriendRequest,
  declineFriendRequest,
  getFriendRequests,
  getFriends,
  sendFriendRequest,
} from "../controllers/friendController";

const router = Router();

router.use(protectRoute);
router.get("/", getFriends);
router.get("/requests", getFriendRequests);
router.post("/requests/:userId", sendFriendRequest);
router.post("/requests/:requestId/accept", acceptFriendRequest);
router.post("/requests/:requestId/decline", declineFriendRequest);

export default router;
