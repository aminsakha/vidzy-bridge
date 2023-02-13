package ir.kidzyland.story.model

data class StoryPosition(val xPosition: Float, val yPosition: Float) {

    companion object {
        fun getHomeStoriesPosition(xRatio: Float, yRatio: Float): List<StoryPosition> {
            val positions: MutableList<StoryPosition> = arrayListOf()
            // the rightest item
            positions.add(StoryPosition(3591f * xRatio, 95f * yRatio))
            positions.add(StoryPosition(3364f * xRatio, 115f * yRatio))
            positions.add(StoryPosition(3275f * xRatio, 255f * yRatio))
            positions.add(StoryPosition(3045f * xRatio, 204f * yRatio))
            positions.add(StoryPosition(2945f * xRatio, 105f * yRatio))
            positions.add(StoryPosition(2800f * xRatio, 167 * yRatio))
            positions.add(StoryPosition(2600f * xRatio, 210 * yRatio))
            positions.add(StoryPosition(2320f * xRatio, 105f * yRatio))
            positions.add(StoryPosition(2202f * xRatio, 180f * yRatio))
            positions.add(StoryPosition(2030f * xRatio, 100f * yRatio))//10
            positions.add(StoryPosition(1970f * xRatio, 260f * yRatio))
            positions.add(StoryPosition(1780f * xRatio, 250f * yRatio))
            positions.add(StoryPosition(1645f * xRatio, 125f * yRatio))
            positions.add(StoryPosition(1535f * xRatio, 265f * yRatio))
            positions.add(StoryPosition(1440f * xRatio, 105f * yRatio))
            positions.add(StoryPosition(1110f * xRatio, 245f * yRatio))
            positions.add(StoryPosition(910f * xRatio, 205f * yRatio))
            positions.add(StoryPosition(700f * xRatio, 135f * yRatio))
            positions.add(StoryPosition(470f * xRatio, 183f * yRatio))
            positions.add(StoryPosition(250f * xRatio, 225f * yRatio))

            // the leftest item
            positions.add(StoryPosition(170f * xRatio, 104f * yRatio))
            return positions
        }
    }

}
