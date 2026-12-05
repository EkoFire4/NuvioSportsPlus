package com.nuvio.tv.ui.components
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.nuvio.tv.R

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    drawableOverride: Int? = null
) {
    Row(modifier = modifier.alpha(alpha), verticalAlignment = Alignment.CenterVertically) {
        Image(painter = painterResource(drawableOverride ?: R.drawable.app_logo_wordmark),
            contentDescription = contentDescription,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            contentScale = contentScale)
        Text(text = " + Sports", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}
