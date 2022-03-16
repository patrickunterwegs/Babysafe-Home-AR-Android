package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import at.techbee.babysafe.R


enum class SafetyTip(
    val title: Int,
    val description: Int,
    val image: String?,
    private val linkGlobal: List<Int>,
    private val linkAmazonDE: List<Int>,
) {
    ELECTRICITY(
        R.string.tip_electricity_title,
        R.string.tip_electricity_text,
        "https://babysafe.techbee.at/wp-content/uploads/2022/03/phone_mockup_babysafe3.png",
        listOf(R.string.tip_electricit_link1, R.string.tip_electricit_link2),
        listOf(R.string.tip_electricit_link1, R.string.tip_electricit_link2)
    ),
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

        getLinks(context, shoppingNetwork).forEach {
            shareText += it.toString() + System.lineSeparator()
        }

        shareText += System.lineSeparator()
        shareText += context.getString(R.string.share_brought_to_you_by)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    /**
     * @return the Uri of the link at the given [pos] in the given [shoppingNetwork] for the current SafetyTip or null if there is no link
     * @param [context]
     * @param [shoppingNetwork] for which the link should be returned
     * @param [pos] the position of the link in the list of links
     */
    fun getLink(context: Context, shoppingNetwork: ShoppingNetwork, pos: Int): Uri? {

        val localLink: Int = when(shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE[pos]
            ShoppingNetwork.ALIEXPRESS -> linkGlobal[pos]
            else -> linkGlobal[pos]
        }

        return try {
            Uri.parse(localLink.let { context.getString(it) })
        } catch (e: NullPointerException) {
            Log.w("shopLink", "Failed parsing uri for shopLink. \n$e")
            null
        }
    }

    /**
     * @return a list of uris of the given SafetyTip in the passed shoppingNetwork
     * @param [context]
     * @param [shoppingNetwork] for which the Uris should be returned
     */
    fun getLinks(context: Context, shoppingNetwork: ShoppingNetwork): List<Uri> {
        val localLinks = when(shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE
            ShoppingNetwork.ALIEXPRESS -> linkGlobal
            else -> linkGlobal
        }
        val uris = mutableListOf<Uri>()
        for (i in localLinks.indices)  {
            getLink(context, shoppingNetwork, i)?.let {
                uris.add(it)
            }
        }
        return uris
    }
}