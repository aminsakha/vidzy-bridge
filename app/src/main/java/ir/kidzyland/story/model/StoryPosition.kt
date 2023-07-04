package ir.kidzyland.story.model

data class StoryPosition(val xPosition: Float, val yPosition: Float) {

    companion object {
        fun getHomeStoriesPosition(xRatio: Float, yRatio: Float): List<StoryPosition> {
            val positions: MutableList<StoryPosition> = arrayListOf()
            // the rightest item
            positions.add(StoryPosition(3552f * xRatio,  85f * yRatio))
            positions.add(StoryPosition(3351f * xRatio, 103f * yRatio))
            positions.add(StoryPosition(3284f * xRatio, 229f * yRatio))
            positions.add(StoryPosition(3065f * xRatio, 189f * yRatio))
            positions.add(StoryPosition(2927f * xRatio, 91f * yRatio))
            positions.add(StoryPosition(2770f * xRatio, 162  * yRatio))
            positions.add(StoryPosition(2564f * xRatio, 192 * yRatio))
            positions.add(StoryPosition(2328f * xRatio, 81f * yRatio))
            positions.add(StoryPosition(2177f * xRatio, 167f * yRatio))
            positions.add(StoryPosition(1922f * xRatio, 129f * yRatio))//10
            positions.add(StoryPosition(1705f * xRatio, 231f * yRatio))
            positions.add(StoryPosition(1560f * xRatio, 86f * yRatio))
            positions.add(StoryPosition(1445f * xRatio, 220f * yRatio))
            positions.add(StoryPosition(1316f * xRatio, 73f * yRatio))
            positions.add(StoryPosition(1083f * xRatio, 195f * yRatio))
            positions.add(StoryPosition(900f * xRatio, 223f * yRatio))
            positions.add(StoryPosition(659f * xRatio, 75f * yRatio))
            positions.add(StoryPosition(480f * xRatio, 194f * yRatio))
            positions.add(StoryPosition(260f * xRatio, 221f * yRatio))
            positions.add(StoryPosition(152f * xRatio, 99f * yRatio))

            return positions
        }
    }

}
