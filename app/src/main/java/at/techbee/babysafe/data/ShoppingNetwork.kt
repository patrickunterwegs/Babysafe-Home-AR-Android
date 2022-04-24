package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.telephony.TelephonyManager
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.preference.PreferenceManager
import at.techbee.babysafe.R
import at.techbee.babysafe.databinding.DialogShopSelectBinding
import at.techbee.babysafe.model.BabysafeModel
import at.techbee.babysafe.ui.MainActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.*

/**
 * This enum class defines all possible Shops with their respective [displayName]
 * @param [displayName] of the given shop
 */
enum class ShoppingNetwork(val displayName: String, val countries: List<String>) {
    AMAZON_DE(
        "Amazon.de",
        //listOf("DE", "AT", "CH")
        listOf("DE", "AT", "CH", "LU", "BE", "DK", "FI", "EE", "LT", "LV", "CZ", "SK", "HU", "BG", "RO", "GR", "CY", "MT")
    ),
    AMAZON_FR(
        "Amazon.fr",
        listOf("FR", "CH", "BE", "LU")
    ),
    AMAZON_IT(
        "Amazon.it",
        listOf("IT", "CH")
    ),
    AMAZON_ES(
        "Amazon.es",
        listOf("ES", "PT")
    ),
    AMAZON_UK(
        "Amazon.co.uk",
        listOf("UK", "IE", "IS", "NO", "CY", "MT", "GR")
    ),
    AMAZON_NL(
        "Amazon.nl",
        listOf("NL", "BE")
    ),
    AMAZON_COM(
        "Amazon.com",
        listOf("US")
    ),
    AMAZON_CA(
        "Amazon.ca",
        listOf("CA")
    ),
    AMAZON_SE(
        "Amazon.se",
        listOf("SE", "NO", "IS")
    ),
    BABY_WALZ_AT("Baby-Walz.at",
        //listOf("AT")
        listOf()
    ),
    BABY_WALZ_DE("Baby-Walz.de",
        //listOf("DE")
        listOf()
    ),
    BABY_WALZ_CH("Baby-Walz.ch",
        //listOf("CH")
        listOf()
    ),
    ALIEXPRESS("AliExpress",
        listOf(Locale.ROOT.country, "CZ", "SK", "HU", "BG", "RO", "EE", "LT", "LV", "CZ", "SK", "HU", "BG", "GR", "MT", "CY")
    );

    companion object {

        /**
         * @param list of ShoppingNetworks for which their respective displayNames should be returned
         * @return a list of strings with the names of the given ShoppingNetworks
         */
        fun getDisplayNames(list: List<ShoppingNetwork>): List<String> {
            val displayNames = mutableSetOf<String>()
            list.forEach {
                displayNames.add(it.displayName)
            }
            return displayNames.toList()
        }

        /**
         * @return a default shopping network for a specific country or a fallsback shopping network
         */
        fun getDefaultShoppingNetwork(context: Context) = when(getDefaultShoppingCountry(context)) {
            "AT" -> AMAZON_DE
            "DE" -> AMAZON_DE
            "CH" -> AMAZON_DE
            "FR" -> AMAZON_FR
            "BE" -> AMAZON_FR
            "LU" -> AMAZON_FR
            "IT" -> AMAZON_IT
            "ES" -> AMAZON_ES
            "PT" -> AMAZON_ES
            "UK" -> AMAZON_UK
            "IE" -> AMAZON_UK
            "NL" -> AMAZON_NL
            "DK" -> AMAZON_DE
            "IS" -> AMAZON_UK
            "NO" -> AMAZON_UK
            "SE" -> AMAZON_SE
            "FI" -> AMAZON_DE
            "EE" -> AMAZON_DE
            "LT" -> AMAZON_DE
            "LV" -> AMAZON_DE
            "CZ" -> AMAZON_DE
            "SK" -> ALIEXPRESS
            "HU" -> ALIEXPRESS
            "BG" -> ALIEXPRESS
            "RO" -> ALIEXPRESS
            "GR" -> AMAZON_UK
            "MT" -> AMAZON_UK
            "CY" -> AMAZON_UK
            else -> ALIEXPRESS
        }

        /**
         * This function checks the telephony manager first and checks if the sim country can be determined.
         * @return [String] the sim country or if not available the country of the default locale (esp. for tablets without sim slot).
         * If the country is not a defined country for a shopping network, Locale.ROOT.country is returned, this should
         * be interpreted as World.
         */
        private fun getDefaultShoppingCountry(context: Context): String {

            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val country = when {
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) -> telephonyManager.simCountryIso
                else -> Locale.getDefault().country
            }
            return if(getAvailableCountries().contains(Locale("", country)))       // the country should never contain Locale.ROOT
                country
            else
                Locale.ROOT.country
        }

        /**
         * This function holds the information which shoping networks are available for which country
         * @param countryCode for which the ShoppingNetworks should be returned
         * @return a list of ShoppingNetworks that are relevant for the given country
         */
        fun getShoppingNetworksForCountry(countryCode: String): List<ShoppingNetwork> {
            val shoppingNetworks = mutableListOf<ShoppingNetwork>()
            values().forEach {
                if(it.countries.contains(countryCode.uppercase()))
                    shoppingNetworks.add(it)
            }
            return shoppingNetworks
        }

        /**
         * @return a list of Locale with the countries that are defined in the [ShoppingNetwork] Enum value [ShoppingNetwork.countries]
         */
        private fun getAvailableCountries(): List<Locale> {
            val locales = mutableSetOf<Locale>()           // Set won't accept duplicates
            values().forEach { shoppingNetwork ->
                shoppingNetwork.countries.forEach { country ->
                    locales.add(Locale("", country))
                }
            }
            return locales.sortedBy { it.displayCountry }.toList()
        }

        /**
         * This method opens a Dialog to choose a country and a shopping network. This method is called from the main menu, the SafetyTipItemAdapter and the ChecklistItemAdapter.
         * In the first case (calling from main menu), setting the shop does not have an immediate effect.
         * In the second case (SafetyTipItemAdapter) the user clicked on a link (out of possibly multiple within the safety tip). When the user updates the shop, the link must be fetched again
         * according to the user's selection in order to open the right link immediately. That's why in this case the [safetyTip] and [safetyTipLinkPos] are needed.
         * In the third case (ChecklistItemAdapter) the user clicked on a link (this time there's only one link possible). But it's the same situation as before, we need to re-fetch the link.
         * This method is private as only the three possible public methods should be used that override the arguments and make sure that the right combination is passed on to this method.
         */
        private fun openChangeShopDialog(context: Context, model: BabysafeModel, babyDanger: BabyDanger?, safetyTip: SafetyTip?, safetyTipLinkPos: Int?) {

            val dialogShopSelectBinding = DialogShopSelectBinding.inflate(LayoutInflater.from(context), null, false)

            val countryLocales = getAvailableCountries()
            val countryNames = mutableListOf<String>()
            countryLocales.forEach {
                if(it == Locale.ROOT) countryNames.add(context.getString(R.string.dialog_shop_country_world)) else countryNames.add(it.displayCountry)
            }
            val arrayAdapterCountries = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, countryNames)
            dialogShopSelectBinding.dialogShopCountrySelectSpinner.adapter = arrayAdapterCountries
            var curCountry = model.shoppingCountry ?: getDefaultShoppingCountry(context)
            if(curCountry == Locale.ROOT.country)
                dialogShopSelectBinding.dialogShopCountrySelectSpinner.setSelection(countryLocales.indexOf(Locale("", curCountry)))
            else
                dialogShopSelectBinding.dialogShopCountrySelectSpinner.setSelection(countryLocales.indexOf(Locale("", curCountry)))

            var curShoppingNetworks = getShoppingNetworksForCountry(curCountry)
            val arrayAdapterShoppingNetworks = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, getDisplayNames(curShoppingNetworks))
            dialogShopSelectBinding.dialogShopSelectSpinner.adapter = arrayAdapterShoppingNetworks
            dialogShopSelectBinding.dialogShopSelectSpinner.setSelection(curShoppingNetworks.indexOf(model.shoppingNetwork ?: getDefaultShoppingNetwork(context)))

            // we update the shop spinner according to the selected country
            dialogShopSelectBinding.dialogShopCountrySelectSpinner.onItemSelectedListener = object: AdapterView.OnItemSelectedListener {
                override fun onItemSelected(adapterView: AdapterView<*>?, p1: View?, pos: Int, p3: Long) {

                    curCountry = countryLocales[pos].country
                    curShoppingNetworks = getShoppingNetworksForCountry(curCountry)
                    val arrayAdapterNewShoppingNetworks = ArrayAdapter(adapterView!!.context, android.R.layout.simple_spinner_dropdown_item, getDisplayNames(curShoppingNetworks))
                    dialogShopSelectBinding.dialogShopSelectSpinner.adapter = arrayAdapterNewShoppingNetworks

                    // additionally we need to set the selection of the shop again here (if available)
                    dialogShopSelectBinding.dialogShopSelectSpinner.setSelection(curShoppingNetworks.indexOf(model.shoppingNetwork ?: getDefaultShoppingNetwork(context)))

                }
                override fun onNothingSelected(p0: AdapterView<*>?) {    }
            }


            MaterialAlertDialogBuilder(context)
                .setView(dialogShopSelectBinding.root)
                .setPositiveButton(R.string.save) { _, _, ->
                    val newIndex = dialogShopSelectBinding.dialogShopSelectSpinner.selectedItemPosition
                    val newShoppingNetwork = curShoppingNetworks[newIndex]
                    PreferenceManager.getDefaultSharedPreferences(context).edit().putString(MainActivity.SETTING_SHOPPING_NETWORK, newShoppingNetwork.name).apply()
                    model.shoppingNetwork = newShoppingNetwork

                    PreferenceManager.getDefaultSharedPreferences(context).edit().putString(MainActivity.SETTING_SHOPPING_COUNTRY, curCountry).apply()
                    model.shoppingCountry = curCountry

                    // coming from ChecklistItemAdapter needs to open the link after selecting the shop
                    babyDanger?.getLink(model.shoppingNetwork!!)?.let {
                        context.startActivity(Intent(Intent.ACTION_VIEW, it))
                    }
                    // coming from SafetyTipitemAdapter needs to open the link after selecting the shop, if the same link doesn't exist in the shop (shouldn't happen), we restart the app
                    if(safetyTip != null)
                        safetyTip.getShoppingUri(model.shoppingNetwork!!, safetyTipLinkPos)?.let {
                            context.startActivity(Intent(Intent.ACTION_VIEW, it.uri))
                        } ?: context.startActivity(Intent(context, MainActivity::class.java))
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        fun openChangeShopDialog(context: Context, model: BabysafeModel) = openChangeShopDialog(context, model, null, null, null)
        fun openChangeShopDialog(context: Context, model: BabysafeModel, babyDanger: BabyDanger?) = openChangeShopDialog(context, model, babyDanger, null, null)
        fun openChangeShopDialog(context: Context, model: BabysafeModel, safetyTip: SafetyTip?, safetyTipLinkPos: Int?) = openChangeShopDialog(context, model, null, safetyTip, safetyTipLinkPos)

    }
}