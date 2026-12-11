import { Router } from "express";
import { protectRoute } from "../middleware/auth";
import {
  getBlockedUsers,
  getUsers,
  toggleBlockUser,
  updateProfile,
  updateSettings,
} from "../controllers/userController";

const router = Router();

router.use(protectRoute);
router.get("/", getUsers);
router.put("/me", updateProfile);
router.put("/me/settings", updateSettings);
router.get("/blocked", getBlockedUsers);
router.post("/block/:userId", toggleBlockUser);

export default router;
