import { Router } from "express";
import { protectRoute } from "../middleware/auth";
import { createStory, getStories, likeStory } from "../controllers/storyController";

const router = Router();

router.use(protectRoute);
router.get("/", getStories);
router.post("/", createStory);
router.post("/:storyId/like", likeStory);

export default router;
