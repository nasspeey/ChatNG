import { Router } from "express";
import { forgotPassword, getMe, login, register, socialAuth } from "../controllers/authController";
import { protectRoute } from "../middleware/auth";

const router = Router();

router.post("/register", register);
router.post("/login", login);
router.post("/social", socialAuth);
router.post("/forgot-password", forgotPassword);
router.get("/me", protectRoute, getMe);

export default router;
