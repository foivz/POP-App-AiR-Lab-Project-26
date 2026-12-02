package hr.foi.popapp.ws.models

enum class Role(val apiValue: String) {
    BUYER("buyer"),
    SELLER("seller");

    companion object {
        fun fromApiValue(value: String?): Role? = entries.find { it.apiValue == value }
    }
}