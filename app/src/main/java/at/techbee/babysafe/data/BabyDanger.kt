package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import at.techbee.babysafe.R

/**
 * This class holds the information about the BabyDangers
 * @param [objectIds] are the IDs of the objects that can be detected from the model and that are relevant for the given danger
 * @param [title] a short text for the given danger
 * @param [description] of the given danger
 * @param [image] an Int value for a reference to the resource drawables
 * ... links
 */
enum class BabyDanger(
    val objectIds: List<Int>,
    val title: Int,
    val description: Int,
    val image: Int,
    private val linkGlobal: Int?,
    private val linkAmazonDE: Int?
) {
    POWER(
        listOf(255),
        R.string.danger_power_title,
        R.string.danger_power_text,
        R.drawable.ic_electric_shock,
        R.string.danger_link_global,
        R.string.danger_power_link,
    ),
    TOILETWATER(
        listOf(125, 457, 459),
        R.string.danger_toiletwater_title,
        R.string.danger_toiletwater_text,
        R.drawable.ic_drown,
        R.string.danger_link_global,
        R.string.danger_toiletwater_link,
    ),
    FURNITURE_TIPOVER(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_tipover_title,
        R.string.danger_furniture_tipover_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.dange_furniture_tipover_link,
    ),
    FURNITURE_FALLING(
        listOf(217, 316, 317, 364, 379, 492),
        R.string.danger_furniture_fallingof_title,
        R.string.danger_furniture_fallingof_text,
        R.drawable.ic_burn,
        null,
        null
    ),
    FURNITURE_EDGE(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_edges_title,
        R.string.danger_furniture_edges_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_furniture_edges_link,
    ),
    FURNITURE_DRAWER(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_drawer_title,
        R.string.danger_furniture_drawer_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_furniture_drawer_link,
    ),
    PLANT_POISON(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_poison_title,
        R.string.danger_plant_poison_text,
        R.drawable.ic_poison,
        null,
        null,
    ),
    PLANT_STING(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_sting_title,
        R.string.danger_plant_sting_text,
        R.drawable.ic_hurt,
        null,
        null
    ),
    PLANT_SOIL(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_soil_title,
        R.string.danger_plant_soil_text,
        R.drawable.ic_poison,
        R.string.danger_link_global,
        R.string.danger_plant_soil_link,
    ),
    WASHING_MACHINE(
        listOf(40),
        R.string.danger_washingmachine_title,
        R.string.danger_washingmachine_text,
        R.drawable.ic_suffocation,
        R.string.danger_link_global,
        R.string.danger_washingmachine_link,
    ),
    HEATING(
        listOf(284),
        R.string.danger_radiator_title,
        R.string.danger_radiator_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_radiator_link,
    ),
    LIGHTBULB(
        listOf(57, 224, 269, 571),
        R.string.danger_lightbulb_title,
        R.string.danger_lightbulb_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_lightbulb_link,
    ),
    DOOR_PINCH(
        listOf(190, 258),
        R.string.danger_door_pinch_title,
        R.string.danger_door_pinch_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_door_pinch_link,
    ),
    DOOR_PINCHBACK(
        listOf(190, 258),
        R.string.danger_door_pinchback_title,
        R.string.danger_door_pinchback_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_door_pinchback_link,
    ),
    DOOR_LOCKOUT(
        listOf(190, 258),
        R.string.danger_door_lockout_title,
        R.string.danger_door_lockout_text,
        R.drawable.ic_general_danger,
        R.string.danger_link_global,
        R.string.danger_door_lockout_link,
    ),
    WINDOW(
        listOf(242, 519),
        R.string.danger_window_title,
        R.string.danger_window_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_window_link,
    ),
    STAIRS(
        listOf(),
        R.string.danger_stairs_title,
        R.string.danger_stairs_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_stairs_link,
    ),
    HOT_WATER(
        listOf(21, 192, 201, 260),
        R.string.danger_hotwater_title,
        R.string.danger_hotwater_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_hotwater_link,
    ),
    BOILER(
        listOf(21, 192, 201, 260),
        R.string.danger_boiler_title,
        R.string.danger_boiler_text,
        R.drawable.ic_poison,
        R.string.danger_link_global,
        R.string.danger_boiler_link,
    ),
    SUPPLIES(
        listOf(229, 387, 489, 620),
        R.string.danger_cleaning_supplies_title,
        R.string.danger_cleaning_supplies_text,
        R.drawable.ic_poison,
        R.string.danger_link_global,
        R.string.danger_cleaning_supplies_link,
    ),
    SOFA(
        listOf(183, 291, 376),
        R.string.danger_sofa_title,
        R.string.danger_sofa_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_sofa_link,
    ),
    OVEN(
        listOf(177, 211, 226, 302, 336, 438, 554),
        R.string.danger_oven_title,
        R.string.danger_oven_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_oven_link,
    ),
    OVENSWITCH(
        listOf(177, 211, 226, 302, 554),
        R.string.danger_ovenswitch_title,
        R.string.danger_ovenswitch_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_ovenswitch_link,
    ),
    ROPES(
        listOf(103, 104, 118, 196, 242, 289, 519, 573),
        R.string.danger_ropes_title,
        R.string.danger_ropes_text,
        R.drawable.ic_suffocation,
        null,
        null,
    ),
    CANDLE(
        listOf(254, 292, 485),
        R.string.danger_candle_title,
        R.string.danger_candle_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_candle_link,
    ),
    HAIR(
        listOf(146, 297),
        R.string.danger_hair_title,
        R.string.danger_hair_text,
        R.drawable.ic_hurt,
        null,
        null,
    ),
    RAILING(
        listOf(),
        R.string.danger_railing_title,
        R.string.danger_railing_text,
        R.drawable.ic_suffocation,
        null,
        null,
    ),
    DISHWASHER(
        listOf(607),
        R.string.danger_dishwasher_title,
        R.string.danger_dishwasher_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_dishwasher_link,
    ),
    CABLE(
        listOf(61, 479, 573),
        R.string.danger_cable_title,
        R.string.danger_cable_text,
        R.drawable.ic_electric_shock,
        R.string.danger_link_global,
        R.string.danger_cable_link,
    ),
    POOL(
        listOf(260),
        R.string.danger_pool_title,
        R.string.danger_pool_text,
        R.drawable.ic_drown,
        R.string.danger_link_global,
        R.string.danger_pool_link,
    ),
    KNIFE(
        listOf(20, 59, 66, 73, 93, 95, 105, 186, 277, 320, 356, 531),
        R.string.danger_knife_title,
        R.string.danger_knife_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_knife_link,
    ),
    BAG(
        listOf(434, 588, 617),
        R.string.danger_bag_title,
        R.string.danger_bag_text,
        R.drawable.ic_suffocation,
        null,
        null,
    ),
    TOY(
        listOf(22, 331),
        R.string.danger_toy_title,
        R.string.danger_toy_text,
        R.drawable.ic_general_danger,
        null,
        null,
    ),
    SMALL_ITEMS(
        listOf(22, 117, 152, 176, 252, 331),
        R.string.danger_smallitems_title,
        R.string.danger_smallitems_text,
        R.drawable.ic_suffocation,
        null,
        null,
    ),
    BATTERY(
        listOf(70),
        R.string.danger_battery_title,
        R.string.danger_battery_text,
        R.drawable.ic_poison,
        null,
        null,
    ),
    CUTLERY(
        listOf(59, 320, 356, 504, 531),
        R.string.danger_cutlery_title,
        R.string.danger_cutlery_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_cutlery_link,
    ),
    COVER(
        listOf(239, 249, 277),
        R.string.danger_cover_title,
        R.string.danger_cover_text,
        R.drawable.ic_suffocation,
        null,
        null,
    ),
    MIRROR(
        listOf(348),
        R.string.danger_mirror_title,
        R.string.danger_mirror_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_mirror_link,
    ),
    FIREPLACE(
        listOf(292),
        R.string.danger_fireplace_title,
        R.string.danger_fireplace_text,
        R.drawable.ic_burn,
        R.string.danger_link_global,
        R.string.danger_fireplace_link,
    ),
    WEAPONS(
        listOf(85, 386, 394, 398, 435, 470, 487, 565),
        R.string.danger_weapons_title,
        R.string.danger_weapons_text,
        R.drawable.ic_hurt,
        R.string.danger_link_global,
        R.string.danger_weapons_link,
    );

    companion object {

        /**
         * @param [objectId] of the object as detected by the image detector
         * @return a list of babydangers that are relevant for the given objectId
         */
        fun getDangersForObjectId(objectId: Int): List<BabyDanger> {
            val foundDangers = mutableListOf<BabyDanger>()
            values().forEach { babyDanger ->
                if (babyDanger.objectIds.contains(objectId) && !foundDangers.contains(babyDanger))
                    foundDangers.add(babyDanger)
            }
            return foundDangers
        }

        /**
         * Converts a list of dangers as string to a list of BabyDanger enums
         * @param [dangers] the string list that should be turned into a list of BabyDanger enums
         * @return a mutable list of BabyDangers based on the string list. Unknown strings are ignored.
         */
        fun getDangersFromStringList(dangers: List<String>?): MutableList<BabyDanger> {
            val babyDangers = mutableListOf<BabyDanger>()
            dangers?.forEach { danger ->
                values().find { danger == it.name }?.let { dangerEnum ->
                    if (!babyDangers.contains(dangerEnum))
                        babyDangers.add(dangerEnum)
                }
            }
            return babyDangers
        }

        /**
         * Converts a list of BabyDangers to a set of strings with the enum names
         * @param [babyDangers] the list of BabyDangers that should be converted to a string-set
         * @return The String-Set with the BabyDanger names from the param
         */
        fun getStringListFromBabyDangers(babyDangers: List<BabyDanger>?): Set<String> {
            val dangers = mutableListOf<String>()
            babyDangers?.forEach {
                dangers.add(it.name)
            }
            return dangers.toSet()
        }
    }


    /**
     * @return an Intent with the textual information about the given BabyDanger to share with another application (e.g. a messenger or mail app)
     * @param [context]
     * @param [babyName] to use in resolved strings (if applicable)
     * @param [shoppingNetwork] for which the links should be determined
     */
    fun getShareIntent(context: Context, babyName: String, shoppingNetwork: ShoppingNetwork) = Intent().apply {
        action = Intent.ACTION_SEND
        type = "text/plain"

        val titleString = context.getString(title)
        val subject = context.getString(R.string.share_subject, titleString)
        putExtra(Intent.EXTRA_SUBJECT, subject)
        var shareText = "*" + context.getString(title) + "*" + System.lineSeparator()
        shareText += context.getString(description, babyName) + System.lineSeparator()
        getLink(context, shoppingNetwork)?.let { shareText += it.toString() + System.lineSeparator() }
        shareText += System.lineSeparator()
        shareText += context.getString(R.string.share_brought_to_you_by)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    /**
     * @return The link of the current BabyDanger as Uri or null if there is no link assigned
     * @param [context]
     * @param [shoppingNetwork] for which the link should be returned
     */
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