package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import at.techbee.babysafe.R


enum class SafetyTip(
    val title: Int,
    val description: Int,
    val image: Int?,
    private val linkAliExpress: List<ShoppingUri>,
    private val linkAmazonDE: List<ShoppingUri>,
    private val linkBabyWalzAT: List<ShoppingUri>,
    private val linkBabyWalzDE: List<ShoppingUri>,
    private val linkBabyWalzCH: List<ShoppingUri>
    ) {
    ELECTRICITY(
        R.string.tip_electricity_title,
        R.string.tip_electricity_text,
        R.drawable.img_powerplug,
        listOf(
            ShoppingUri(R.string.tip_electricity_link_plug_eu, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_link_screw_eu, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244")),
            ShoppingUri(R.string.tip_electricity_link_plug_noneu, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_link_screw_noneu, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244")),
        ),
        listOf(
            ShoppingUri(R.string.tip_electricity_link_plug_eu, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_link_screw_eu, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244")),
            ShoppingUri(R.string.tip_electricity_link_plug_noneu, Uri.parse("https://www.amazon.de/dp/B00PHHMW02/?tag=glv-21&ascsubtag=a349919b-5a0c-48d6-8361-e2c4486bd521&th=1&psc=1&linkCode=osi")),
            ShoppingUri(R.string.tip_electricity_link_screw_noneu, Uri.parse("https://www.baby-walz.at/p/reer-20er-pack-steckdosenschutz-schraubbar-p1535876/?variantId=P1535876_177735928&amp;ff_campaign=&amp;ff_origPageSize=60&amp;ff_pos=2&amp;ff_page=1&amp;ff_query=Wohnen%2fSicherheit%2fKindersicherung&amp;ff_mid=536244"))
        ),
        emptyList(),
        emptyList(),
        emptyList()
    ),
    TILL_HERE(
        R.string.tip_till_here_not_further_title,
        R.string.tip_till_here_not_further_text,
        R.drawable.img_fence,
        listOf(
            ShoppingUri(R.string.tip_till_here_not_further_link_door_grid, Uri.parse("https://www.amazon.de/Schutzgitter-Feststell-Funktion-Gittert%C3%BCr-Kindersicherheit-T%C3%BCrgitter/dp/B076YYWXSN/ref=sxin_14_pa_sp_search_thematic_sspa?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=3GHTMQ8XDK190&cv_ct_cx=absperrgitter%2Bbaby&keywords=absperrgitter%2Bbaby&pd_rd_i=B076YYWXSN&pd_rd_r=bb98251f-c95c-4828-937a-23bbcc453fdc&pd_rd_w=WlYfi&pd_rd_wg=WfVpL&pf_rd_p=369e0550-22ca-47f3-afd0-8e8eaff6610c&pf_rd_r=7EC9KTXD1R6QDSQM9FMW&qid=1648384736&sprefix=absperrgitter%2Bbaby%2B%2Caps%2C83&sr=1-2-029af771-c426-4118-8607-50ab08a20026-spons&spLa=ZW5jcnlwdGVkUXVhbGlmaWVyPUEzT0pUUDJNSEE4U09CJmVuY3J5cHRlZElkPUExMDMwMjM0MURTQ1NGTkVEN0JBSyZlbmNyeXB0ZWRBZElkPUExMDA3NjYwMTcyWTE2UFE3V01CNyZ3aWRnZXROYW1lPXNwX3NlYXJjaF90aGVtYXRpYyZhY3Rpb249Y2xpY2tSZWRpcmVjdCZkb05vdExvZ0NsaWNrPXRydWU&th=1")),
            ShoppingUri(R.string.tip_till_here_not_further_link_learning_tower, Uri.parse("https://www.amazon.de/Ette-Tette-Stepn-sit/dp/B07C657899/ref=pd_sbs_17/261-8865461-9449533?pd_rd_w=1tTgF&pf_rd_p=7cf49d79-ae26-401a-94b7-1dec7a725ba4&pf_rd_r=5Y8HEH74K96XKFPE9NPE&pd_rd_r=f584f9e2-0374-431f-b743-b55da4775758&pd_rd_wg=JVsOg&pd_rd_i=B07C657899&psc=1")),
            ShoppingUri(R.string.tip_till_here_not_further_link_standing_grid, Uri.parse("https://www.amazon.de/Relaxdays-Absperrgitter-verstellbares-Schutzgitter-Kinder/dp/B082ZRNS8H/ref=sr_1_5?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=2564AZ5D8W0E6&keywords=absperrgitter%2Bkind%2Bselbststehen&qid=1648385358&s=baby&sprefix=absperrgitter%2Bkind%2Bselbststehen%2Cbaby%2C89&sr=1-5&th=1 ")),
            ShoppingUri(R.string.tip_till_here_not_further_link_standing_grid, Uri.parse("https://www.amazon.de/dp/B096F375S3/ref=sspa_dk_hqp_detail_aax_0?spLa=ZW5jcnlwdGVkUXVhbGlmaWVyPUFSSFZQUkNWUEhBT00mZW5jcnlwdGVkSWQ9QTA0NDU2OTFNTDBTQzFMMjQ3UUomZW5jcnlwdGVkQWRJZD1BMDA4ODMzMjFOVDZRUVIwTFM2V0Umd2lkZ2V0TmFtZT1zcF9ocXBfc2hhcmVkJmFjdGlvbj1jbGlja1JlZGlyZWN0JmRvTm90TG9nQ2xpY2s9dHJ1ZQ&th=1  "))
        ),
        listOf(
            ShoppingUri(R.string.tip_till_here_not_further_link_door_grid, Uri.parse("https://www.amazon.de/Schutzgitter-Feststell-Funktion-Gittert%C3%BCr-Kindersicherheit-T%C3%BCrgitter/dp/B076YYWXSN/ref=sxin_14_pa_sp_search_thematic_sspa?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=3GHTMQ8XDK190&cv_ct_cx=absperrgitter%2Bbaby&keywords=absperrgitter%2Bbaby&pd_rd_i=B076YYWXSN&pd_rd_r=bb98251f-c95c-4828-937a-23bbcc453fdc&pd_rd_w=WlYfi&pd_rd_wg=WfVpL&pf_rd_p=369e0550-22ca-47f3-afd0-8e8eaff6610c&pf_rd_r=7EC9KTXD1R6QDSQM9FMW&qid=1648384736&sprefix=absperrgitter%2Bbaby%2B%2Caps%2C83&sr=1-2-029af771-c426-4118-8607-50ab08a20026-spons&spLa=ZW5jcnlwdGVkUXVhbGlmaWVyPUEzT0pUUDJNSEE4U09CJmVuY3J5cHRlZElkPUExMDMwMjM0MURTQ1NGTkVEN0JBSyZlbmNyeXB0ZWRBZElkPUExMDA3NjYwMTcyWTE2UFE3V01CNyZ3aWRnZXROYW1lPXNwX3NlYXJjaF90aGVtYXRpYyZhY3Rpb249Y2xpY2tSZWRpcmVjdCZkb05vdExvZ0NsaWNrPXRydWU&th=1")),
            ShoppingUri(R.string.tip_till_here_not_further_link_learning_tower, Uri.parse("https://www.amazon.de/Ette-Tette-Stepn-sit/dp/B07C657899/ref=pd_sbs_17/261-8865461-9449533?pd_rd_w=1tTgF&pf_rd_p=7cf49d79-ae26-401a-94b7-1dec7a725ba4&pf_rd_r=5Y8HEH74K96XKFPE9NPE&pd_rd_r=f584f9e2-0374-431f-b743-b55da4775758&pd_rd_wg=JVsOg&pd_rd_i=B07C657899&psc=1")),
            ShoppingUri(R.string.tip_till_here_not_further_link_standing_grid, Uri.parse("https://www.amazon.de/Relaxdays-Absperrgitter-verstellbares-Schutzgitter-Kinder/dp/B082ZRNS8H/ref=sr_1_5?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=2564AZ5D8W0E6&keywords=absperrgitter%2Bkind%2Bselbststehen&qid=1648385358&s=baby&sprefix=absperrgitter%2Bkind%2Bselbststehen%2Cbaby%2C89&sr=1-5&th=1 ")),
            ShoppingUri(R.string.tip_till_here_not_further_link_standing_grid, Uri.parse("https://www.amazon.de/dp/B096F375S3/ref=sspa_dk_hqp_detail_aax_0?spLa=ZW5jcnlwdGVkUXVhbGlmaWVyPUFSSFZQUkNWUEhBT00mZW5jcnlwdGVkSWQ9QTA0NDU2OTFNTDBTQzFMMjQ3UUomZW5jcnlwdGVkQWRJZD1BMDA4ODMzMjFOVDZRUVIwTFM2V0Umd2lkZ2V0TmFtZT1zcF9ocXBfc2hhcmVkJmFjdGlvbj1jbGlja1JlZGlyZWN0JmRvTm90TG9nQ2xpY2s9dHJ1ZQ&th=1  "))
        ),
        emptyList(),
        emptyList(),
        emptyList()
    ),
    BABY_PRISON(
        R.string.tip_baby_prison_title,
        R.string.tip_baby_prison_text,
        R.drawable.img_grid,
        listOf(
            ShoppingUri(R.string.tip_baby_prison_link_6angle_matress, Uri.parse("https://www.amazon.de/roba-Laufgitter-Spielgitter-Laufgittermatratze-Laufstall-Matratze/dp/B07CZGX633/ref=sr_1_5?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=364BP154J24ER&keywords=Roba+Laufgitter+6-eckig&qid=1648386663&s=baby&sprefix=roba+laufgitter+6-eckig%2Cbaby%2C86&sr=1-5")),
            ShoppingUri(R.string.tip_baby_prison_link_6angle, Uri.parse("https://www.baby-walz.at/p/laufgitter-solitaer-6-eckig-inkl-laufgittereinlage-p1680134/?variantId=P1680134_248420820&ff_campaign=&ff_origPageSize=60&ff_pos=12&ff_page=1&ff_query=laufstall&ff_mid=812648")),
            ShoppingUri(R.string.tip_baby_prison_link_matress, Uri.parse("https://www.baby-walz.at/p/traeumeland-laufgittermatratze-play-dream-98x113cm-p1549217?prudsysClick=true&template=Suchseite|Empfehlungsflaeche1|B|Shop_SEARCH|PZS|PZS&variantId=P1549217_184860308")),
            ShoppingUri(R.string.tip_baby_prison_link_small_variant, Uri.parse("https://www.baby-walz.at/p/pinolino-laufgitter-levin-hoehenverstellbar-95x73-cm-p1217165/?variantId=P1217165_87848429&ff_campaign=&ff_origPageSize=60&ff_pos=23&ff_page=1&ff_query=laufgitter&ff_mid=166218"))
        ),
        listOf(
            ShoppingUri(R.string.tip_baby_prison_link_6angle_matress, Uri.parse("https://www.amazon.de/roba-Laufgitter-Spielgitter-Laufgittermatratze-Laufstall-Matratze/dp/B07CZGX633/ref=sr_1_5?__mk_de_DE=%C3%85M%C3%85%C5%BD%C3%95%C3%91&crid=364BP154J24ER&keywords=Roba+Laufgitter+6-eckig&qid=1648386663&s=baby&sprefix=roba+laufgitter+6-eckig%2Cbaby%2C86&sr=1-5")),
            ShoppingUri(R.string.tip_baby_prison_link_6angle, Uri.parse("https://www.baby-walz.at/p/laufgitter-solitaer-6-eckig-inkl-laufgittereinlage-p1680134/?variantId=P1680134_248420820&ff_campaign=&ff_origPageSize=60&ff_pos=12&ff_page=1&ff_query=laufstall&ff_mid=812648")),
            ShoppingUri(R.string.tip_baby_prison_link_matress, Uri.parse("https://www.baby-walz.at/p/traeumeland-laufgittermatratze-play-dream-98x113cm-p1549217?prudsysClick=true&template=Suchseite|Empfehlungsflaeche1|B|Shop_SEARCH|PZS|PZS&variantId=P1549217_184860308")),
            ShoppingUri(R.string.tip_baby_prison_link_small_variant, Uri.parse("https://www.baby-walz.at/p/pinolino-laufgitter-levin-hoehenverstellbar-95x73-cm-p1217165/?variantId=P1217165_87848429&ff_campaign=&ff_origPageSize=60&ff_pos=23&ff_page=1&ff_query=laufgitter&ff_mid=166218"))
        ),
        emptyList(),
        emptyList(),
        emptyList()
    ),
    BETA(
        R.string.tip_beta_title,
        R.string.tip_beta_text,
        null,
        emptyList(),
        emptyList(),
        emptyList(),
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
            ShoppingNetwork.BABY_WALZ_DE -> linkBabyWalzDE[pos]
            ShoppingNetwork.BABY_WALZ_AT -> linkBabyWalzAT[pos]
            ShoppingNetwork.BABY_WALZ_CH -> linkBabyWalzCH[pos]
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE[pos]
            ShoppingNetwork.ALIEXPRESS -> linkAliExpress[pos]
        }
    }

    /**
     * @return a list of [ShoppingUri] of the given SafetyTip in the passed shoppingNetwork
     * @param [shoppingNetwork] for which the Uris should be returned
     */
    fun getLinks(shoppingNetwork: ShoppingNetwork): List<ShoppingUri> {
        val localLinks = when(shoppingNetwork) {
            ShoppingNetwork.BABY_WALZ_DE -> linkBabyWalzDE
            ShoppingNetwork.BABY_WALZ_AT -> linkBabyWalzAT
            ShoppingNetwork.BABY_WALZ_CH -> linkBabyWalzCH
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE
            ShoppingNetwork.ALIEXPRESS -> linkAliExpress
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