package at.techbee.babysafe.model

import android.app.Application
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.preference.PreferenceManager
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit


class BabysafeModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = PreferenceManager.getDefaultSharedPreferences(getApplication())

    var babyDangers: MutableLiveData<MutableList<BabyDanger>> = MutableLiveData(BabyDanger.values().toMutableList())
    var safetyTips: MutableLiveData<MutableList<SafetyTip>> = MutableLiveData(SafetyTip.values().toMutableList())

    var unlockedProgress = Transformations.map(babyDangers) { allDangers ->
        allDangers.filter { it.isUnlocked }.size.toFloat() / BabyDanger.values().size.toFloat()
    }
    var bannedProgress = Transformations.map(babyDangers) { allDangers ->
        allDangers.filter { it.isBanned }.size.toFloat() / BabyDanger.values().size.toFloat()
    }
    var safetyTipsProgress = Transformations.map(safetyTips) { allSafetyTips ->
        allSafetyTips.filter { it.isRead }.size.toFloat() / SafetyTip.values().size.toFloat()
    }

    var newDangerDetected = MutableLiveData(false)


    var newSafetyTip = MutableLiveData(prefs.getString(PREFS_SAFETYTIPS_UNLOCKED_NEW, null))

    var babyName = MutableLiveData(prefs.getString(PREFS_MODEL_BABY_NAME, application.getString(R.string.intro_default_baby_name)))

    var shoppingCountry = prefs.getString(PREFS_SHOPPING_COUNTRY, ShoppingNetwork.getDefaultShoppingCountry(application))
    private var shoppingNetworkName = prefs.getString(PREFS_SHOPPING_NETWORK, ShoppingNetwork.getDefaultShoppingNetwork(application).name)
    var shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }

    companion object {
        const val PREFS_MODEL_BABY_NAME = "baby_name"
        const val PREFS_SHOPPING_NETWORK = "shop_network"
        const val PREFS_SHOPPING_COUNTRY = "shop_country"
        const val PREFS_DANGERS_BANNED = "dangers_banned"
        const val PREFS_DANGERS_UNLOCKED = "dangers_unlocked"
        const val PREFS_SAFETYTIP_UNLOCK_TIME = "article_unlock_time"
        const val PREFS_SAFETYTIPS_UNLOCKED = "safetytips_unlocked"
        const val PREFS_SAFETYTIPS_UNLOCKED_NEW = "safetytips_unlocked_new"
        const val PREFS_SAFETYTIPS_READ = "safetytips_read"

        const val UNLOCK_ALL_THRESHOLD = 0.7F

        const val MAX_SCORE = 100
    }

    init {
        loadFromPrefs()
    }

    /**
     * This function reloads the values for the variables from the shared preferences.
     * This is especially important when returning from another activity (ARActivity) as
     * data might have changed!
     */
    fun loadFromPrefs() {
        // load Danger status
        val babyDangersUnlocked = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_DANGERS_UNLOCKED, setOf("POWER"))?.toMutableList())
        val babyDangersBanned = BabyDanger.getDangersFromStringList(prefs.getStringSet(PREFS_DANGERS_BANNED, null)?.toMutableList())

        babyDangers.value?.forEach { danger ->
            if(babyDangersUnlocked.contains(danger))
                danger.isUnlocked = true
            if(babyDangersBanned.contains(danger))
                danger.isBanned = true
        }
        babyDangers.value?.sortBy { it.isBanned }

        val safetyTipsUnlocked = SafetyTip.getBabySafetyTipFromStringList(prefs.getStringSet(PREFS_SAFETYTIPS_UNLOCKED, null)?.toMutableList())
        val safetyTipsRead = SafetyTip.getBabySafetyTipFromStringList(prefs.getStringSet(PREFS_SAFETYTIPS_READ, null)?.toMutableList())

        safetyTips.value?.forEach { tip ->
            if(safetyTipsUnlocked.contains(tip))
                tip.isUnlocked = true
            if(safetyTipsRead.contains(tip))
                tip.isRead = true
        }

        newSafetyTip.postValue(prefs.getString(PREFS_SAFETYTIPS_UNLOCKED_NEW, null))

        // Shopping Network
        shoppingCountry = prefs.getString(PREFS_SHOPPING_COUNTRY, null)
        shoppingNetworkName = prefs.getString(PREFS_SHOPPING_NETWORK, null)
        shoppingNetwork = shoppingNetworkName?.let { ShoppingNetwork.valueOf(it) }

        // notify observers
        safetyTips.postValue(safetyTips.value)
        babyDangers.value?.sortBy { it.isBanned }
        babyDangers.postValue(babyDangers.value)
    }

    fun saveBabyName(name: String) {
        prefs.edit().putString(PREFS_MODEL_BABY_NAME, name).apply()
    }

    fun saveShopSettings(newCountry: String, newShoppingNetwork: ShoppingNetwork) {
        prefs.edit().putString(PREFS_SHOPPING_NETWORK, newShoppingNetwork.name).apply()
        shoppingNetwork = newShoppingNetwork
        prefs.edit().putString(PREFS_SHOPPING_COUNTRY, newCountry).apply()
        shoppingCountry = newCountry
    }


    fun saveBabyDangers() {
        val unlocked = babyDangers.value?.filter { it.isUnlocked }
        val banned = babyDangers.value?.filter { it.isBanned }
        prefs.edit().putStringSet(PREFS_DANGERS_UNLOCKED, BabyDanger.getStringListFromBabyDangers(unlocked)).apply()
        prefs.edit().putStringSet(PREFS_DANGERS_BANNED, BabyDanger.getStringListFromBabyDangers(banned)).apply()
        babyDangers.postValue(babyDangers.value)
    }

    fun saveSafetyTips() {
        val unlocked = safetyTips.value?.filter { it.isUnlocked }
        val read = safetyTips.value?.filter { it.isRead }

        prefs.edit().putStringSet(PREFS_SAFETYTIPS_UNLOCKED, SafetyTip.getStringListFromBabySafetyTip(unlocked)).apply()
        prefs.edit().putStringSet(PREFS_SAFETYTIPS_READ, SafetyTip.getStringListFromBabySafetyTip(read)).apply()

        safetyTips.postValue(safetyTips.value)
    }


    /**
     * Makes a new article visible if the time has come
     * @return true if a new article was unlocked, else false
     */
    fun unlockArticleIfApplicable(): Boolean {
        if (prefs.getLong(PREFS_SAFETYTIP_UNLOCK_TIME, 0L) < System.currentTimeMillis() && safetyTipsProgress.value?:0f < 1.0) {

            val next = getNextSafetyTipToUnlock()
            if(next?.isUnlocked == false) {
                next.isUnlocked = true
                saveSafetyTips()
            }

            val nextUnlockTime = if (BuildConfig.DEBUG)
                System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(1)
            else {
                val now = ZonedDateTime.now()
                val tomorrow = ZonedDateTime.of(now.year, now.monthValue, now.dayOfMonth, 0, 0, 0, 0, ZoneId.systemDefault())
                tomorrow.plusDays(1).toInstant().toEpochMilli()
            }
            prefs.edit().putLong(PREFS_SAFETYTIP_UNLOCK_TIME, nextUnlockTime).apply()
            return true
        }
        return false
    }

    fun getNextSafetyTipToUnlock(): SafetyTip? {
        safetyTips.value?.forEach {
            if(!it.isUnlocked)
                return it
        }
        return null
    }

    fun resetAll() {
        prefs.edit().remove(PREFS_DANGERS_UNLOCKED).apply()
        prefs.edit().remove(PREFS_DANGERS_BANNED).apply()
        prefs.edit().remove(PREFS_SAFETYTIP_UNLOCK_TIME).apply()
        prefs.edit().remove(PREFS_SAFETYTIPS_UNLOCKED).apply()
        prefs.edit().remove(PREFS_SAFETYTIPS_READ).apply()
        loadFromPrefs()
        unlockArticleIfApplicable()
    }

    fun unlockAllSafetyTips() {
        safetyTips.value?.forEach { it.isUnlocked = true }
        saveSafetyTips()
        prefs.edit().remove(PREFS_SAFETYTIPS_UNLOCKED_NEW).apply()
    }

    fun unlockAllBabyDangers() {
        babyDangers.value?.forEach { it.isUnlocked = true }
        saveBabyDangers()
    }

    /**
     *
     * @param [objectId] of the object as detected by the image detector
     */
    fun unlockDangersForObjectId(objectId: Int, ignoreBanned: Boolean) {
        babyDangers.value?.forEach { babyDanger ->
            if (babyDanger.objectIds.contains(objectId)) {

                if(ignoreBanned && babyDanger.isBanned)
                    return@forEach

                if(!babyDanger.isUnlocked) {
                    babyDanger.isUnlocked = true
                    newDangerDetected.postValue(true)
                }
                if(!babyDanger.isNewInSession && !babyDanger.isCurDetected) {
                    babyDanger.isNewInSession = true
                    babyDanger.isCurDetected = true
                    saveBabyDangers()
                }
            }
        }
    }

    fun resetCurDetected() {
        babyDangers.value?.forEach {
            it.isCurDetected = false
        }
    }
}
