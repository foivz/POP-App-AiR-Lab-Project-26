package hr.foi.popapp.ads

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun AdmobBanner(
    unitId: String,
    modifier: Modifier = Modifier,
    adSize: AdSize = AdSize.BANNER,
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            AdView(context).apply {
                setAdSize(adSize)
                adUnitId = unitId
                loadAd(AdRequest.Builder().build())
            }
        },
        // Without this the AdView keeps its WebView and refresh timer after it leaves the screen.
        onRelease = { it.destroy() },
    )
}
