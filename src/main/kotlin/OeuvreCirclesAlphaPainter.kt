package org.example

import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage

class OeuvreCirclesAlphaPainter : Painter {

    private val basicStroke = BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, null, 0f)

    private val brightnessValues = List(9) { index: Int -> (index * 32).coerceAtMost(255) }

    override fun createImage(brightnessMatrix: Matrix<Int>): BufferedImage {
        val outputImage = BufferedImage(
            brightnessMatrix.getImageWidth(),
            brightnessMatrix.getImageHeight(),
            BufferedImage.TYPE_INT_ARGB
        )
        val graphics = outputImage.graphics as Graphics2D

        val circlesMatrix = brightnessMatrix.createCirclesMatrix()

        circlesMatrix.values.forEachIndexed { rowIndex, row ->
            val y = (rowIndex * symbolSize)
            row.forEachIndexed { symbolIndex, circle ->
                val x = (symbolIndex * symbolSize)

                with(graphics) {
                    when (circle) {
                        is CircleType.Filled -> drawCircle(x, y, symbolSize, circle.brightness)
                        is CircleType.Empty -> drawFilledCircle(x, y, symbolSize, circle.brightness)
                    }
                }
            }
        }
        return outputImage
    }

    private fun Matrix<Int>.createCirclesMatrix(): Matrix<CircleType> = mapMatrix { x, y ->
        val brightness = values[y][x]

        val alpha = brightnessValues[(brightnessValues.lastIndex * brightness / 255f).toInt()]

        if (brightness > 127) {
            CircleType.Filled(alpha)
        } else {
            CircleType.Empty(alpha)
        }

//        val mappedBrightnessList = List(128) { index -> index * 2 }
//
//        if (brightness > 127) {
//            CircleType.Filled(mappedBrightnessList[brightness - 128])
//        } else {
//            CircleType.Empty(mappedBrightnessList[brightness])
//        }
    }

    private fun Graphics2D.drawCircle(x: Int, y: Int, size: Int, alpha: Int) {
        color = Color(255, 255, 255, alpha)
        stroke = basicStroke
        drawOval(x, y, size, size)
    }

    private fun Graphics2D.drawFilledCircle(x: Int, y: Int, size: Int, alpha: Int) {
        color = Color(255, 255, 255, alpha)
        fillOval(x, y, size, size)
    }

}

sealed interface CircleType {

    val brightness: Int

    data class Filled(override val brightness: Int) : CircleType

    data class Empty(override val brightness: Int) : CircleType

}
