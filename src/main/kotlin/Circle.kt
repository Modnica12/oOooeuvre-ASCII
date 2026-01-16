data class Circle(val width: CircleWidth)

sealed interface CircleWidth {

    val width: Float

    data class Filled(override val width: Float) : CircleWidth

    data class Border(override val width: Float) : CircleWidth

    data object Empty : CircleWidth {
        override val width: Float = 0f
    }

}