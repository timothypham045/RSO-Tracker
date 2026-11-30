package com.example.campusconnect

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

// Generates a QR code image from an event ID.
fun generateQRCode(content: String): Bitmap {

    val size = 512
    val writer = QRCodeWriter()

    // Converts the event ID into a QR code.
    val bitMatrix = writer.encode(
        content,
        BarcodeFormat.QR_CODE,
        size,
        size
    )

    // Creates an image to display the QR code.
    val bitmap = Bitmap.createBitmap(
        size,
        size,
        Bitmap.Config.ARGB_8888
    )

    // Assigns black and white pixels.
    for (x in 0 until size) {
        for (y in 0 until size) {
            bitmap.setPixel(
                x,
                y,
                if (bitMatrix[x, y]) Color.BLACK
                else Color.WHITE
            )
        }
    }

    return bitmap
}