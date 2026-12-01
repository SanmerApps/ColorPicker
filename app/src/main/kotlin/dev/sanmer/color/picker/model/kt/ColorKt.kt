package dev.sanmer.color.picker.model.kt

import androidx.compose.material3.ColorScheme
import com.squareup.kotlinpoet.FileSpec
import dev.sanmer.color.picker.model.ColorValue
import java.io.OutputStream

data class ColorKt(
    val light: ColorScheme,
    val dark: ColorScheme
) {
    fun encodeTo(output: OutputStream, value: ColorValue) {
        val writer = output.bufferedWriter(Charsets.UTF_8)
        FileSpec.builder("", "")
            .addProperty(
                ColorSchemeProperty(
                    name = "LightColorScheme",
                    colorScheme = light,
                    colorValue = value
                ).propertySpec
            )
            .addProperty(
                ColorSchemeProperty(
                    name = "DarkColorScheme",
                    colorScheme = dark,
                    colorValue = value
                ).propertySpec
            )
            .build()
            .writeTo(writer)
        writer.flush()
    }

    companion object Default {
        const val MIME_TYPE = "text/x-kotlin"
        const val FILE_NAME = "Color.kt"
    }
}