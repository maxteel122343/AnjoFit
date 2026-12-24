package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object AnjoFitFormatters {
    private val ptBr = Locale("pt", "BR")

    fun currencyFromCents(cents: Int): String {
        val formatter = NumberFormat.getCurrencyInstance(ptBr)
        return formatter.format(cents / 100.0)
    }

    fun currentBillingMonth(): String {
        val fmt = SimpleDateFormat("yyyy-MM", ptBr)
        fmt.timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
        return fmt.format(Date())
    }

    fun friendlyDate(iso: String): String {
        if (iso.isBlank()) return "Agora"
        return runCatching {
            val cleaned = iso.substringBefore(".").replace("Z", "")
            val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            parser.timeZone = TimeZone.getTimeZone("UTC")
            val date = parser.parse(cleaned) ?: return@runCatching iso.take(10)
            val out = SimpleDateFormat("dd MMM · HH:mm", ptBr)
            out.timeZone = TimeZone.getTimeZone("America/Sao_Paulo")
            out.format(date)
        }.getOrDefault(iso.take(10))
    }

    fun generateQrBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
        if (content.isBlank()) return null
        return runCatching {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bitmap.setPixel(x, y, if (matrix.get(x, y)) Color.BLACK else Color.WHITE)
                }
            }
            bitmap.asImageBitmap()
        }.getOrNull()
    }

    fun decodeBase64Image(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64.substringAfter("base64,"), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}
