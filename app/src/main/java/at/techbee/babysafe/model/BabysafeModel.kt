package at.techbee.babysafe.model

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.preference.PreferenceManager
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.ui.MainActivity
import at.techbee.babysafe.wordpress.WPPost
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit


class BabysafeModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences(PREFS_MODEL, Context.MODE_PRIVATE)

    val isRefreshingArticles = MutableLiveData(false)
    val isArticleListRefreshed = MutableLiveData(false)
    var articleList = mutableListOf<WPPost>()
    private val articleCache: String?
    private var articlesUnlocked: Int
    var articleListUnlocked = mutableListOf<WPPost>()

    var babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
    var babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())
    val babyDangersCurrentlyDisplayed = MutableLiveData<MutableList<BabyDanger>>(mutableListOf())

    var babyName: String = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_BABY_NAME, null) ?: application.getString(R.string.intro_default_baby_name)
        set(value) {
            PreferenceManager.getDefaultSharedPreferences(getApplication()).edit().putString(MainActivity.SETTING_BABY_NAME, value).apply()
            field = value
        }

    companion object {
        const val PREFS_MODEL = "prefsBabysafeModel"
        const val PREFS_MODEL_CHECKLIST_DANGERS_BANNED = "prefsBabysafeModelChecklistDangersBanned"
        const val PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED = "prefsBabysafeModelChecklistDangersUnlocked"
        const val PREFS_MODEL_ARTICLES_UNLOCKED = "prefsBabysafeModelArticlesUnlocked"
        const val PREFS_MODEL_ARTICLES_CACHE = "prefsBabysafeModelArticleCache"
        const val PREFS_MODEL_ARTICLE_UNLOCK_TIME = "prefsBabysafeModelArticleUnlockTime"
    }

    init {
        loadDangersFromPrefs()

        // load Blog posts and status
        articlesUnlocked = prefs.getInt(PREFS_MODEL_ARTICLES_UNLOCKED, 0)
        articleCache = prefs.getString(PREFS_MODEL_ARTICLES_CACHE, null)
        loadBlogPosts()
    }

    fun loadDangersFromPrefs() {
        // load Danger status
        babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
        babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())

        // move banned to the end
        babyDangersUnlocked.removeAll(babyDangersBanned)
        babyDangersUnlocked.addAll(babyDangersBanned)
    }

    /**
     * @return A weighted score based on babyDangersBanned, babyDangersUnlocked and articlesUnlocked
     */
    fun getProgress(): Int {
        val scoreBannedWeight = 0.4F
        val scoreUnlockedWeight = 0.3F
        val scoreArticlesWeight = 0.2F
        // 10 % open, only 90 % can be reached

        val scoreBanned = (babyDangersBanned.size.toFloat() / BabyDanger.values().size.toFloat() * 100)
        val scoreUnlocked = (babyDangersUnlocked.size.toFloat() / BabyDanger.values().size.toFloat() * 100)
        val scoreArticles = (articlesUnlocked.toFloat() / articleList.size.toFloat() * 100)

        return (scoreBanned * scoreBannedWeight + scoreUnlocked * scoreUnlockedWeight + scoreArticles * scoreArticlesWeight).toInt()
    }

    /**
     * This method first checks if blog posts are present. If not, it loads them from the cache.
     * Additionally the blog posts are refreshed from the server and the cache is updated.
     */
    private fun loadBlogPosts() {
        isRefreshingArticles.postValue(true)

        if (articleCache?.isNotEmpty() == true && articleList.isNullOrEmpty()) {
            articleList = WPPost.getFromResponse(JSONArray(articleCache))
            updateUnlockedArticleList()
        }

        val urlWPPost = "https://babysafe.techbee.at/wp-json/wp/v2/posts?_embed&per_page=100&_fields=id,title,content,_links.wp:featuredmedia,_embedded.wp:featuredmedia&order=asc"
        val wpPostRequest: JsonArrayRequest = object : JsonArrayRequest(
            Method.GET, urlWPPost, null,
            { response ->
                articleList = WPPost.getFromResponse(response)
                isRefreshingArticles.postValue(false)
                prefs.edit().putString(PREFS_MODEL_ARTICLES_CACHE, response.toString()).apply()
            },
            { error ->
                isRefreshingArticles.postValue(false)
                Log.d("jsonResponse", error.toString())
            }) {
        }
        Volley.newRequestQueue(getApplication()).add(wpPostRequest)
    }


    fun udpateDangerBanned(babyDanger: BabyDanger, isAdded: Boolean) {
        if (isAdded && !babyDangersBanned.contains(babyDanger))
            babyDangersBanned.add(babyDanger)
        else
            babyDangersBanned.remove(babyDanger)
        prefs.edit().putStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, BabyDanger.getStringListFromBabyDangers(babyDangersBanned)).apply()
    }

    fun udpateDangerUnlocked(babyDanger: BabyDanger) {
        if (!babyDangersUnlocked.contains(babyDanger)) {
            babyDangersUnlocked.add(babyDanger)
            prefs.edit().putStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, BabyDanger.getStringListFromBabyDangers(babyDangersUnlocked)).apply()
        }
    }

    /**
     * Makes a new article visible if the time has come
     * @return true if a new article was unlocked, else false
     */
    fun unlockArticleIfApplicable(): Boolean {
        if (prefs.getLong(PREFS_MODEL_ARTICLE_UNLOCK_TIME, 0L) < System.currentTimeMillis() && articleListUnlocked.size < articleList.size) {
            articlesUnlocked++
            prefs.edit().putInt(PREFS_MODEL_ARTICLES_UNLOCKED, articlesUnlocked).apply()

            val nextUnlockTime = if (BuildConfig.DEBUG)
                System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(1)
            else {
                val now = ZonedDateTime.now()
                val tomorrow = ZonedDateTime.of(now.year, now.monthValue, now.dayOfMonth, 0, 0, 0, 0, ZoneId.systemDefault())
                tomorrow.plusDays(1).toInstant().toEpochMilli()
            }
            prefs.edit().putLong(PREFS_MODEL_ARTICLE_UNLOCK_TIME, nextUnlockTime).apply()
            updateUnlockedArticleList()
            return true
        }
        return false
    }

    private fun updateUnlockedArticleList() {
        articleListUnlocked = articleList.subList(articleList.size - articlesUnlocked, articleList.size).toMutableList()
        isArticleListRefreshed.postValue(true)
    }

    fun getNextArticleToUnlock(): WPPost? {
        val remainingArticles = articleList.minus(articleListUnlocked)
        return remainingArticles.lastOrNull()
    }

    fun resetAll() {
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED).apply()
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_BANNED).apply()
        loadDangersFromPrefs()

        prefs.edit().remove(PREFS_MODEL_ARTICLE_UNLOCK_TIME).apply()
        prefs.edit().remove(PREFS_MODEL_ARTICLES_UNLOCKED).apply()
        articlesUnlocked = 0
        articleListUnlocked.clear()
        loadBlogPosts()
        unlockArticleIfApplicable()
    }

    fun unlockAllArticles() {
        articlesUnlocked = articleList.size
        prefs.edit().putInt(PREFS_MODEL_ARTICLES_UNLOCKED, articlesUnlocked).apply()
        updateUnlockedArticleList()
    }
}
