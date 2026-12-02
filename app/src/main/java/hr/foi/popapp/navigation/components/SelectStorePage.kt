package hr.foi.popapp.navigation.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.utsman.osmandcompose.MapProperties
import com.utsman.osmandcompose.Marker
import com.utsman.osmandcompose.MarkerState
import com.utsman.osmandcompose.OpenStreetMap
import com.utsman.osmandcompose.ZoomButtonVisibility
import com.utsman.osmandcompose.rememberCameraState
import com.utsman.osmandcompose.rememberMarkerState
import hr.foi.popapp.R
import hr.foi.popapp.ui.components.StyledButton
import hr.foi.popapp.viewmodels.StoresViewModel
import hr.foi.popapp.ws.models.responses.Store
import org.osmdroid.util.GeoPoint
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import hr.foi.popapp.ui.components.StoreCard

@Composable
fun SelectStorePage(
    viewModel: StoresViewModel = viewModel(),
    onStoreSelected: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 20.dp)
    ) {
        var selectedStore by remember { mutableStateOf<Store?>(null) }
        val cameraState = rememberCameraState {
            geoPoint = GeoPoint(46.307679, 16.338106)
            zoom = 18.5
            speed = 10
        }

        val stores by viewModel.stores.observeAsState()
        viewModel.fetchStores()
        val storeMarkers = mutableListOf<Pair<MarkerState, Store>>()

        stores?.let {
            for (store in it) {
                storeMarkers.add(
                    rememberMarkerState(
                        geoPoint = GeoPoint(
                            store.latitude!!,
                            store.longitude!!
                        )
                    ) to store
                )
            }
        }

        Text(
            text = "Select a Store",
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = "Select a store to which you belong by tapping on it.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center
        )

        OpenStreetMap(
            modifier = Modifier
                .fillMaxHeight(0.75f)
                .fillMaxWidth()
                .border(2.dp, Color.Black, AbsoluteRoundedCornerShape(10.dp))
                .clip(AbsoluteRoundedCornerShape(10.dp)),
            cameraState = cameraState,
            properties = MapProperties(
                minZoomLevel = 17.0,
                maxZoomLevel = 20.0,
                isFlingEnable = false,
                zoomButtonVisibility = ZoomButtonVisibility.NEVER,
                isTilesScaledToDpi = true
            )
        ) {
            storeMarkers.forEach { (markerState, store) ->
                Marker(
                    state = markerState,
                    infoWindowContent = {
                        StoreCard(store = store)
                        storeMarkers.forEach { (ms) -> if (ms != markerState) ms.marker!!.closeInfoWindow() }
                    },
                    onClick = {
                        selectedStore = store
                        viewModel.setSelectedStoreName(selectedStore!!.name!!)
                        true
                    },
                    icon = LocalResources.current.getDrawable(
                        R.drawable.baseline_storefront_24,
                        null
                    )
                )
            }
        }

        StyledButton(
            label = selectedStore?.name ?: "Select a store",
            enabled = selectedStore != null,
            onClick = {
                viewModel.assignStore()
            }
        )
    }
}

@Preview
@Composable
fun SelectStorePagePreview() {
    SelectStorePage(onStoreSelected = {})
}
