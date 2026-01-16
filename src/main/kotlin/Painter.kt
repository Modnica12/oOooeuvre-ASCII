package org.example

import java.awt.image.BufferedImage

interface Painter {

    val symbolSize: Int
        get() = 20

    fun Matrix<Int>.getImageWidth() = values.first().size * symbolSize

    fun Matrix<Int>.getImageHeight() = values.size * symbolSize

    fun createImage(brightnessMatrix: Matrix<Int>): BufferedImage

}