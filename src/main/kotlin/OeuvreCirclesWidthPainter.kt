import org.example.Matrix
import org.example.Painter
import org.example.mapMatrix
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage

class OeuvreCirclesWidthPainter: Painter {

//        private val widthValues = List(11) { index: Int -> index * 2f }
//    private val widthValues = List(13) { index: Int -> if (index < 2) 0f else (index - 2) * 2f }
//    private val widthValues = List(6) { index: Int ->
//        when (index) {
//            in 0..2 -> CircleWidth.Empty
//            3 -> CircleWidth.Filled(2f)
//            else -> CircleWidth.Filled(10f)
//        }
//    }

//    private val widthValues = List(6) { index: Int ->
//        when (index) {
//            in 0..1 -> CircleWidth.Empty
//            2 -> CircleWidth.Filled(2f)
//            else -> CircleWidth.Filled(10f)
//        }
//    }

//private val widthValues = List(50) { index: Int ->
//    when (index) {
//        in 0..3 -> CircleWidth.Empty
//        in 4..20 -> CircleWidth.Filled(2f)
//        else -> CircleWidth.Filled(10f)
//    }
//}

private val widthValues = List(50) { index: Int ->
    when (index) {
        in 0..20 -> CircleWidth.Empty
        in 21..28 -> CircleWidth.Filled(2f)
        else -> CircleWidth.Filled(10f)
    }
}




    // inversed
//    private val widthValues = List(40) { index: Int ->
//        when (index) {
//            0 -> CircleWidth.Filled(10f)
//            in 1..14 -> CircleWidth.Border(2f)
//            else -> CircleWidth.Empty
//        }
//    }

//    private val widthValues = List(6) { index: Int ->
//        when (index) {
//            0 -> CircleWidth.Filled(10f)
//            1 -> CircleWidth.Border(2f)
//            else -> CircleWidth.Empty
//        }
//    }

    override fun createImage(brightnessMatrix: Matrix<Int>): BufferedImage {
        val outputImage = BufferedImage(
            brightnessMatrix.getImageWidth(),
            brightnessMatrix.getImageHeight(),
//            BufferedImage.TYPE_INT_RGB
            BufferedImage.TYPE_INT_ARGB
        )
        val graphics = outputImage.graphics as Graphics2D

        val circlesMatrix = brightnessMatrix.createCirclesMatrix()

        circlesMatrix.values.forEachIndexed { rowIndex, row ->
            val y = (rowIndex * symbolSize)
            row.forEachIndexed { symbolIndex, circle ->
                val x = (symbolIndex * symbolSize)

                if (circle.width.width != 0f) {
                    graphics.drawCircle(x = x, y = y, size = symbolSize - circle.width.width.toInt(), width = circle.width.width)
                }
            }
        }
        return outputImage
    }

    private fun getBasicStroke(width: Float): BasicStroke =
        BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, null, 0f)

    private fun Matrix<Int>.createCirclesMatrix(): Matrix<Circle> = mapMatrix { x, y ->
        val brightness = values[y][x]

        val width = widthValues[(widthValues.lastIndex * brightness / 255f).toInt()]
        Circle(width)
    }

    private fun Graphics2D.drawCircle(x: Int, y: Int, size: Int, width: Float) {
        color = Color(0, 0, 0)
        stroke = getBasicStroke(width)
        drawOval(x, y, size, size)
    }

}
