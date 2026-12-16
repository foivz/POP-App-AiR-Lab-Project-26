package hr.foi.popapp.ws

import com.google.gson.Gson
import hr.foi.popapp.ws.models.responses.Store
import org.junit.Assert.assertEquals
import org.junit.Test

class StoreJsonTest {
    private val gson = Gson()

    @Test
    fun fromJson_storesEndpointShape_readsId() {
        val json = """{"id": 3, "store_name": "POP Varaždin", "latitude": 46.3, "longitude": 16.3}"""

        val store = gson.fromJson(json, Store::class.java)

        assertEquals(3, store.id)
        assertEquals("POP Varaždin", store.name)
    }

    @Test
    fun fromJson_loginResponseShape_readsIdFromStoreId() {
        val json = """{"store_id": 3, "store_name": "POP Varaždin"}"""

        val store = gson.fromJson(json, Store::class.java)

        assertEquals(3, store.id)
    }
}
