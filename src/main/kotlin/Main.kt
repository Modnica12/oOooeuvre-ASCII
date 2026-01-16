package org.example

import OeuvreCirclesWidthPainter
import SilhouettePainter
import java.awt.Color
import java.awt.Graphics2D
import java.awt.image.BufferedImage
import java.io.File
import javax.imageio.ImageIO

fun main() {
//    parseFrames()
    parseImage()
//    drawUnicode()
//    clearPixels()



//    readln().map { symbol ->
//        when(symbol) {
//            '○' -> "0"
//            '●' -> "1"
//            else -> ""
//        }
//    }
//        .joinToString(separator = "")
//        .let(::println)
}

fun parseImage() {
    while (true) {
        println("Imput image path:")
        val imageFile = readFile(readln().ifEmpty { "/Users/modnica/Desktop/2025-04-29 04.15.33.jpg" }) ?: continue
        val inputStream = imageFile.inputStream().buffered()
        val image = ImageIO.read(inputStream)
        val brightnessOfPixels = image.getPixels().createBrightnessMatrix()

//        val outputImage = SymbolsPainter().createImage(brightnessOfPixels)
        val outputImage = OeuvreCirclesWidthPainter().createImage(brightnessOfPixels)
//        val outputImage = SilhouettePainter().createImage(brightnessOfPixels)


        val filePath = imageFile.absolutePath
            .replace(imageFile.name, "oOooeuvre-${imageFile.nameWithoutExtension}.png")
        writeImageFile(image = outputImage, path = filePath, format = "png")
    }
}

fun parseFrames() {
    val inputDirectory = readFile(readln())
    val outputDirectory = File("/Users/modnica/Desktop/VideoResults/result${System.currentTimeMillis()}")
    outputDirectory.mkdirs()
    inputDirectory?.listFiles()?.forEach { file ->
        val inputStream = file.inputStream().buffered()
        val image = ImageIO.read(inputStream)
        try {
            val brightnessOfPixels = image.getPixels().createBrightnessMatrix()

//        val outputImage = SymbolsPainter().createImage(brightnessOfPixels)
            val outputImage = OeuvreCirclesWidthPainter().createImage(brightnessOfPixels)

            writeImageFile(outputImage, "$outputDirectory/image${file.name.split("-").last()}", format = "jpg")
        } catch (exception: Exception) {
            println("Error occured with file: ${file.name}")
        }
    }
}

private fun clearPixels() {

//    val colorToRemove = Color.white
    val onlyColor = Color.black


    while (true) {
        println("Imput image path:")
        val imageFile = readFile(readln().ifEmpty { "/Users/modnica/Desktop/2025-04-29 04.15.33.jpg" }) ?: continue
        val inputStream = imageFile.inputStream().buffered()
        val pixels = ImageIO.read(inputStream).getPixels()

        val outputImage = pixels.mapMatrix { x, y ->
            if (pixels.values[y][x] != onlyColor.rgb) {
                println("AAAAAAA transparent")
                null
            } else {
                onlyColor.rgb
            }
        }
            .let { colorMatrix ->
                BufferedImage(
                    pixels.values.first().size,
                    pixels.values.size,
                    BufferedImage.TYPE_INT_ARGB
                ).apply {
                    val graphics = graphics as Graphics2D

                    colorMatrix.mapMatrix { x, y ->
                        colorMatrix.values[y][x]?.let { color ->
                            graphics.color = Color(color)
                            graphics.drawRect(x, y, 1, 1)
                        }
                    }
                }
            }

        val filePath = imageFile.absolutePath
            .replace(imageFile.name, "oOooeuvre-${imageFile.nameWithoutExtension}.png")
        writeImageFile(image = outputImage, path = filePath, format = "png")
    }
}

fun readFile(filePath: String): File? {
    return try {
        File(filePath)
    } catch (error: Throwable) {
        println("Error while reading file:")
        error.printStackTrace()
        null
    }
}

fun writeImageFile(image: BufferedImage, path: String? = null, format: String = "png") {
    val fullPath = path ?: (System.getProperty("user.home") + "/Desktop/myimage.png")
    val writeImageToFile = File(fullPath)
    ImageIO.write(image, format, writeImageToFile)
    println("file was written to $fullPath")
}

fun <V> createMatrix(height: Int, getWidth: (Int) -> Int, createCell: (Int, Int) -> V): Matrix<V> = Matrix(
    values = List(height) { y ->
        List(getWidth(y)) { x ->
            createCell(x, y)
        }
    }
)

fun <O> Matrix<*>.mapMatrix(createCell: (Int, Int) -> O): Matrix<O> = createMatrix(
    height = values.size,
    getWidth = { y -> values[y].size },
    createCell = createCell,
)

// Take by height first, because we want lines list, not columns list
fun BufferedImage.getPixels(): Matrix<Int> =
    createMatrix(height = height, getWidth = { width }) { x, y -> getRGB(x, y) }

fun Matrix<Int>.createBrightnessMatrix(): Matrix<Int> =
    createMatrix(
        height = values.size,
        getWidth = { y -> values[y].size }
    ) { x, y ->
        val red = (values[y][x] shr 16) and 0xff
        val green = (values[y][x] shr 8) and 0xff
        val blue = (values[y][x]) and 0xff

        // https://www.johndcook.com/blog/2009/08/24/algorithms-convert-color-grayscale/
        val luminosity = (0.21 * red) + (0.71 * green) + (0.07 * blue)
//        val average = (red + green + blue) / 3

        luminosity.toInt()
    }


data class Matrix<V>(
    val values: List<List<V>>
)













fun drawUnicode() {
    val symbols = "ㅤ○●"

    println("Imput image path:")
    val imageFile = readFile(readln().ifEmpty { "/Users/modnica/Downloads/Sprite-0001.png" }) ?: return
    val inputStream = imageFile.inputStream().buffered()
    val image = ImageIO.read(inputStream)
    val brightnessOfPixels = image.getPixels().createBrightnessMatrix()

    brightnessOfPixels
        .mapMatrix { x, y ->
            val brightness = brightnessOfPixels.values[y][x]
            val symbolIndex = (symbols.lastIndex * brightness / 255f)
            return@mapMatrix when {
                symbolIndex < 0.5f -> " "
                symbolIndex < 1.2f -> "○"
                else -> "●"
            }
        }.values
        .forEach { row ->
            row.forEachIndexed { index, column ->
                print(column)
                if (index != row.lastIndex) {
                    print("  ")
                }
            }
            println()
        }
}