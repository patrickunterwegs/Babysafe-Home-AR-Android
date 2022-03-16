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
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.data.WPPost
import at.techbee.babysafe.ui.MainActivity
import com.android.volley.toolbox.JsonArrayRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit


class BabysafeModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences(PREFS_MODEL, Context.MODE_PRIVATE)

    var numDangersNotBanned = MutableLiveData(0)

    var babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
    var babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())
    val babyDangersCurrentlyDisplayed = MutableLiveData<MutableList<BabyDanger>>(mutableListOf())

    var safetyTipsUnlocked = SafetyTip.getBabySafetyTipFromStringList(prefs.getStringSet(PREFS_MODEL_SAFETYTIPS_UNLOCKED, null)?.toMutableList())
    var newSafetyTip = MutableLiveData(prefs.getString(PREFS_MODEL_SAFETYTIPS_UNLOCKED_NEW, null))

    var articleList = MutableLiveData(mutableListOf<WPPost>())
    private val articleCache: String? = prefs.getString(PREFS_MODEL_ARTICLES_CACHE, null)

    var babyName: String = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_BABY_NAME, null) ?: application.getString(R.string.intro_default_baby_name)
        set(value) {
            PreferenceManager.getDefaultSharedPreferences(getApplication()).edit().putString(MainActivity.SETTING_BABY_NAME, value).apply()
            field = value
        }
    var shoppingCountry = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_COUNTRY, null)
    private var shoppingNetworkName = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_NETWORK, null)
    var shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }

    companion object {
        const val PREFS_MODEL = "prefsBabysafeModel"
        const val PREFS_MODEL_CHECKLIST_DANGERS_BANNED = "prefsBabysafeModelChecklistDangersBanned"
        const val PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED = "prefsBabysafeModelChecklistDangersUnlocked"
        const val PREFS_MODEL_SAFETYTIP_UNLOCK_TIME = "prefsBabysafeModelArticleUnlockTime"
        const val PREFS_MODEL_SAFETYTIPS_UNLOCKED = "prefsBabysafeModelSafetyTipsUnlocked"
        const val PREFS_MODEL_SAFETYTIPS_UNLOCKED_NEW = "prefsBabysafeModelSafetyTipsUnlockedNew"
        const val PREFS_MODEL_ARTICLES_CACHE = "prefsBabysafeModelArticleCache"

        const val MAX_SCORE = 100
    }

    init {
        loadFromPrefs()
        loadWPPosts()
    }

    /**
     * This function reloads the values for the variables from the shared preferences.
     * This is especially important when returning from another activity (ARActivity) as
     * data might have changed!
     */
    fun loadFromPrefs() {
        // load Danger status
        babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED, null)?.toMutableList())
        babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, null)?.toMutableList())
        numDangersNotBanned.postValue(getNumDangersNotBanned())

        safetyTipsUnlocked = SafetyTip.getBabySafetyTipFromStringList(prefs.getStringSet(PREFS_MODEL_SAFETYTIPS_UNLOCKED, null)?.toMutableList())
        newSafetyTip.postValue(prefs.getString(PREFS_MODEL_SAFETYTIPS_UNLOCKED_NEW, null))

        // move banned to the end
        babyDangersUnlocked.removeAll(babyDangersBanned)
        babyDangersUnlocked.addAll(babyDangersBanned)

        // Shopping Network
        shoppingCountry = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_COUNTRY, null)
        shoppingNetworkName = PreferenceManager.getDefaultSharedPreferences(getApplication()).getString(MainActivity.SETTING_SHOPPING_NETWORK, null)
        shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }
    }


    /**
     * This method first checks if blog posts are present. If not, it loads them from the cache.
     * Additionally the blog posts are refreshed from the server and the cache is updated.
     */
    private fun loadWPPosts() {

        if (articleCache?.isNotEmpty() == true && articleList.value?.isNullOrEmpty() == true)
            articleList.postValue(WPPost.getFromResponse(JSONArray(articleCache)))

        val urlWPPost = "https://babysafe.techbee.at/wp-json/wp/v2/posts?_embed&per_page=100&_fields=id,title,content,_links.wp:featuredmedia,_embedded.wp:featuredmedia&order=asc"
        val wpPostRequest: JsonArrayRequest = object : JsonArrayRequest(
            Method.GET, urlWPPost, null,
            { response ->
                articleList.postValue(WPPost.getFromResponse(response))
                prefs.edit().putString(PREFS_MODEL_ARTICLES_CACHE, response.toString()).apply()
            },
            { error ->
                Log.d("jsonResponse", error.toString())
            }) {
        }
        Volley.newRequestQueue(getApplication()).add(wpPostRequest)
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
                getSafetyTipsProgress()*maxScoreArticles
                ).toInt()
    }

    /**
     * Adds or removes a babyDanger from the list and updates the StringSet in the Shared Preferences
     * @param [babyDanger] that should be added or removed from the list of banned babyDangers
     * @param [isAdded] if true, the item is added to the list, otherwise removed
     */
    fun udpateDangerBanned(babyDanger: BabyDanger, isAdded: Boolean) {
        if (isAdded && !babyDangersBanned.contains(babyDanger))
            babyDangersBanned.add(babyDanger)
        else
            babyDangersBanned.remove(babyDanger)
        prefs.edit().putStringSet(PREFS_MODEL_CHECKLIST_DANGERS_BANNED, BabyDanger.getStringListFromBabyDangers(babyDangersBanned)).apply()
    }

    /**
     * Adds a babyDanger to the list of unlocked BabyDangers and updates the StringSet in the Shared Preferences.
     * Once unlocked, babyDangers are not removed from this list (except on reset)
     * @param [babyDanger] that should be added ot the list of unlocked BabyDangers
     */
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
        if (prefs.getLong(PREFS_MODEL_SAFETYTIP_UNLOCK_TIME, 0L) < System.currentTimeMillis() && safetyTipsUnlocked.size < SafetyTip.values().size) {

            val next = getNextSafetyTipToUnlock()
            if(next != null && !safetyTipsUnlocked.contains(next)) {
                safetyTipsUnlocked.add(next)
                prefs.edit().putStringSet(PREFS_MODEL_SAFETYTIPS_UNLOCKED, SafetyTip.getStringListFromBabySafetyTip(safetyTipsUnlocked)).apply()
            }

            val nextUnlockTime = if (BuildConfig.DEBUG)
                System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(1)
            else {
                val now = ZonedDateTime.now()
                val tomorrow = ZonedDateTime.of(now.year, now.monthValue, now.dayOfMonth, 0, 0, 0, 0, ZoneId.systemDefault())
                tomorrow.plusDays(1).toInstant().toEpochMilli()
            }
            prefs.edit().putLong(PREFS_MODEL_SAFETYTIP_UNLOCK_TIME, nextUnlockTime).apply()
            return true
        }
        return false
    }

    fun getNextSafetyTipToUnlock(): SafetyTip? {
        val remaining = SafetyTip.values().toMutableList()
        remaining.removeAll(safetyTipsUnlocked)
        return remaining.firstOrNull()
    }

    fun resetAll() {
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_UNLOCKED).apply()
        prefs.edit().remove(PREFS_MODEL_CHECKLIST_DANGERS_BANNED).apply()
        prefs.edit().remove(PREFS_MODEL_SAFETYTIP_UNLOCK_TIME).apply()
        prefs.edit().remove(PREFS_MODEL_SAFETYTIPS_UNLOCKED).apply()
        loadFromPrefs()
        unlockArticleIfApplicable()
    }

    fun unlockAllSafetyTips() {
        safetyTipsUnlocked = SafetyTip.values().toMutableList()
        prefs.edit().putStringSet(PREFS_MODEL_SAFETYTIPS_UNLOCKED, SafetyTip.getStringListFromBabySafetyTip(safetyTipsUnlocked)).apply()
        prefs.edit().remove(PREFS_MODEL_SAFETYTIPS_UNLOCKED_NEW).apply()
    }

    fun updateNewSafetyTipRead() {
        newSafetyTip.postValue(null)
        prefs.edit().remove(PREFS_MODEL_SAFETYTIPS_UNLOCKED_NEW).apply()
    }

    fun getUnlockedProgress() = babyDangersUnlocked.size.toFloat() / BabyDanger.values().size
    fun getBannedProgress() = babyDangersBanned.size.toFloat() / BabyDanger.values().size
    fun getSafetyTipsProgress() = safetyTipsUnlocked.size.toFloat() / SafetyTip.values().size

    fun getNumDangersNotBanned() = babyDangersUnlocked.size - babyDangersBanned.size
}
