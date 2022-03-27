package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import at.techbee.babysafe.R


enum class SafetyTip(
    val title: Int,
    val description: Int,
    val image: String?,
    private val linkGlobal: List<ShoppingUri>,
    private val linkAmazonDE: List<ShoppingUri>,
) {
    ELECTRICITY(
        R.string.tip_electricity_title,
        R.string.tip_electricity_text,
        "https://babysafe.techbee.at/wp-content/uploads/2022/03/phone_mockup_babysafe3.png",
        listOf(
            ShoppingUri(R.string.tip_electricity_stecken, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_schrauben, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244"))
        ),
        listOf(
            ShoppingUri(R.string.tip_electricity_stecken, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_schrauben, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244"))
        )),
    WHATEVER2(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER3(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER4(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER5(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER6(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER7(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER8(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER9(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    ),
    WHATEVER10(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        emptyList(),
        emptyList()
    );

    companion object {

        /**
         * Converts a list of safetyTips as string to a list of BabySafetyTip enums
         * @param [safetyTips] the string list that should be turned into a list of BabySafetyTip enums
         * @return a mutable list of BabySafetyTip based on the string list. Unknown strings are ignored.
         */
        fun getBabySafetyTipFromStringList(safetyTips: List<String>?): MutableList<SafetyTip> {
            val babySafetyTips = mutableListOf<SafetyTip>()
            safetyTips?.forEach { tip ->
                values().find { tip == it.name }?.let { tipEnum ->
                    if (!babySafetyTips.contains(tipEnum))
                        babySafetyTips.add(tipEnum)
                }
            }
            return babySafetyTips
        }

        /**
         * Converts a list of BabySafetyTips to a set of strings with the enum names
         * @param [babySafetyTips] the list of BabySafetyTip that should be converted to a string-set
         * @return The String-Set with the BabySafetyTip names from the param
         */
        fun getStringListFromBabySafetyTip(babySafetyTips: List<SafetyTip>?): Set<String> {
            val tips = mutableListOf<String>()
            babySafetyTips?.forEach {
                tips.add(it.name)
            }
            return tips.toSet()
        }
    }

    /**
     * @return and Intent to share the contents of the given SafetyTip
     * @param [context]
     * @param [babyName] to use it when resolving string resources that contain the babyName
     * @param [shoppingNetwork] to determine which links should be used
     */
    fun getShareIntent(context: Context, babyName: String, shoppingNetwork: ShoppingNetwork) = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"

        val titleString = context.getString(title)
        val subject = context.getString(R.string.share_subject, titleString)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        var shareText = "*" + context.getString(title) + "*" + System.lineSeparator()
        shareText += context.getString(description, babyName) + System.lineSeparator()

        getLinks(shoppingNetwork).forEach {
            shareText += context.getString(it.buttonTextResId) + ": " + it.uri.toString() + System.lineSeparator()
        }

        shareText += System.lineSeparator()
        shareText += context.getString(R.string.share_brought_to_you_by)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    /**
     * @return the [ShoppingUri] at the given [pos] in the given [shoppingNetwork] for the current SafetyTip or null if there is no link
     * @param [shoppingNetwork] for which the link should be returned
     * @param [pos] the position of the link in the list of links
     */
    fun getShoppingUri(shoppingNetwork: ShoppingNetwork, pos: Int): ShoppingUri {

        return when(shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE[pos]
            ShoppingNetwork.ALIEXPRESS -> linkGlobal[pos]
            else -> linkGlobal[pos]
        }
    }

    /**
     * @return a list of [ShoppingUri] of the given SafetyTip in the passed shoppingNetwork
     * @param [shoppingNetwork] for which the Uris should be returned
     */
    fun getLinks(shoppingNetwork: ShoppingNetwork): List<ShoppingUri> {
        val localLinks = when(shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE
            ShoppingNetwork.ALIEXPRESS -> linkGlobal
            else -> linkGlobal
        }
        val shoppingUris = mutableListOf<ShoppingUri>()
        for (i in localLinks.indices)  {
            shoppingUris.add(getShoppingUri(shoppingNetwork, i))
        }
        return shoppingUris
    }
}


data class ShoppingUri(
    val buttonTextResId: Int,
    val uri: Uri
)