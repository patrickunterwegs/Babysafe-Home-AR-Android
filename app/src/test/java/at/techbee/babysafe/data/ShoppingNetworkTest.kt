package at.techbee.babysafe.data

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import org.junit.Test
import java.util.*

class ShoppingNetworkTest {

    @Test
    fun testGetDisplayNames() {
        val names = ShoppingNetwork.getDisplayNames(listOf(ShoppingNetwork.AMAZON_DE, ShoppingNetwork.AMAZON_DE, ShoppingNetwork.BABY_WALZ_AT))
        assertEquals(2, names.size)
        assertTrue(names.contains(ShoppingNetwork.AMAZON_DE.displayName))
        assertTrue(names.contains(ShoppingNetwork.BABY_WALZ_AT.displayName))
    }

    @Test
    fun testGetShoppingNetworksForCountry_AT() {
        val sn = ShoppingNetwork.getShoppingNetworksForCountry("at")
        assertTrue(sn.contains(ShoppingNetwork.AMAZON_DE))
//        assertTrue(sn.contains(ShoppingNetwork.BABY_WALZ_AT))
//        assertTrue(sn.contains(ShoppingNetwork.ALIEXPRESS))
    }

    @Test
    fun testGetShoppingNetworksForCountry_any() {
        val sn = ShoppingNetwork.getShoppingNetworksForCountry(Locale.ROOT.country)
        assertTrue(sn.contains(ShoppingNetwork.ALIEXPRESS))
    }
}