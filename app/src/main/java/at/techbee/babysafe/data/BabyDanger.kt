package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import at.techbee.babysafe.R


enum class BabyDanger(
    val objectIds: List<Int>,
    val title: Int,
    val description: Int,
    val image: Int?,
    val link: Int?
) {
    POWER(
        listOf(255),
        R.string.danger_power_title,
        R.string.danger_power_text,
        null,
        R.string.link_test_amazon
    ),
    TOILETWATER(listOf(125,457,459),
        R.string.danger_toiletwater_title,
        R.string.danger_toiletwater_text,
        null,
        R.string.link_test_amazon
    ),
    FURNITURE_TIPOVER(listOf(217,364,379,492),
        R.string.danger_furniture_tipover_title,
        R.string.danger_furniture_tipover_text,
        null,
        R.string.link_test_amazon
    ),
    FURNITURE_FALLING(listOf(217,316,317,364,379,492),
        R.string.danger_furniture_fallingof_title,
        R.string.danger_furniture_fallingof_text,
        null,
        null
    ),
    FURNITURE_EDGE(listOf(217,364,379,492),
        R.string.danger_furniture_edges_title,
        R.string.danger_furniture_edges_text,
        null,
        R.string.link_test_amazon
    ),
    FURNITURE_DRAWER(listOf(217,364,379,492),
        R.string.danger_furniture_drawer_title,
        R.string.danger_furniture_drawer_text,
        null,
        null
    ),
    PLANT_POISON(listOf(263,379,491,547),
        R.string.danger_plant_poison_title,
        R.string.danger_plant_poison_text,
        null,
        null
    ),
    PLANT_STING(listOf(263,379,491,547),
        R.string.danger_plant_sting_title,
        R.string.danger_plant_sting_text,
        null,
        null
    ),
    PLANT_SOIL(listOf(263,379,491,547),
        R.string.danger_plant_soil_title,
        R.string.danger_plant_soil_text,
        null,
        null
    ),
    WASHING_MACHINE(listOf(40),
        R.string.danger_washingmachine_title,
        R.string.danger_washingmachine_text,
        null,
        null
    ),
    RADIATOR(listOf(284),
        R.string.danger_radiator_title,
        R.string.danger_radiator_text,
        R.drawable.ic_fire,
        null
    ),
    LIGHTBULB(listOf(57,224,269,571),
        R.string.danger_lightbulb_title,
        R.string.danger_lightbulb_text,
        R.drawable.ic_fire,
        R.string.link_test_amazon
    ),
    DOOR_PINCH(listOf(190,258),
        R.string.danger_door_pinch_title,
        R.string.danger_door_pinch_text,
        null,
        null
    ),
    DOOR_PINCH_BACK(listOf(190,258),
        R.string.danger_door_pinchback_title,
        R.string.danger_door_pinchback_text,
        null,
        null
    ),
    DOOR_LOCKOUT(listOf(190,258),
        R.string.danger_door_lockout_title,
        R.string.danger_door_lockout_text,
        null,
        null
    ),
    WINDOW(listOf(242,519),
        R.string.danger_window_title,
        R.string.danger_window_text,
        null,
        null
    ),
    STAIRS(listOf(),
    R.string.danger_stairs_title,
    R.string.danger_stairs_text,
    null,
    null
    ),
    HOT_WATER(listOf(21,192,201,260),
    R.string.danger_hotwater_title,
    R.string.danger_hotwater_text,
        R.drawable.ic_fire,
    null
    ),
    BOILER(listOf(21,192,201,260),
    R.string.danger_boiler_title,
    R.string.danger_boiler_text,
        R.drawable.ic_fire,
    null
    ),
    CLEANING_SUPPLIES(listOf(229,387,489,620),
    R.string.danger_cleaning_supplies_title,
    R.string.danger_cleaning_supplies_text,
    null,
        R.string.link_test_amazon
    ),
    CHANGING_TABLE(listOf(),
    R.string.danger_changing_table_title,
    R.string.danger_changing_table_text,
    null,
    null
    ),
    SOFA(listOf(183,291,376),
    R.string.danger_sofa_title,
    R.string.danger_sofa_text,
    null,
    null
    ),
    OVEN(listOf(177,211,226,302,336,438,554),
    R.string.danger_oven_title,
    R.string.danger_oven_text,
    null,
    null
    ),
    OVEN2(listOf(177,211,226,302,554),
    R.string.danger_ovenswitch_title,
    R.string.danger_ovenswitch_text,
    null,
    null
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
                    if(!babyDangers.contains(dangerEnum))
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


    fun getShareIntent(context: Context, babyName: String) = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"

            val titleString = context.getString(title)
            val subject = context.getString(R.string.share_subject, titleString)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            var shareText = "*" + context.getString(title) + "*" + System.lineSeparator()
            shareText+= context.getString(description, babyName) + System.lineSeparator()
            link?.let { shareText+= context.getString(link) + System.lineSeparator() }
            shareText += System.lineSeparator()
            shareText += context.getString(R.string.share_brought_to_you_by)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
}