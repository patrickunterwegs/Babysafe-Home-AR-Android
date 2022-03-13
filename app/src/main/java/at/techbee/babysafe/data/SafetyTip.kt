package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import at.techbee.babysafe.R


enum class SafetyTip(
    val title: Int,
    val description: Int,
    val image: Int?,
    private val linkGlobal: Int?,
    private val linkAmazonDE: Int?
) {
    WHATEVER(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER2(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER3(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER4(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER5(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER6(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER7(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER8(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER9(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    WHATEVER10(
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.danger_link_global,
        R.string.danger_power_link,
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


    fun getShareIntent(context: Context, babyName: String, shoppingNetwork: ShoppingNetwork) = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"

        val titleString = context.getString(title)
        val subject = context.getString(R.string.share_subject, titleString)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        var shareText = "*" + context.getString(title) + "*" + System.lineSeparator()
        shareText += context.getString(description, babyName) + System.lineSeparator()
        //TODO
        getLink(context, shoppingNetwork)?.let { shareText += it.toString() + System.lineSeparator() }
        shareText += System.lineSeparator()
        shareText += context.getString(R.string.share_brought_to_you_by)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }


    fun getLink(context: Context, shoppingNetwork: ShoppingNetwork): Uri? {

        val localLink: Int? = when(shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE
            ShoppingNetwork.ALIEXPRESS -> linkGlobal
            else -> linkGlobal
        }

        return try {
            Uri.parse(localLink?.let { context.getString(it) })
        } catch (e: NullPointerException) {
            Log.w("shopLink", "Failed parsing uri for shopLink. \n$e")
            null
        }
    }
}