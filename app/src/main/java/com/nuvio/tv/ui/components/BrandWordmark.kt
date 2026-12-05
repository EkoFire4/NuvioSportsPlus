package com.nuvio.tv.ui.components
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.nuvio.tv.R

@Composable
fun BrandWordmark(
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    alpha: Float = 1f,
    drawableOverride: Int? = null
) {
    // One lockup: the "+ SPORTS" line is placed inside the wordmark's own box, starting under the
    // "n" of nuvio and ending under the "o" (positions measured from the 1085x344 wordmark art),
    // so it scales with the logo everywhere instead of being a separately sized piece of text.
    Box(modifier = modifier.alpha(alpha), contentAlignment = Alignment.Center) {
        BoxWithConstraints(modifier = Modifier.aspectRatio(1085f / 344f)) {
            Image(
                painter = painterResource(drawableOverride ?: R.drawable.app_logo_wordmark),
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
            Image(
                painter = painterResource(R.drawable.sports_gradient_suffix),
                contentDescription = null,
                modifier = Modifier
                    .offset(x = maxWidth * 0.3502f, y = maxHeight * 0.76f)
                    .width(maxWidth * 0.648f)
                    .height(maxHeight * 0.1647f),
                contentScale = ContentScale.Fit
            )
        }
    }
}
