package at.techbee.babysafe.data

import android.content.Context
import android.content.pm.PackageManager
import android.telephony.TelephonyManager
import java.util.*

enum class ShoppingNetwork(val displayName: String) {
    AMAZON_DE("Amazon.de"),
    BABY_WALZ_AT("Baby-Walz.at"),
    BABY_WALZ_DE("Baby-Walz.de"),
    BABY_WALZ_CH("Baby-Walz.ch"),
    ALIEXPRESS("AliExpress");

    companion object {

        fun getAllDisplayNames(): List<String> {
            val displayNames = mutableListOf<String>()
            values().forEach {
                displayNames.add(it.displayName)
            }
            return displayNames
        }

        fun getDefaultShoppingNetwork(context: Context): ShoppingNetwork {

            var shopCountry = ""
            if(context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY)) {
                val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                shopCountry = telephonyManager.simCountryIso
            }

            if(shopCountry.isEmpty())
                shopCountry = Locale.getDefault().country

            val shoppingNetwork = when(shopCountry.uppercase()) {
                "AT" -> AMAZON_DE
                "DE" -> AMAZON_DE
                "CH" -> AMAZON_DE
                else -> ALIEXPRESS
            }
            return shoppingNetwork
        }
    }
}