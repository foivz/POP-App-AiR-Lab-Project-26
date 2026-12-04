package hr.foi.popapp.ads

import android.content.Context
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

// LazyColumn throws away items that scroll off screen. Keeping the AdViews here,
// one per slot, means a returning item gets its already loaded ad back.
class AdViewCache(private val context: Context, private val unitId: String) {
    private val views = mutableMapOf<Int, AdView>()

    fun get(slot: Int): AdView = views.getOrPut(slot) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = unitId
            loadAd(AdRequest.Builder().build())
        }
    }

    fun destroyAll() {
        views.values.forEach { it.destroy() }
        views.clear()
    }
}

// Not in a ViewModel: an AdView holds the Activity, and a ViewModel outlives it on rotation.
@Composable
fun rememberAdViewCache(unitId: String): AdViewCache {
    val context = LocalContext.current
    val cache = remember(context, unitId) { AdViewCache(context, unitId) }
    DisposableEffect(cache) {
        onDispose { cache.destroyAll() }
    }
    return cache
}

@Composable
fun CachedBanner(adView: AdView, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = {
            // A View can have only one parent, and the disposed item may not have let go yet.
            (adView.parent as? ViewGroup)?.removeView(adView)
            adView
        },
    )
}
