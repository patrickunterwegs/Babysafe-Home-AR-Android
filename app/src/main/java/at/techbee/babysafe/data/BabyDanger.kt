package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
    @StringRes val title: Int,
    @StringRes val description: Int,
    @DrawableRes val image: Int,
    private val linkAliExpress: Uri?,
    private val linkAmazonDE: Uri?,
    private val linkAmazonFR: Uri?,
    private val linkAmazonIT: Uri?,
    private val linkAmazonES: Uri?,
    private val linkAmazonUK: Uri?,
    private val linkAmazonNL: Uri?,
    private val linkAmazonCOM: Uri?,
    private val linkAmazonCA: Uri?,
    private val linkAmazonSE: Uri?,
    private val linkBabyWalzAT: Int?,
    private val linkBabyWalzDE: Int?,
    private val linkBabyWalzCH: Int?,
    var isUnlocked: Boolean = false,
    var isBanned: Boolean = false,
    var isCurDetected: Boolean = false,
    var isNewInSession: Boolean = false
    ) {
    POWER(
        listOf(255),
        R.string.danger_power_title,
        R.string.danger_power_text,
        R.drawable.ic_electric_shock,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9v3rR1"),
        linkAmazonDE = Uri.parse("https://amzn.to/3urWwM5"),
        linkAmazonFR = Uri.parse("https://amzn.to/3EslRZY"),
        linkAmazonIT = Uri.parse("https://amzn.to/3OAMBvE"),
        linkAmazonES = Uri.parse("https://amzn.to/38j5N0D"),
        linkAmazonUK = Uri.parse("https://amzn.to/3vyt0DG"),
        linkAmazonNL = Uri.parse("https://amzn.to/3rMmUhW"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3MtijcE"),
        linkAmazonCA = Uri.parse("https://amzn.to/3K9zXAC"),
        linkAmazonSE = Uri.parse("https://amzn.to/3LeTjFE"),
        null,
        null,
        null
    ),
    TOILETWATER(
        listOf(125, 457, 459),
        R.string.danger_toiletwater_title,
        R.string.danger_toiletwater_text,
        R.drawable.ic_drown,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_A2MrGT"),
        linkAmazonDE = Uri.parse("https://amzn.to/3xjb2Yu"),
        linkAmazonFR = Uri.parse("https://amzn.to/36mt6ps"),
        linkAmazonIT = Uri.parse("https://amzn.to/3vFW8Jp"),
        linkAmazonES = Uri.parse("https://amzn.to/3OrQxyS"),
        linkAmazonUK = Uri.parse("https://amzn.to/3EGejCX"),
        linkAmazonNL = Uri.parse("https://amzn.to/3v7YJNd"),
        linkAmazonCOM = Uri.parse("https://amzn.to/390j3HC"),
        linkAmazonCA = Uri.parse("https://amzn.to/3ECMStJ"),
        linkAmazonSE = Uri.parse("https://amzn.to/3kcToxC"),
        null,
        null,
        null
    ),
    FURNITURE_TIPOVER(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_tipover_title,
        R.string.danger_furniture_tipover_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AWRwCr"),
        linkAmazonDE = Uri.parse("https://amzn.to/3JtFEc0"),
        linkAmazonFR = Uri.parse("https://amzn.to/3jO9nCh"),
        linkAmazonIT = Uri.parse("https://amzn.to/3k8OsKs"),
        linkAmazonES = Uri.parse("https://amzn.to/37yVpBX"),
        linkAmazonUK = Uri.parse("https://amzn.to/38mlSCJ"),
        linkAmazonNL = Uri.parse("https://amzn.to/3vJCpbX"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3vxN898"),
        linkAmazonCA = Uri.parse("https://amzn.to/3ECMStJ"),
        linkAmazonSE = Uri.parse("https://amzn.to/3k95xE4"),
        null,
        null,
        null
    ),
    FURNITURE_FALLING(
        listOf(217, 316, 317, 364, 379, 492),
        R.string.danger_furniture_fallingof_title,
        R.string.danger_furniture_fallingof_text,
        R.drawable.ic_burn,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    FURNITURE_EDGE(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_edges_title,
        R.string.danger_furniture_edges_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_ATl7vH"),
        linkAmazonDE = Uri.parse("https://amzn.to/3KtcV8T"),
        linkAmazonFR = Uri.parse("https://amzn.to/3Md7BH3"),
        linkAmazonIT = Uri.parse("https://amzn.to/3EGiRsV"),
        linkAmazonES = Uri.parse("https://amzn.to/3k5Mjzd"),
        linkAmazonUK = Uri.parse("https://amzn.to/37BKDLc"),
        linkAmazonNL = Uri.parse("https://amzn.to/3ELbpgk"),
        linkAmazonCOM = Uri.parse("https://amzn.to/38iBwit"),
        linkAmazonCA = Uri.parse("https://amzn.to/38iUJ3z"),
        linkAmazonSE = Uri.parse("https://amzn.to/3vHbihn"),
        null,
        null,
        null
    ),
    FURNITURE_DRAWER(
        listOf(217, 364, 379, 492),
        R.string.danger_furniture_drawer_title,
        R.string.danger_furniture_drawer_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_ALZLZH"),
        linkAmazonDE = Uri.parse("https://amzn.to/3JtBwc0"),
        linkAmazonFR = Uri.parse("https://amzn.to/3rA31KX"),
        linkAmazonIT = Uri.parse("https://amzn.to/3OscFJD"),
        linkAmazonES = Uri.parse("https://amzn.to/3Kde57n"),
        linkAmazonUK = Uri.parse("https://amzn.to/3xQakT0"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OJVNhE"),
        linkAmazonCOM = Uri.parse("https://amzn.to/394M4C1"),
        linkAmazonCA = Uri.parse("https://amzn.to/3OvPApl"),
        linkAmazonSE = Uri.parse("https://amzn.to/38lLAHu"),
        null,
        null,
        null
    ),
    PLANT_POISON(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_poison_title,
        R.string.danger_plant_poison_text,
        R.drawable.ic_poison,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    PLANT_STING(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_sting_title,
        R.string.danger_plant_sting_text,
        R.drawable.ic_hurt,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    PLANT_SOIL(
        listOf(263, 379, 491, 547),
        R.string.danger_plant_soil_title,
        R.string.danger_plant_soil_text,
        R.drawable.ic_poison,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9RygBZ"),
        linkAmazonDE = Uri.parse("https://amzn.to/3jprGxm"),
        linkAmazonFR = Uri.parse("https://amzn.to/36I4R5j"),
        linkAmazonIT = Uri.parse("https://amzn.to/3vcIy1f"),
        linkAmazonES = Uri.parse("https://amzn.to/3rOxoxj"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Kazo9M"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OsfeeJ"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K8H5xd"),
        linkAmazonCA = Uri.parse("https://amzn.to/3v8Jnbp"),
        linkAmazonSE = Uri.parse("https://amzn.to/3OufWbr"),
        null,
        null,
        null
    ),
    WASHING_MACHINE(
        listOf(40),
        R.string.danger_washingmachine_title,
        R.string.danger_washingmachine_text,
        R.drawable.ic_suffocation,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_ALZLZH"),
        linkAmazonDE = Uri.parse("https://amzn.to/3KuEwq6"),
        linkAmazonFR = Uri.parse("https://amzn.to/37kEP8J"),
        linkAmazonIT = Uri.parse("https://amzn.to/38inBIY"),
        linkAmazonES = Uri.parse("https://amzn.to/3xLYEk0"),
        linkAmazonUK = Uri.parse("https://amzn.to/38iVrxr"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OrQnrg"),
        linkAmazonCOM = Uri.parse("https://amzn.to/36CK1En"),
        linkAmazonCA = Uri.parse("https://amzn.to/3K87NWs"),
        linkAmazonSE = Uri.parse("https://amzn.to/38lLAHu"),
        null,
        null,
        null
    ),
    HEATING(
        listOf(284),
        R.string.danger_radiator_title,
        R.string.danger_radiator_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AtR09Z"),
        linkAmazonDE = Uri.parse("https://amzn.to/3E0x5EP"),
        linkAmazonFR = Uri.parse("https://amzn.to/37kFjM5"),
        linkAmazonIT = Uri.parse("https://amzn.to/3rMSkVM"),
        linkAmazonES = Uri.parse("https://amzn.to/38i6yqy"),
        linkAmazonUK = Uri.parse("https://amzn.to/3xTPj9N"),
        linkAmazonNL = Uri.parse("https://amzn.to/3EHt20a"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3MleSVi"),
        linkAmazonCA = Uri.parse("https://amzn.to/3s8g1Ij"),
        linkAmazonSE = Uri.parse("https://amzn.to/3k88dlb"),
        null,
        null,
        null
    ),
    LIGHTBULB(
        listOf(57, 224, 269, 571),
        R.string.danger_lightbulb_title,
        R.string.danger_lightbulb_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AYrbWP"),
        linkAmazonDE = Uri.parse("https://amzn.to/3DWJv0p"),
        linkAmazonFR = Uri.parse("https://amzn.to/3JRtYA8"),
        linkAmazonIT = Uri.parse("https://amzn.to/38fg91o"),
        linkAmazonES = Uri.parse("https://amzn.to/3rK73Ar"),
        linkAmazonUK = Uri.parse("https://amzn.to/3rNnjRz"),
        linkAmazonNL = Uri.parse("https://amzn.to/3k8KLEu"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3Oyind1"),
        linkAmazonCA = Uri.parse("https://amzn.to/3OwfZU8"),
        linkAmazonSE = Uri.parse("https://amzn.to/3kbjvFr"),
        null,
        null,
        null
    ),
    DOOR_PINCH(
        listOf(190, 258),
        R.string.danger_door_pinch_title,
        R.string.danger_door_pinch_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AYkDmR"),
        linkAmazonDE = Uri.parse("https://amzn.to/3O3IBDG"),
        linkAmazonFR = Uri.parse("https://amzn.to/3EvMOvF"),
        linkAmazonIT = Uri.parse("https://amzn.to/37ARfth"),
        linkAmazonES = Uri.parse("https://amzn.to/3MwkgFf"),
        linkAmazonUK = Uri.parse("https://amzn.to/37JOEwV"),
        linkAmazonNL = Uri.parse("https://amzn.to/3rN8tKu"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3MmBrsH"),
        linkAmazonCA = Uri.parse("https://amzn.to/3v3ObyC"),
        linkAmazonSE = Uri.parse("https://amzn.to/3vEUGai"),
        null,
        null,
        null
    ),
    DOOR_PINCHBACK(
        listOf(190, 258),
        R.string.danger_door_pinchback_title,
        R.string.danger_door_pinchback_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AtHMrz"),
        linkAmazonDE = Uri.parse("https://amzn.to/3LX13Mn"),
        linkAmazonFR = Uri.parse("https://amzn.to/3EmCZjJ"),
        linkAmazonIT = Uri.parse("https://amzn.to/3Kdb3Qx"),
        linkAmazonES = Uri.parse("https://amzn.to/3k7UFGl"),
        linkAmazonUK = Uri.parse("https://amzn.to/3rQ3JnI"),
        linkAmazonNL = Uri.parse("https://amzn.to/3rPMtPj"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K7PJf6"),
        linkAmazonCA = Uri.parse("https://amzn.to/3MoAK1X"),
        linkAmazonSE = Uri.parse("https://amzn.to/3vazKZB"),
        null,
        null,
        null
    ),
    DOOR_LOCKOUT(
        listOf(190, 258),
        R.string.danger_door_lockout_title,
        R.string.danger_door_lockout_text,
        R.drawable.ic_general_danger,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9xX5WX"),
        linkAmazonDE = Uri.parse("https://amzn.to/3us0uEt"),
        linkAmazonFR = Uri.parse("https://amzn.to/3rAtg3X"),
        linkAmazonIT = Uri.parse("https://amzn.to/3KcoDUr"),
        linkAmazonES = Uri.parse("https://amzn.to/3rJ9t2v"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Mo0pIc"),
        linkAmazonNL = Uri.parse("https://amzn.to/3Ms01Zf"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3rMml7R"),
        linkAmazonCA = Uri.parse("https://amzn.to/3vBOwHJ"),
        linkAmazonSE = Uri.parse("https://amzn.to/3Oy14Zq"),
        null,
        null,
        null
    ),
    WINDOW(
        listOf(242, 519),
        R.string.danger_window_title,
        R.string.danger_window_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AX0RiP"),
        linkAmazonDE = Uri.parse("https://amzn.to/3usE06m"),
        linkAmazonFR = Uri.parse("https://amzn.to/36qHb5s"),
        linkAmazonIT = Uri.parse("https://amzn.to/3vka0dz"),
        linkAmazonES = Uri.parse("https://amzn.to/3Oxk6iG"),
        linkAmazonUK = Uri.parse("https://amzn.to/3OyNW6w"),
        linkAmazonNL = Uri.parse("https://amzn.to/3Oz0nz1"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K1Ffhq"),
        linkAmazonCA = Uri.parse("https://amzn.to/3K81lPr"),
        linkAmazonSE = Uri.parse("https://amzn.to/3LbhIMr"),
        null,
        null,
        null
    ),
    STAIRS(
        listOf(),
        R.string.danger_stairs_title,
        R.string.danger_stairs_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AK66fN"),
        linkAmazonDE = Uri.parse("https://amzn.to/3uqZbWk"),
        linkAmazonFR = Uri.parse("https://amzn.to/3Oi1wuF"),
        linkAmazonIT = Uri.parse("https://amzn.to/38i5uTs"),
        linkAmazonES = Uri.parse("https://amzn.to/3k9UA5c"),
        linkAmazonUK = Uri.parse("https://amzn.to/3EFIt9m"),
        linkAmazonNL = Uri.parse("https://amzn.to/3EKMcCl"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K7JHvb"),
        linkAmazonCA = Uri.parse("https://amzn.to/3rM2OEx"),
        linkAmazonSE = Uri.parse("https://amzn.to/3k5ukZw"),
        null,
        null,
        null
    ),
    HOT_WATER(
        listOf(21, 192, 201, 260),
        R.string.danger_hotwater_title,
        R.string.danger_hotwater_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9fyCuX"),
        linkAmazonDE = Uri.parse("https://amzn.to/3LQdsSo"),
        linkAmazonFR = Uri.parse("https://amzn.to/3vqdytx"),
        linkAmazonIT = Uri.parse("https://amzn.to/3k8PtCg"),
        linkAmazonES = Uri.parse("https://amzn.to/3rJSFs4"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Mq8FqZ"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OyNLYU"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K6Ty4u"),
        linkAmazonCA = Uri.parse("https://amzn.to/3v5h7q0"),
        linkAmazonSE = Uri.parse("https://amzn.to/3k5LtCv"),
        null,
        null,
        null
    ),
    BOILER(
        listOf(21, 192, 201, 260),
        R.string.danger_boiler_title,
        R.string.danger_boiler_text,
        R.drawable.ic_poison,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_Ad2u1D"),
        linkAmazonDE = Uri.parse("https://amzn.to/3v0uTc0"),
        linkAmazonFR = Uri.parse("https://amzn.to/36ocwpp"),
        linkAmazonIT = Uri.parse("https://amzn.to/3K5XFxr"),
        linkAmazonES = Uri.parse("https://amzn.to/3rNmW9D"),
        linkAmazonUK = Uri.parse("https://amzn.to/37BJOSC"),
        linkAmazonNL = Uri.parse("https://amzn.to/3rMm052"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3OvjlGG"),
        linkAmazonCA = Uri.parse("https://amzn.to/37wrASx"),
        linkAmazonSE = Uri.parse("https://amzn.to/3KfcCgK"),
        null,
        null,
        null
    ),
    SUPPLIES(
        listOf(229, 387, 489, 620),
        R.string.danger_cleaning_supplies_title,
        R.string.danger_cleaning_supplies_text,
        R.drawable.ic_poison,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AYOmND"),
        linkAmazonDE = Uri.parse("https://amzn.to/3E00ZJ1"),
        linkAmazonFR = Uri.parse("https://amzn.to/3OijOfs"),
        linkAmazonIT = Uri.parse("https://amzn.to/3v79oYu"),
        linkAmazonES = Uri.parse("https://amzn.to/3OKVaV9"),
        linkAmazonUK = Uri.parse("https://amzn.to/3MmuaJe"),
        linkAmazonNL = Uri.parse("https://amzn.to/3vcL3k9"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3EFu0KH"),
        linkAmazonCA = Uri.parse("https://amzn.to/3K9ogKf"),
        linkAmazonSE = Uri.parse("https://amzn.to/36LbHHm"),
        null,
        null,
        null
    ),
    SOFA(
        listOf(183, 291, 376),
        R.string.danger_sofa_title,
        R.string.danger_sofa_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9RGrp9"),
        linkAmazonDE = Uri.parse("https://amzn.to/3v0uBSs"),
        linkAmazonFR = Uri.parse("https://amzn.to/3voaRZn"),
        linkAmazonIT = Uri.parse("https://amzn.to/3EId3PE"),
        linkAmazonES = Uri.parse("https://amzn.to/3OxjJEO"),
        linkAmazonUK = Uri.parse("https://amzn.to/3vFYeZN"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OxXyy6"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3vBCzSn"),
        linkAmazonCA = Uri.parse("https://amzn.to/3L35YLT"),
        linkAmazonSE = Uri.parse("https://amzn.to/3K5tK8R"),
        null,
        null,
        null
    ),
    OVEN(
        listOf(177, 211, 226, 302, 336, 438, 554),
        R.string.danger_oven_title,
        R.string.danger_oven_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://amzn.to/3JuB39H"),            // No AliExpress Product!
        linkAmazonDE = Uri.parse("https://amzn.to/3JuB39H"),
        linkAmazonFR = Uri.parse("https://amzn.to/3JSAsib"),
        linkAmazonIT = Uri.parse("https://amzn.to/3kpHFfD"),
        linkAmazonES = Uri.parse("https://amzn.to/3Kb346y"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Mr600h"),
        linkAmazonNL = Uri.parse("https://amzn.to/3vAxB8y"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K8NV5u"),
        linkAmazonCA = Uri.parse("https://amzn.to/37BwbTa"),
        linkAmazonSE = Uri.parse("https://amzn.to/3k5JVsb"),
        null,
        null,
        null
    ),
    OVENSWITCH(
        listOf(177, 211, 226, 302, 554),
        R.string.danger_ovenswitch_title,
        R.string.danger_ovenswitch_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_AkNyFV"),
        linkAmazonDE = Uri.parse("https://amzn.to/3DX6FUm"),
        linkAmazonFR = Uri.parse("https://amzn.to/3uRDYoY"),
        linkAmazonIT = Uri.parse("https://amzn.to/3k93Sy5"),
        linkAmazonES = Uri.parse("https://amzn.to/3EJ7UHd"),
        linkAmazonUK = Uri.parse("https://amzn.to/3k5YFXN"),
        linkAmazonNL = Uri.parse("https://amzn.to/36KgBo2"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K1FR6R"),
        linkAmazonCA = Uri.parse("https://amzn.to/3EFtI6f"),
        linkAmazonSE = Uri.parse("https://amzn.to/3K5lEgo"),
        null,
        null,
        null
    ),
    ROPES(
        listOf(103, 104, 118, 196, 242, 289, 519, 573),
        R.string.danger_ropes_title,
        R.string.danger_ropes_text,
        R.drawable.ic_suffocation,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    CANDLE(
        listOf(254, 292, 485),
        R.string.danger_candle_title,
        R.string.danger_candle_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_A7ofYx"),
        linkAmazonDE = Uri.parse("https://amzn.to/3usDipI"),
        linkAmazonFR = Uri.parse("https://amzn.to/3jMhlvw"),
        linkAmazonIT = Uri.parse("https://amzn.to/3OCNOmy"),
        linkAmazonES = Uri.parse("https://amzn.to/3saIQ6X"),
        linkAmazonUK = Uri.parse("https://amzn.to/3K5izgg"),
        linkAmazonNL = Uri.parse("https://amzn.to/3K59GmY"),
        linkAmazonCOM = Uri.parse("https://amzn.to/394BjQ5"),
        linkAmazonCA = Uri.parse("https://amzn.to/3K9CGdk"),
        linkAmazonSE = Uri.parse("https://amzn.to/3KiUhQc"),
        null,
        null,
        null
    ),
    HAIR(
        listOf(146, 297),
        R.string.danger_hair_title,
        R.string.danger_hair_text,
        R.drawable.ic_hurt,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    RAILING(
        listOf(),
        R.string.danger_railing_title,
        R.string.danger_railing_text,
        R.drawable.ic_suffocation,
        Uri.parse("https://s.click.aliexpress.com/e/_A6AlC9"),
        Uri.parse("https://amzn.to/39xHz3d"),
        Uri.parse("https://amzn.to/3s7L5b3"),
        Uri.parse("https://amzn.to/3vUr20U"),
        Uri.parse("https://amzn.to/3OOHqZf"),
        Uri.parse("https://amzn.to/3LBbTbr"),
        Uri.parse("https://amzn.to/38GN3YW"),
        Uri.parse("https://amzn.to/3LDPPN5"),
        Uri.parse("https://amzn.to/3vQbzPi"),
        Uri.parse("https://amzn.to/3MHbPqD"),
        null,
        null,
        null
    ),
    DISHWASHER(
        listOf(607),
        R.string.danger_dishwasher_title,
        R.string.danger_dishwasher_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_ALZLZH"),
        linkAmazonDE = Uri.parse("https://amzn.to/3DZZnPt"),
        linkAmazonFR = Uri.parse("https://amzn.to/3EqJYI8"),
        linkAmazonIT = Uri.parse("https://amzn.to/3vbe5k1"),
        linkAmazonES = Uri.parse("https://amzn.to/3kcEJT6"),
        linkAmazonUK = Uri.parse("https://amzn.to/3kpIS6F"),
        linkAmazonNL = Uri.parse("https://amzn.to/3Mq8gEZ"),
        linkAmazonCOM = Uri.parse("https://amzn.to/394M4C1"),
        linkAmazonCA = Uri.parse("https://amzn.to/3OvPApl"),
        linkAmazonSE = Uri.parse("https://amzn.to/38lLAHu"),
        null,
        null,
        null
    ),
    CABLE(
        listOf(61, 479, 573),
        R.string.danger_cable_title,
        R.string.danger_cable_text,
        R.drawable.ic_electric_shock,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9I0Vlz"),
        linkAmazonDE = Uri.parse("https://amzn.to/35YYNoN"),
        linkAmazonFR = Uri.parse("https://amzn.to/3ryyzBb"),
        linkAmazonIT = Uri.parse("https://amzn.to/3Lc8AqJ"),
        linkAmazonES = Uri.parse("https://amzn.to/3xNYgkY"),
        linkAmazonUK = Uri.parse("https://amzn.to/3v7WXM3"),
        linkAmazonNL = Uri.parse("https://amzn.to/3OxXqyC"),
        linkAmazonCOM = Uri.parse("https://amzn.to/36CKZk2"),
        linkAmazonCA = Uri.parse("https://amzn.to/3vWP3V9"),
        linkAmazonSE = Uri.parse("https://amzn.to/38g73kX"),
        null,
        null,
        null
    ),
    POOL(
        listOf(260),
        R.string.danger_pool_title,
        R.string.danger_pool_text,
        R.drawable.ic_drown,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_9ijPoj"),
        linkAmazonDE = Uri.parse("https://amzn.to/3rbRD7W"),
        linkAmazonFR = Uri.parse("https://amzn.to/3uQF2cq"),
        linkAmazonIT = Uri.parse("https://amzn.to/3KcsmB2"),
        linkAmazonES = Uri.parse("https://amzn.to/3v9SxnK"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Le6ff6"),
        linkAmazonNL = Uri.parse("https://amzn.to/3v9bZRA"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3v4igOz"),
        linkAmazonCA = Uri.parse("https://amzn.to/3MqbOap"),
        linkAmazonSE = Uri.parse("https://amzn.to/3LbP8us"),
        null,
        null,
        null
    ),
    KNIFE(
        listOf(20, 59, 66, 73, 93, 95, 105, 186, 277, 320, 356, 531),
        R.string.danger_knife_title,
        R.string.danger_knife_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_98SBAX"),
        linkAmazonDE = Uri.parse("https://amzn.to/3uqRf7y"),
        linkAmazonFR = Uri.parse("https://amzn.to/3Eq6D7z"),
        linkAmazonIT = Uri.parse("https://amzn.to/3Mr4Ce5"),
        linkAmazonES = Uri.parse("https://amzn.to/3v8FLWM"),
        linkAmazonUK = Uri.parse("https://amzn.to/3vCruRi"),
        linkAmazonNL = Uri.parse("https://amzn.to/3Mxisff"),
        linkAmazonCOM = Uri.parse("https://amzn.to/37z3w1k"),
        linkAmazonCA = Uri.parse("https://amzn.to/3v9GOpy"),
        linkAmazonSE = Uri.parse("https://amzn.to/3Lff1tb"),
        null,
        null,
        null
    ),
    BAG(
        listOf(434, 588, 617),
        R.string.danger_bag_title,
        R.string.danger_bag_text,
        R.drawable.ic_suffocation,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    TOY(
        listOf(22, 331),
        R.string.danger_toy_title,
        R.string.danger_toy_text,
        R.drawable.ic_general_danger,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    SMALL_ITEMS(
        listOf(22, 117, 152, 176, 252, 331),
        R.string.danger_smallitems_title,
        R.string.danger_smallitems_text,
        R.drawable.ic_suffocation,
        null,
        null,
        null,
        null,
        null,
        null,
         null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    BATTERY(
        listOf(70),
        R.string.danger_battery_title,
        R.string.danger_battery_text,
        R.drawable.ic_poison,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    CUTLERY(
        listOf(59, 320, 356, 504, 531),
        R.string.danger_cutlery_title,
        R.string.danger_cutlery_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_APauDD"),
        linkAmazonDE = Uri.parse("https://amzn.to/3E70H3m"),
        linkAmazonFR = Uri.parse("https://amzn.to/3xvcGq6"),
        linkAmazonIT = Uri.parse("https://amzn.to/3k5eX3i"),
        linkAmazonES = Uri.parse("https://amzn.to/3k3Ct0J"),
        linkAmazonUK = Uri.parse("https://amzn.to/3MobBo8"),
        linkAmazonNL = Uri.parse("https://amzn.to/3rOfiM6"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3xNjRKb"),
        linkAmazonCA = Uri.parse("https://amzn.to/3k5LIgF"),
        linkAmazonSE = Uri.parse("https://amzn.to/3EJ5jg7"),
        null,
        null,
        null
    ),
    COVER(
        listOf(239, 249, 277),
        R.string.danger_cover_title,
        R.string.danger_cover_text,
        R.drawable.ic_suffocation,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null,
        null
    ),
    MIRROR(
        listOf(348),
        R.string.danger_mirror_title,
        R.string.danger_mirror_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_99ezSJ"),
        linkAmazonDE = Uri.parse("https://amzn.to/3JzPSrK"),
        linkAmazonFR = Uri.parse("https://amzn.to/3vpvC6P"),
        linkAmazonIT = Uri.parse("https://amzn.to/3EJ6HQb"),
        linkAmazonES = Uri.parse("https://amzn.to/3k5xRXV"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Kd0PQe"),
        linkAmazonNL = Uri.parse("https://amzn.to/3vaxqBN"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3K7Mm89"),
        linkAmazonCA = Uri.parse("https://amzn.to/3Ms0R86"),
        linkAmazonSE = Uri.parse("https://amzn.to/3rJgQHd"),
        null,
        null,
        null
    ),
    FIREPLACE(
        listOf(292),
        R.string.danger_fireplace_title,
        R.string.danger_fireplace_text,
        R.drawable.ic_burn,
        linkAliExpress = Uri.parse("https://s.click.aliexpress.com/e/_ArtoJz"),
        linkAmazonDE = Uri.parse("https://amzn.to/3v9UNKu"),
        linkAmazonFR = Uri.parse("https://amzn.to/3Me0XAa"),
        linkAmazonIT = Uri.parse("https://amzn.to/3xPRviI"),
        linkAmazonES = Uri.parse("https://amzn.to/3Kdc4rP"),
        linkAmazonUK = Uri.parse("https://amzn.to/3OrOHhs"),
        linkAmazonNL = Uri.parse("https://amzn.to/3K5gcu1"),
        linkAmazonCOM = Uri.parse("https://amzn.to/37ycwUr"),
        linkAmazonCA = Uri.parse("https://amzn.to/3EG87uD"),
        linkAmazonSE = Uri.parse("https://amzn.to/3v9rngL"),
        null,
        null,
        null
    ),
    WEAPONS(
        listOf(85, 386, 394, 398, 435, 470, 487, 565),
        R.string.danger_weapons_title,
        R.string.danger_weapons_text,
        R.drawable.ic_hurt,
        linkAliExpress = Uri.parse("https://amzn.to/3xfRqEu"),                // no AliExpress Product!!!
        linkAmazonDE = Uri.parse("https://amzn.to/3xfRqEu"),
        linkAmazonFR = Uri.parse("https://amzn.to/3Elnicx"),
        linkAmazonIT = Uri.parse("https://amzn.to/3LccEYh"),
        linkAmazonES = Uri.parse("https://amzn.to/3OAXXA7"),
        linkAmazonUK = Uri.parse("https://amzn.to/3Lc9bIZ"),
        linkAmazonNL = Uri.parse("https://amzn.to/3vcGG8K"),
        linkAmazonCOM = Uri.parse("https://amzn.to/3OvwTCd"),
        linkAmazonCA = Uri.parse("https://amzn.to/3ECZQaN"),
        linkAmazonSE = Uri.parse("https://amzn.to/3vclcc7"),
        null,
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

        fun getAllPossibleObjectIds(): Set<Int> {
            val objectIds = mutableSetOf<Int>()
            values().forEach { objectIds.addAll(it.objectIds) }
            return objectIds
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
        getLink(shoppingNetwork)?.let { shareText += it.toString() + System.lineSeparator() }
        shareText += System.lineSeparator()
        shareText += context.getString(R.string.share_brought_to_you_by)
        putExtra(Intent.EXTRA_TEXT, shareText)
    }

    /**
     * @return The link of the current BabyDanger as Uri or null if there is no link assigned
     * @param [shoppingNetwork] for which the link should be returned
     */
    fun getLink(shoppingNetwork: ShoppingNetwork): Uri? {

        return when(shoppingNetwork) {
            //ShoppingNetwork.BABY_WALZ_AT -> linkBabyWalzAT
            //ShoppingNetwork.BABY_WALZ_DE -> linkBabyWalzDE
            //ShoppingNetwork.BABY_WALZ_CH -> linkBabyWalzCH
            ShoppingNetwork.AMAZON_DE -> linkAmazonDE
            ShoppingNetwork.AMAZON_FR -> linkAmazonFR
            ShoppingNetwork.AMAZON_IT -> linkAmazonIT
            ShoppingNetwork.AMAZON_ES -> linkAmazonES
            ShoppingNetwork.AMAZON_UK -> linkAmazonUK
            ShoppingNetwork.AMAZON_NL -> linkAmazonNL
            ShoppingNetwork.AMAZON_COM -> linkAmazonCOM
            ShoppingNetwork.AMAZON_CA -> linkAmazonCA
            ShoppingNetwork.AMAZON_SE -> linkAmazonSE
            ShoppingNetwork.ALIEXPRESS -> linkAliExpress
            else -> linkAmazonCOM
        }
    }
}