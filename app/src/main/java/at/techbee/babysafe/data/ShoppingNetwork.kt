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

enum class ShoppingNetwork(val displayName: String) {
    AMAZON_DE("Amazon.de"),
    BABY_WALZ_AT("Baby-Walz.at"),
    BABY_WALZ_DE("Baby-Walz.de"),
    BABY_WALZ_CH("Baby-Walz.ch"),
    ALIEXPRESS("AliExpress");

    companion object {


        fun getDisplayNames(list: List<ShoppingNetwork>): List<String> {
            val displayNames = mutableListOf<String>()
            list.forEach {
                displayNames.add(it.displayName)
            }
            return displayNames
        }


        fun getDefaultShoppingNetwork(context: Context) = when(getDefaultShoppingCountry(context)) {
                "AT" -> AMAZON_DE
                "DE" -> AMAZON_DE
                "CH" -> AMAZON_DE
                else -> ALIEXPRESS
        }

        private fun getDefaultShoppingCountry(context: Context): String {

            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val country = when {
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_TELEPHONY) -> telephonyManager.simCountryIso
                else -> Locale.getDefault().country
            }
            return if(listOf("AT", "DE", "CH").contains(country.uppercase()))
                country
            else
                Locale.ROOT.country
        }

        fun getShoppingNetworksForCountry(countryCode: String): List<ShoppingNetwork> {
            return when(countryCode.uppercase()) {
                "AT" -> listOf(AMAZON_DE, BABY_WALZ_AT, ALIEXPRESS)
                "DE" -> listOf(AMAZON_DE, BABY_WALZ_DE, ALIEXPRESS)
                "CH" -> listOf(AMAZON_DE, BABY_WALZ_CH, ALIEXPRESS)
                else -> listOf(ALIEXPRESS)
            }
        }

        private fun getAvailableCountries(): List<Locale> {
            return listOf(
                Locale("", "AT"),
                Locale("", "DE"),
                Locale("", "CH"),
                Locale.ROOT
            )
        }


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
                    babyDanger?.getLink(context, model.shoppingNetwork!!)?.let {
                        context.startActivity(Intent(Intent.ACTION_VIEW, it))
                    }
                    // coming from SafetyTipitemAdapter needs to open the link after selecting the shop
                    safetyTip?.getLink(context, model.shoppingNetwork!!, safetyTipLinkPos!!)?.let {
                        context.startActivity(Intent(Intent.ACTION_VIEW, it))
                    }
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }

        fun openChangeShopDialog(context: Context, model: BabysafeModel) = openChangeShopDialog(context, model, null, null, null)
        fun openChangeShopDialog(context: Context, model: BabysafeModel, babyDanger: BabyDanger?) = openChangeShopDialog(context, model, babyDanger, null, null)
        fun openChangeShopDialog(context: Context, model: BabysafeModel, safetyTip: SafetyTip?, safetyTipLinkPos: Int?) = openChangeShopDialog(context, model, null, safetyTip, safetyTipLinkPos)

    }
}