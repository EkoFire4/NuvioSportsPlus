package com.nuvio.tv.livetv.branding

import android.content.Context
import androidx.compose.runtime.Composable
import com.nuvio.tv.domain.model.AppIconOption
import com.nuvio.tv.ui.screens.settings.bannerResource
import com.nuvio.tv.ui.screens.settings.iconResource

/** Keep legacy callers compatible without exposing retired IPTV artwork. */
@Suppress("UNUSED_PARAMETER")
object IptvIconResources {
    fun banner(context: Context, option: AppIconOption, iptv: Boolean): Int =
        option.bannerResource

    fun icon(context: Context, option: AppIconOption, iptv: Boolean): Int =
        option.iconResource
}

/** Retired branding switch; retained for source compatibility. */
@Suppress("UNUSED_PARAMETER")
@Composable
fun IptvIconToggle(enabled: Boolean, busy: Boolean, onToggle: (Boolean) -> Unit) = Unit
