package at.techbee.babysafe


enum class BabyDanger(
    val objectIds: List<Int>,
    val title: Int?,
    val description: Int?,
    val image: Int?,
    val link: Int?
) {
    POWER(
        listOf(255),
        R.string.danger_power_title,
        R.string.danger_power_text,
        R.drawable.ic_poison,
        R.string.danger_power_link
    ),
    TOILETWATER(
        listOf(457,459),
        R.string.danger_toiletwater_title,
        R.string.danger_toiletwater_text,
        R.drawable.ic_poison,
        R.string.danger_toiletwater_link
    ),
    TOILETSTONE(
        listOf(457,459),
        R.string.danger_toiletstone_title,
        R.string.danger_toiletstone_text,
        R.drawable.ic_poison,
        null
    ),

    FURNITURE_TIPOVER(
        listOf(492,217,379),
        R.string.danger_furniture_tipover_title,
        R.string.danger_furniture_tipover_text,
        R.drawable.ic_poison,
        null
    ),
    FURNITURE_FALLING(
        listOf(492,217,379),
        R.string.danger_furniture_fallingof_title,
        R.string.danger_furniture_fallingof_text,
        R.drawable.ic_poison,
        null
    ),
    FURNITURE_EDGE(
        listOf(492,217,379),
        R.string.danger_furniture_edges_title,
        R.string.danger_furniture_edges_text,
        R.drawable.ic_poison,
        R.string.danger_furniture_edges_link
    ),
    FURNITURE_DRAWER(
        listOf(492,217,379),
        R.string.danger_furniture_drawer_title,
        R.string.danger_furniture_drawer_text,
        R.drawable.ic_poison,
        R.string.danger_furniture_drawer_link
    ),
    PLANT_POISON(
        listOf(263,379,547),
        R.string.danger_plant_poison_title,
        R.string.danger_plant_poison_text,
        R.drawable.ic_poison,
        null
    ),
    PLANT_STING(
        listOf(263,379,547),
        R.string.danger_plant_sting_title,
        R.string.danger_plant_sting_text,
        R.drawable.ic_poison,
        null
    ),
    PLANT_SOIL(
        listOf(263,379,547),
        R.string.danger_plant_soil_title,
        R.string.danger_plant_soil_text,
        R.drawable.ic_poison,
        R.string.danger_plant_soil_link
    )
}