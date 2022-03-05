package at.techbee.babysafe.wordpress

import at.techbee.babysafe.data.WPPost
import junit.framework.TestCase.*
import org.json.JSONArray
import org.junit.Test

class WPPostTest {

    @Test
    fun getFromResponse_Test() {

        val input = ClassLoader.getSystemResource("posts.json").readText()
        assertNotNull(input)
        val jsonArray = JSONArray(input)
        assertNotNull(jsonArray)

        val posts = WPPost.getFromResponse(jsonArray)
        assertEquals(16, posts.size)
        assertEquals(73, posts.last().id)
        assertEquals("About World History", posts.last().title)
        assertTrue(posts.last().content?.contains("Learn about world history") == true)
        // image uri would return always null in test, so it is not checked here
    }
}