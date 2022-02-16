package ir.kidzyland.story.model

data class StoryPosition(val xPosition: Float, val yPosition: Float) {

    companion object {
        fun getHomeStoriesPosition(xRatio: Float, yRatio: Float): List<StoryPosition> {
            val positions: MutableList<StoryPosition> = arrayListOf()
            positions.add(StoryPosition(184f * xRatio, 81f * yRatio))
            positions.add(StoryPosition(276f * xRatio, 255f * yRatio))
            positions.add(StoryPosition(354f * xRatio, 142f * yRatio))
            positions.add(StoryPosition(423f * xRatio, 263f * yRatio))
            positions.add(StoryPosition(493f * xRatio, 168f * yRatio))
            positions.add(StoryPosition(632f * xRatio, 74f * yRatio))
            positions.add(StoryPosition(735f * xRatio, 122f * yRatio))
            positions.add(StoryPosition(860f * xRatio, 152f * yRatio))
            positions.add(StoryPosition(991f * xRatio, 266f * yRatio))
            positions.add(StoryPosition(1120f * xRatio, 203f * yRatio))
            positions.add(StoryPosition(1158f * xRatio, 75f * yRatio))
            positions.add(StoryPosition(1410f * xRatio, 67f * yRatio))
            positions.add(StoryPosition(1455f * xRatio, 170f * yRatio))
            positions.add(StoryPosition(1589f * xRatio, 173f * yRatio))
            positions.add(StoryPosition(1648f * xRatio, 74f * yRatio))
            positions.add(StoryPosition(1711f * xRatio, 263f * yRatio))
            positions.add(StoryPosition(1865f * xRatio, 257f * yRatio))
            positions.add(StoryPosition(1925f * xRatio, 82f * yRatio))
            positions.add(StoryPosition(1964f * xRatio, 193f * yRatio))
            positions.add(StoryPosition(2072f * xRatio, 100f * yRatio))
            positions.add(StoryPosition(2157f * xRatio, 267f * yRatio))
            positions.add(StoryPosition(2202f * xRatio, 166f * yRatio))
            positions.add(StoryPosition(2324f * xRatio, 95f * yRatio))
            positions.add(StoryPosition(2535f * xRatio, 137f * yRatio))
            positions.add(StoryPosition(2558f * xRatio, 244f * yRatio))
            positions.add(StoryPosition(2700f * xRatio, 180f * yRatio))
            positions.add(StoryPosition(2825f * xRatio, 190f * yRatio))
            positions.add(StoryPosition(2856f * xRatio, 81f * yRatio))
            positions.add(StoryPosition(2978f * xRatio, 71f * yRatio))
            positions.add(StoryPosition(3070f * xRatio, 204f * yRatio))
            positions.add(StoryPosition(3280f * xRatio, 275f * yRatio))
            positions.add(StoryPosition(3315f * xRatio, 75f * yRatio))
            positions.add(StoryPosition(3331f * xRatio, 181f * yRatio))
            positions.add(StoryPosition(3469f * xRatio, 76f * yRatio))
            positions.add(StoryPosition(3591f * xRatio, 95f * yRatio))
            return positions
        }
    }

}
