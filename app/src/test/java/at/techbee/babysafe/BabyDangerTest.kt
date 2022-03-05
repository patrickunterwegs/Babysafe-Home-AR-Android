package at.techbee.babysafe

import at.techbee.babysafe.data.BabyDanger
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test

class BabyDangerTest  {

    @Test
    fun getDangersForObjectId_Test() {
        val danger = BabyDanger.getDangersForObjectId(263)
        assertEquals(3, danger.size)
        assertTrue(danger.contains(BabyDanger.PLANT_STING))
        assertTrue(danger.contains(BabyDanger.PLANT_POISON))
        assertTrue(danger.contains(BabyDanger.PLANT_SOIL))
    }

    @Test
    fun getDangersFromStringList_Test() {
        val dangerStringList = listOf("PLANT_STING", "WASHING_MACHINE", "LIGHTBULB", "LIGHTBULB")
        val dangerEnumList = BabyDanger.getDangersFromStringList(dangerStringList)

        assertEquals(3, dangerEnumList.size)    // double entries must be ignored
        assertTrue(dangerEnumList.contains(BabyDanger.PLANT_STING))
        assertTrue(dangerEnumList.contains(BabyDanger.WASHING_MACHINE))
        assertTrue(dangerEnumList.contains(BabyDanger.LIGHTBULB))
    }

    @Test
    fun getStringListFromBabyDangers_Test() {
        val dangerEnumList = listOf(BabyDanger.PLANT_STING, BabyDanger.WASHING_MACHINE, BabyDanger.LIGHTBULB)
        val dangerStringList = BabyDanger.getStringListFromBabyDangers(dangerEnumList)

        assertEquals(3, dangerStringList.size)    // double entries must be ignored
        assertTrue(dangerStringList.contains("PLANT_STING"))
        assertTrue(dangerStringList.contains("WASHING_MACHINE"))
        assertTrue(dangerStringList.contains("LIGHTBULB"))
    }
}