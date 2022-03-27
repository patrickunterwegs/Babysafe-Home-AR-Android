package at.techbee.babysafe

import android.webkit.URLUtil
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import junit.framework.TestCase.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SafetyTipTest  {

    @Test
    fun safetyTip_check_all_uris() {

        val context = InstrumentationRegistry.getInstrumentation().targetContext
        SafetyTip.values().forEach { safetyTip ->
            ShoppingNetwork.values().forEach { shoppingNetwork ->
                safetyTip.getLinks(shoppingNetwork).forEach { link ->
                    assertNotNull(context.getString(link.buttonTextResId))
                    val url = link.uri.toString()
                    assertTrue(URLUtil.isValidUrl(url))
                }
            }
        }
    }
}