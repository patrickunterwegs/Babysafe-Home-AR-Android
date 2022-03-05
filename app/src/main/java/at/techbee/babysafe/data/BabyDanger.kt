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
        R.drawable.ic_flash_alert_outline,
        R.string.danger_power_link
    ),
    TOILETWATER(
        listOf(457, 459),
        R.string.danger_toiletwater_title,
        R.string.danger_toiletwater_text,
        R.drawable.ic_toilet,
        R.string.danger_toiletwater_link
    ),
    TOILETSTONE(
        listOf(457, 459),
        R.string.danger_toiletstone_title,
        R.string.danger_toiletstone_text,
        R.drawable.ic_toilet,
        null
    ),

    FURNITURE_TIPOVER(
        listOf(492, 217, 379),
        R.string.danger_furniture_tipover_title,
        R.string.danger_furniture_tipover_text,
        R.drawable.ic_wardrobe_outline,
        null
    ),
    FURNITURE_FALLING(
        listOf(492, 217, 379),
        R.string.danger_furniture_fallingof_title,
        R.string.danger_furniture_fallingof_text,
        null,
        null
    ),
    FURNITURE_EDGE(
        listOf(492, 217, 379),
        R.string.danger_furniture_edges_title,
        R.string.danger_furniture_edges_text,
        null,
        R.string.danger_furniture_edges_link
    ),
    FURNITURE_DRAWER(
        listOf(492, 217, 379),
        R.string.danger_furniture_drawer_title,
        R.string.danger_furniture_drawer_text,
        null,
        R.string.danger_furniture_drawer_link
    ),
    PLANT_POISON(
        listOf(263, 379, 547),
        R.string.danger_plant_poison_title,
        R.string.danger_plant_poison_text,
        R.drawable.ic_flower_outline,
        null
    ),
    PLANT_STING(
        listOf(263, 379, 547),
        R.string.danger_plant_sting_title,
        R.string.danger_plant_sting_text,
        R.drawable.ic_cactus,
        null
    ),
    PLANT_SOIL(
        listOf(263, 379, 547),
        R.string.danger_plant_soil_title,
        R.string.danger_plant_soil_text,
        R.drawable.ic_flower_outline,
        R.string.danger_plant_soil_link
    ),
    WASHING_MACHINE(
        listOf(40),
        R.string.danger_washingmachine_title,
        R.string.danger_washingmachine_text,
        R.drawable.ic_washing_machine_alert,
        null
    ),
    RADIATOR(
        listOf(284),
        R.string.danger_radiator_title,
        R.string.danger_radiator_text,
        R.drawable.ic_radiator_off,
        R.string.danger_radiator_link
    ),
    LIGHTBULB(
        listOf(57, 269, 571),
        R.string.danger_lightbulb_title,
        R.string.danger_lightbulb_text,
        R.drawable.ic_lightbulb_on_outline,
        R.string.danger_lightbulb_link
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