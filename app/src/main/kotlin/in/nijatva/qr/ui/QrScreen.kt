package `in`.nijatva.qr.ui

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import `in`.nijatva.qr.R

/**
 * Text in, QR out.
 *
 * ZXing's core is a plain Java encoder with no Play Services and no network; a QR app that
 * cannot make a QR is not a QR app, so the dependency earns its place.
 */
@Composable
fun QrScreen() {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var matrix by remember { mutableStateOf<BitMatrix?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(stringResource(R.string.qr_text)) },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                enabled = text.isNotBlank(),
                onClick = { matrix = encode(text.trim()) },
            ) { Text(stringResource(R.string.make_qr)) }

            Button(
                enabled = matrix != null,
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text.trim())
                    }
                    runCatching { context.startActivity(Intent.createChooser(send, null)) }
                },
            ) { Text(stringResource(R.string.share_text)) }
        }

        val m = matrix
        if (m == null) {
            Text(
                text = stringResource(R.string.hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp),
            )
        } else {
            Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                val cell = size.minDimension / m.width
                // A white ground: a QR on a transparent background does not scan.
                drawRect(color = Color.White, size = Size(size.width, size.height))
                for (x in 0 until m.width) {
                    for (y in 0 until m.height) {
                        if (m.get(x, y)) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(x * cell, y * cell),
                                size = Size(cell, cell),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Encodes at a fixed size; the Canvas scales it, so the module count is what matters. */
internal fun encode(text: String, size: Int = 480): BitMatrix? = try {
    QRCodeWriter().encode(
        text,
        BarcodeFormat.QR_CODE,
        size,
        size,
        mapOf(EncodeHintType.MARGIN to 1),
    )
} catch (e: Exception) {
    null
}
