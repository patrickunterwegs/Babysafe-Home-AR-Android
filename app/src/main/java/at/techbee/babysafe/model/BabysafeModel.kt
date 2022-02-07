package at.techbee.babysafe.model

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.wordpress.WPPost
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeParseException

class BabysafeModel(application: Application): AndroidViewModel(application) {

    val blogPosts = MutableLiveData<List<WPPost>>(emptyList())
    val blogPostsCache: String?
    val blogPostsRead: MutableList<String>
    val isRefreshingPosts = MutableLiveData(false)

    private val prefs: SharedPreferences = application.getSharedPreferences(PREFS_MODEL, Context.MODE_PRIVATE)

    val babyDangersUnlocked: MutableList<String>
    val babyDangersBanned: MutableList<String>

    companion object {
        const val PREFS_MODEL = "prefsBabysafeModel"
        const val PREFS_MODEL_CHECKLIST_DANGERS_BANNED = "prefsBabysafeModelChecklistDangersBanned"
        const val PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED = "prefsBabysafeModelChecklistDangersUnlocked"
        const val PREFS_MODEL_NEWS_POSTSREAD = "prefsBabysafeModelNewsPostsread"
        const val PREFS_MODEL_NEWS_CACHE = "prefsBabysafeModelNewsCache"
    }

    init {
        // load Danger status
        babyDangersUnlocked = prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList() ?: mutableListOf()
        babyDangersBanned = prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList() ?: mutableListOf()

        // load Blog posts and status
        blogPostsRead = prefs.getStringSet(PREFS_MODEL_NEWS_POSTSREAD, null)?.toMutableList() ?: mutableListOf()
        blogPostsCache = prefs.getString(PREFS_MODEL_NEWS_CACHE, null)
        loadBlogPosts()
    }

    /**
     * @return The relation between banned dangers and all dangers, a progress of 33 % is returned as 33
     */
    fun getProgress() = (babyDangersBanned.size.toFloat() / BabyDanger.values().size.toFloat() * 100).toInt()

    /**
     * This method first checks if blog posts are present. If not, it loads them from the cache.
     * Additionally the blog posts are refreshed from the server and the cache is updated.
     */
    fun loadBlogPosts() {
        isRefreshingPosts.postValue(true)

        if(blogPostsCache?.isNotEmpty() == true && blogPosts.value?.isNotEmpty() == true)
            processResponse(JSONArray(blogPostsCache))

        val urlWPPost = "https://babysafe.techbee.at/wp-json/wp/v2/posts?_embed&per_page=30&_fields=id,title,content,date_gmt,_links.wp:featuredmedia,_embedded.wp:featuredmedia"
        val wpPostRequest: JsonArrayRequest = object : JsonArrayRequest(
            Method.GET, urlWPPost, null,
            { response ->
                processResponse(response)
                isRefreshingPosts.postValue(false)
                prefs.edit().putString(PREFS_MODEL_NEWS_CACHE, response.toString()).apply()
            },
            { error ->
                isRefreshingPosts.postValue(false)
                Log.d("jsonResponse", error.toString())
            }) {
        }
        Volley.newRequestQueue(getApplication()).add(wpPostRequest)
    }

    private fun processResponse(response: JSONArray) {
        val wpPosts = mutableListOf<WPPost>()
        //Log.d("jsonResponse", response.toString())

        for(i in 0 until response.length()) {
            try {
                val currentJSONObject = response.getJSONObject(i)
                val id = getIdFromJSON(currentJSONObject)
                val datetime = getZonedDateTimeFromJSON(currentJSONObject)
                val title = getTitleFromJSON(currentJSONObject)
                val content = getContentFromJSON(currentJSONObject)
                val image = getFeaturedImageFromJSON(currentJSONObject)

                val post = WPPost(id, datetime, title, content, image)
                wpPosts.add(post)
                Log.d(
                    "PostDatetime",
                    "${post.datetime?.year}-${post.datetime?.monthValue}-${post.datetime?.dayOfMonth}"
                )
                Log.d("PostTitle", post.title ?: "null")
                Log.d("PostContent", post.content ?: "null")
                Log.d("PostImage", post.image.toString())
            } catch (e: JSONException) {
                Log.w("jsonResponse", "Failed to parse JSON response with wp post\n$e")
            }
            blogPosts.postValue(wpPosts)
        }
    }

    private fun getZonedDateTimeFromJSON(currentJSONObject: JSONObject): ZonedDateTime? {
        try {
            val datetimeWP = currentJSONObject.getString("date_gmt")
            val datetime = ZonedDateTime.ofInstant(Instant.parse(datetimeWP + "Z"), ZoneId.of("GMT"))
            return datetime.withZoneSameInstant(ZoneId.systemDefault())
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse JSON response with wp post date time\n$e")
        } catch (e: DateTimeParseException) {
            Log.w("jsonResponse", "Failed to parse date time from JSON response\n$e")
        }
        return null
    }

    private fun getIdFromJSON(currentJSONObject: JSONObject): Int {
        return try {
            currentJSONObject.getInt("id")
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse id from JSON response\n$e")
            0
        }
    }

    private fun getTitleFromJSON(currentJSONObject: JSONObject): String? {
        return try {
            currentJSONObject.getJSONObject("title").getString("rendered")
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }

    private fun getContentFromJSON(currentJSONObject: JSONObject): String? {
        return try {
            currentJSONObject.getJSONObject("content").getString("rendered")
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }

    private fun getFeaturedImageFromJSON(currentJSONObject: JSONObject): Uri? {
        return try {
            val uriString = currentJSONObject.getJSONObject("_embedded").getJSONArray("wp:featuredmedia").getJSONObject(0).getString("source_url")
            // todo: maybe do not use source url but a resized image instead, see json (media details -> sizes)
            Uri.parse(uriString)
        } catch (e: JSONException) {
            Log.w("jsonResponse", "Failed to parse title from JSON response\n$e")
            null
        }
    }

    fun udpateDangerBanned(babyDanger: BabyDanger, isAdded: Boolean) {
        if(isAdded)
            babyDangersBanned.add(babyDanger.name)
        else
            babyDangersBanned.remove(babyDanger.name)
        prefs.edit().putStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, babyDangersBanned.toSet()).apply()
    }

    fun updateBlogPostRead(postId: Int) {
        blogPostsRead.add(postId.toString())
        prefs.edit().putStringSet(PREFS_MODEL_NEWS_POSTSREAD, blogPostsRead.toSet()).apply()
    }

}