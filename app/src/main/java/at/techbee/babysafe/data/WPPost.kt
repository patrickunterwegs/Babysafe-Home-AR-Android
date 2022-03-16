package at.techbee.babysafe.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import at.techbee.babysafe.R
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * This data class defines the structure of a wordpress post and provides
 * methods to load instances from a JSONResponse
 */
data class WPPost(
    val id: Int,
    val title: String?,
    val content: String?,
    val image: Uri?
) {

    companion object {

        fun getFromResponse(response: JSONArray): MutableList<WPPost> {
            val wpPosts = mutableListOf<WPPost>()

            for (i in 0 until response.length()) {
                try {
                    val currentJSONObject = response.getJSONObject(i)
                    val id = getIdFromJSON(currentJSONObject)
                    val title = getTitleFromJSON(currentJSONObject)
                    val content = getContentFromJSON(currentJSONObject)
                    val image = getFeaturedImageFromJSON(currentJSONObject)

                    val post = WPPost(id, title, content, image)
                    wpPosts.add(post)
                    Log.d("PostTitle", post.title ?: "null")
                    Log.d("PostContent", post.content ?: "null")
                    Log.d("PostImage", post.image.toString())
                } catch (e: JSONException) {
                    Log.w("jsonResponse", "Failed to parse JSON response with wp post\n$e")
                }
            }
            return wpPosts.asReversed()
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
    }

    fun getShareIntent(context: Context): Intent {

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            val subject = context.getString(R.string.share_subject, title)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            var shareText = title + System.lineSeparator()
            shareText+= if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N)
                android.text.Html.fromHtml(content, android.text.Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH or android.text.Html.FROM_HTML_MODE_COMPACT)
            else
                android.text.Html.fromHtml(content)
            shareText += System.lineSeparator() + System.lineSeparator()
            shareText += context.getString(R.string.share_brought_to_you_by)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        return shareIntent
    }
}