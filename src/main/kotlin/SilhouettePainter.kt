import org.example.Matrix
import org.example.Painter
import org.example.mapMatrix
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage

class SilhouettePainter : Painter {

    private val widthValues = List(6) { index: Int ->
        when (index) {
            in 0..2 -> CircleWidth.Filled(10f)
            3 -> CircleWidth.Border(2f)
            else -> CircleWidth.Empty
        }
    }


//    inversed

//    private val widthValues = List(6) { index: Int ->
//        when (index) {
//            in 0..2 -> CircleWidth.Empty
//            3 -> CircleWidth.Border(2f)
//            else -> CircleWidth.Filled(10f)
//        }
//    }


    override fun createImage(brightnessMatrix: Matrix<Int>): BufferedImage {
        val outputImage = BufferedImage(
            brightnessMatrix.getImageWidth(),
            brightnessMatrix.getImageHeight(),
            BufferedImage.TYPE_INT_ARGB
        )
        val graphics = outputImage.graphics as Graphics2D

        val silhouetteMatrix = brightnessMatrix.createSilhouetteMatrix()

        silhouetteMatrix.values.forEachIndexed { rowIndex, row ->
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

    private fun Matrix<Int>.createSilhouetteMatrix(): Matrix<Circle> {
        var firstPixelCircleWidth = getCircleWidth(values[0][0])
        var searchForEmpty = when (firstPixelCircleWidth) {
            is CircleWidth.Empty -> false
            else -> true
        }
        return mapMatrix { x, y ->
            if (x == 0 && y != 0) {
                firstPixelCircleWidth = getCircleWidth(values[y][x])
                searchForEmpty = when (firstPixelCircleWidth) {
                    is CircleWidth.Empty -> false
                    else -> true
                }
            }
            if (x == values[y].lastIndex) {
                return@mapMatrix if (searchForEmpty) {
                    Circle(getCircleWidth(values[y][x]))
                } else {
                    Circle(CircleWidth.Empty)
                }
            }

            val nextPixelBrightness = values[y][x + 1]
            val nextCircleWidth = getCircleWidth(nextPixelBrightness)


            if (searchForEmpty && nextCircleWidth is CircleWidth.Empty) {
                searchForEmpty = false
                Circle(getCircleWidth(values[y][x]))
            } else if (!searchForEmpty && nextCircleWidth !is CircleWidth.Empty) {
                searchForEmpty = true
                Circle(getCircleWidth(values[y][x]))
            } else {
                Circle(CircleWidth.Empty)
            }
        }
    }

    private fun getBasicStroke(width: Float): BasicStroke =
        BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, null, 0f)

    private fun Graphics2D.drawCircle(x: Int, y: Int, size: Int, width: Float) {
        color = Color(255, 255, 255)
        stroke = getBasicStroke(width)
        drawOval(x, y, size, size)
    }

    private fun getCircleWidth(brightness: Int): CircleWidth =
        widthValues[(widthValues.lastIndex * brightness / 255f).toInt()]

}