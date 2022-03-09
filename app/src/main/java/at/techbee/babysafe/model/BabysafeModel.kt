package at.techbee.babysafe.model

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.preference.PreferenceManager
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.ui.MainActivity
import at.techbee.babysafe.data.WPPost
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit


class BabysafeModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences(PREFS_MODEL, Context.MODE_PRIVATE)

    var articleList = mutableListOf<WPPost>()
    private val articleCache: String?
    private var articlesUnlocked: Int
    val articleListUnlocked = MutableLiveData<MutableList<WPPost>>(mutableListOf())

    var numDangersNotBanned = MutableLiveData(0)

    var newArticleAvailable = MutableLiveData(prefs.getBoolean(PREFS_MODEL_ARTICLE_NEW_AVAILABLE, false))

    var babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
    var babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())
    val babyDangersCurrentlyDisplayed = MutableLiveData<MutableList<BabyDanger>>(mutableListOf())

    var babyName: String = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_BABY_NAME, null) ?: application.getString(R.string.intro_default_baby_name)
        set(value) {
            PreferenceManager.getDefaultSharedPreferences(getApplication()).edit().putString(MainActivity.SETTING_BABY_NAME, value).apply()
            field = value
        }
    private var shoppingNetworkName = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_NETWORK, null)
    var shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }

    companion object {
        const val PREFS_MODEL = "prefsBabysafeModel"
        const val PREFS_MODEL_CHECKLIST_DANGERS_BANNED = "prefsBabysafeModelChecklistDangersBanned"
        const val PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED = "prefsBabysafeModelChecklistDangersUnlocked"
        const val PREFS_MODEL_ARTICLES_UNLOCKED = "prefsBabysafeModelArticlesUnlocked"
        const val PREFS_MODEL_ARTICLES_CACHE = "prefsBabysafeModelArticleCache"
        const val PREFS_MODEL_ARTICLE_UNLOCK_TIME = "prefsBabysafeModelArticleUnlockTime"
        const val PREFS_MODEL_ARTICLE_NEW_AVAILABLE = "prefsBabysafeModelArticleIsNewAvailable"

        const val MAX_SCORE = 100
    }

    init {
        loadFromPrefs()

        // load Blog posts and status
        articlesUnlocked = prefs.getInt(PREFS_MODEL_ARTICLES_UNLOCKED, 0)
        articleCache = prefs.getString(PREFS_MODEL_ARTICLES_CACHE, null)
        loadBlogPosts()
    }

    fun loadFromPrefs() {
        // load Danger status
        babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
        babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())
        numDangersNotBanned.postValue(getNumDangersNotBanned())
        newArticleAvailable.postValue(prefs.getBoolean(PREFS_MODEL_ARTICLE_NEW_AVAILABLE, false))

        // move banned to the end
        babyDangersUnlocked.removeAll(babyDangersBanned)
        babyDangersUnlocked.addAll(babyDangersBanned)

        // Shopping Network
        shoppingNetworkName = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_NETWORK, null)
        shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }
    }

    /**
     * @return A weighted score based on babyDangersBanned, babyDangersUnlocked and articlesUnlocked
     */
    fun getProgress(): Int {
        val startScore = 0.1F * MAX_SCORE
        val maxScoreBanned = 0.4F * MAX_SCORE
        val maxScoreUnlocked = 0.25F * MAX_SCORE
        val maxScoreArticles = 0.25F * MAX_SCORE

        return (startScore +
                getUnlockedProgress()*maxScoreUnlocked +
                getBannedProgress()*maxScoreBanned +
                getArticlesProgress()*maxScoreArticles
                ).toInt()
    }

    /**
     * This method first checks if blog posts are present. If not, it loads them from the cache.
     * Additionally the blog posts are refreshed from the server and the cache is updated.
     */
    private fun loadBlogPosts() {

        if (articleCache?.isNotEmpty() == true && articleList.isNullOrEmpty()) {
            articleList = WPPost.getFromResponse(JSONArray(articleCache))
            updateUnlockedArticleList()
        }

        val urlWPPost = "https://babysafe.techbee.at/wp-json/wp/v2/posts?_embed&per_page=100&_fields=id,title,content,_links.wp:featuredmedia,_embedded.wp:featuredmedia&order=asc"
        val wpPostRequest: JsonArrayRequest = object : JsonArrayRequest(
            Method.GET, urlWPPost, null,
            { response ->
                articleList = WPPost.getFromResponse(response)
                prefs.edit().putString(PREFS_MODEL_ARTICLES_CACHE, response.toString()).apply()
            },
            { error ->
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
        if (prefs.getLong(PREFS_MODEL_ARTICLE_UNLOCK_TIME, 0L) < System.currentTimeMillis() && articleListUnlocked.value?.size?:0 < articleList.size) {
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
        articleListUnlocked.postValue(articleList.subList(articleList.size - articlesUnlocked, articleList.size).toMutableList())
    }

    fun getNextArticleToUnlock() =
        if(articlesUnlocked < articleList.size)
            articleList[articleList.size - articlesUnlocked - 1]
        else
            null

    fun resetAll() {
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED).apply()
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_BANNED).apply()
        loadFromPrefs()

        prefs.edit().remove(PREFS_MODEL_ARTICLE_UNLOCK_TIME).apply()
        prefs.edit().remove(PREFS_MODEL_ARTICLES_UNLOCKED).apply()
        articlesUnlocked = 0
        articleListUnlocked.postValue(mutableListOf())
        loadBlogPosts()
        unlockArticleIfApplicable()
    }

    fun unlockAllArticles() {
        articlesUnlocked = articleList.size
        prefs.edit().putInt(PREFS_MODEL_ARTICLES_UNLOCKED, articlesUnlocked).apply()
        updateUnlockedArticleList()
    }

    fun updateNewArticleAvailable(isAvailable: Boolean) {
        newArticleAvailable.postValue(isAvailable)
        prefs.edit().putBoolean(PREFS_MODEL_ARTICLE_NEW_AVAILABLE, isAvailable).apply()
    }

    fun getUnlockedProgress() = babyDangersUnlocked.size.toFloat() / BabyDanger.values().size
    fun getBannedProgress() = babyDangersBanned.size.toFloat() / BabyDanger.values().size
    fun getArticlesProgress() = articlesUnlocked.toFloat() / articleList.size

    fun getNumDangersNotBanned() = babyDangersUnlocked.size - babyDangersBanned.size
}
