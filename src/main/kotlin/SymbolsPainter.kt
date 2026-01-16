package org.example

import java.awt.BasicStroke
import java.awt.Graphics2D
import java.awt.image.BufferedImage

class SymbolsPainter : Painter {

    private val dashedStroke = BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, floatArrayOf(3f), 0f)
    private val basicStroke = BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0f, null, 0f)

    override fun createImage(brightnessMatrix: Matrix<Int>): BufferedImage {
        val outputImage = BufferedImage(
            brightnessMatrix.getImageWidth(),
            brightnessMatrix.getImageHeight(),
            BufferedImage.TYPE_INT_RGB
        )
        val graphics = outputImage.graphics as Graphics2D
        val symbolsMatrix = brightnessMatrix.createSymbolsMatrix()
        symbolsMatrix.values.forEachIndexed { rowIndex, row ->
            val y = (rowIndex * symbolSize)
            row.forEachIndexed { symbolIndex, symbol ->
                val x = (symbolIndex * symbolSize)
                with(graphics) {
                    when (symbol) {
//                        PixelType.EMPTY -> Unit
                        SymbolType.DOTTED -> drawDotted(x, y, symbolSize)
                        SymbolType.CIRCLE -> drawCircle(x, y, symbolSize)
                        SymbolType.FILLED_QUARTER -> drawEmptyCircleWithQuarter(x, y, symbolSize)
                        SymbolType.EMPTY_QUARTER -> drawFilledCircleWithQuarter(x, y, symbolSize)
                        SymbolType.FILLED -> fillOval(x, y, symbolSize, symbolSize)
                    }
                }
            }
        }
        return outputImage
    }

    fun Matrix<Int>.createSymbolsMatrix(): Matrix<SymbolType> =
        mapMatrix { x, y ->
            val brightness = values[y][x]
            val symbolIndex = (SymbolType.entries.lastIndex * brightness / 255f).toInt()
            SymbolType.entries[symbolIndex]
        }

    fun Graphics2D.drawDotted(x: Int, y: Int, size: Int) {
        stroke = dashedStroke
        drawOval(x, y, size, size)
    }

    fun Graphics2D.drawCircle(x: Int, y: Int, size: Int) {
        stroke = basicStroke
        drawOval(x, y, size, size)
    }

    fun Graphics2D.drawEmptyCircleWithQuarter(x: Int, y: Int, size: Int) {
        stroke = basicStroke
        drawOval(x, y, size, size)
        fillArc(x, y, size, size, 0, 90)
    }

    fun Graphics2D.drawFilledCircleWithQuarter(x: Int, y: Int, size: Int) {
        stroke = basicStroke
        drawOval(x, y, size, size)
        fillArc(x, y, size, size, 90, 270)
    }

}

enum class SymbolType {

    //    EMPTY,
    DOTTED,
    CIRCLE,
    FILLED_QUARTER,
    EMPTY_QUARTER,
    FILLED

}