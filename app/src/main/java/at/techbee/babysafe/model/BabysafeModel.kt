package at.techbee.babysafe.model

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import at.techbee.babysafe.wordpress.WPPost
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONException
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

class BabysafeModel(application: Application): AndroidViewModel(application) {

    val blogPosts = MutableLiveData<List<WPPost>>(emptyList())

    init {
        getBlogPosts()
    }


    private fun getBlogPosts() {

        val urlWPPost = "https://babysafe.techbee.at/wp-json/wp/v2/posts?_embed&per_page=30"
        val wpPostRequest: JsonArrayRequest = object : JsonArrayRequest(
            Method.GET, urlWPPost, null,
            { response ->
                val wpPosts = mutableListOf<WPPost>()
                //Log.d("jsonResponse", response.toString())

                for(i in 0 until response.length()) {
                    try {
                        val datetime = getZonedDateTimeFromJSON(response, i)
                        val title = getTitleFromJSON(response, i)
                        val content = getContentFromJSON(response, i)
                        val image = getFeaturedImageFromJSON(response, i)

                        val post = WPPost(datetime, title, content, image)
                        wpPosts.add(post)
                        Log.d("PostDatetime", "${post.datetime?.year}-${post.datetime?.monthValue}-${post.datetime?.dayOfMonth}")
                        Log.d("PostTitle", post.title?: "null")
                        Log.d("PostContent", post.content?: "null")
                        Log.d("PostImage", post.image.toString())
                    } catch (e: JSONException) {
                        Log.w("jsonResponse", "Failed to parse JSON response with wp post\n$e")
                    }
                    blogPosts.postValue(wpPosts)
                }
            },
            { error ->
                Log.d("jsonResponse", error.toString())
            }) {
        }
        Volley.newRequestQueue(getApplication()).add(wpPostRequest)
    }

    private fun getZonedDateTimeFromJSON(response: JSONArray, i: Int): ZonedDateTime? {
        try {
            val datetimeWP = response.getJSONObject(i).getString("date_gmt")
            val datetime = ZonedDateTime.ofInstant(Instant.parse(datetimeWP + "Z"), ZoneId.of("GMT"))
            return datetime.withZoneSameInstant(ZoneId.systemDefault())
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse JSON response with wp post date time\n$e")
        } catch (e: DateTimeParseException) {
            Log.w("jsonResponse", "Failed to parse date time from JSON response\n$e")
        }
        return null
    }

    private fun getTitleFromJSON(response: JSONArray, i: Int): String? {
        return try {
            response.getJSONObject(i).getJSONObject("title").getString("rendered")
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }

    private fun getContentFromJSON(response: JSONArray, i: Int): String? {
        return try {
            response.getJSONObject(i).getJSONObject("content").getString("rendered")
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }

    private fun getFeaturedImageFromJSON(response: JSONArray, i: Int): Uri? {
        return try {
            val uriString = response.getJSONObject(i).getJSONObject("_embedded").getJSONArray("wp:featuredmedia").getJSONObject(0).getString("source_url")
            Uri.parse(uriString)
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }


}