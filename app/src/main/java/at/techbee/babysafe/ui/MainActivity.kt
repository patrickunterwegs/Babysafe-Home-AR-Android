package at.techbee.babysafe.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.databinding.ActivityMainBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.play.core.review.ReviewManagerFactory
import java.util.concurrent.TimeUnit


class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var settings: SharedPreferences? = null
    private val model: BabysafeModel by viewModels()

    companion object {
        const val ARTICLES_NOTIFICATION_CHANNEL_ID = "articlesNotificationChannel"

        const val TAB_INDEX_INTRO = 0
        const val TAB_INDEX_CHECKLIST = 1
        const val TAB_INDEX_SCORE = 2
        const val TAB_INDEX_TIPS = 3

        const val SETTING_THEME = "setting_theme"
        private const val THEME_DEFAULT = 0
        const val THEME_YELLOW = 1
        const val THEME_BLUE = 2
        const val THEME_GREEN = 3
        const val THEME_PINK = 4
        const val THEME_CONTRAST = 5

        fun getUserTheme(context: Context) =
            when (PreferenceManager.getDefaultSharedPreferences(context)?.getInt(SETTING_THEME, 0) ?: 0) {
                THEME_DEFAULT -> R.style.Theme_Babysafe_Yellow
                THEME_YELLOW -> R.style.Theme_Babysafe_Yellow
                THEME_PINK -> R.style.Theme_Babysafe
                THEME_BLUE -> R.style.Theme_Babysafe_Blue
                THEME_GREEN -> R.style.Theme_Babysafe_Green
                THEME_CONTRAST -> R.style.Theme_Babysafe_Contrast
                else -> R.style.Theme_Babysafe_Yellow
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        settings = PreferenceManager.getDefaultSharedPreferences(this)
        setTheme(getUserTheme(this))
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        createNotificationChannel()
        loadRatingManager()


        binding.mainPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = if(BuildConfig.DEBUG) 4 else 3

            override fun createFragment(position: Int): Fragment {
                return when(position) {
                    TAB_INDEX_INTRO -> IntroFragment()
                    TAB_INDEX_CHECKLIST -> ChecklistFragment()
                    TAB_INDEX_SCORE -> ScoreFragment()
                    TAB_INDEX_TIPS -> SafetytipFragment()
                    else -> IntroFragment()
                }
            }
        }

        TabLayoutMediator(binding.mainToolbarTabs, binding.mainPager) { tab, position ->
            when(position) {
                TAB_INDEX_INTRO -> {
                    tab.text = getString(R.string.main_tab_intro)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_ar)
                }
                TAB_INDEX_CHECKLIST -> {
                    tab.text = getString(R.string.main_tab_checklist)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_checklist)
                }
                TAB_INDEX_SCORE -> {
                    tab.text = getString(R.string.main_tab_score)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_trophy)
                }
                TAB_INDEX_TIPS -> {
                    tab.text = getString(R.string.main_tab_tips)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_tips)
                }
            }
        }.attach()

        binding.mainFabAr.setOnClickListener {
            startActivity(Intent(this, ARActivity::class.java))
        }

        binding.mainBottomBar.setOnMenuItemClickListener { menuItem ->
            when(menuItem.itemId) {
                R.id.menu_main_bottombar_about -> startActivity(Intent(this, AboutActivity::class.java))
                R.id.menu_main_bottombar_disclaimer -> openDisclaimerDialog()
                R.id.menu_main_bottombar_support -> this.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://babysafe.techbee.at/support")))
                R.id.menu_main_bottombar_recommend -> startRecommendIntent()
                R.id.menu_main_bottombar_wishlist -> startWishlistIntent()
                R.id.menu_main_bottombar_shops -> ShoppingNetwork.openChangeShopDialog(this, model)
            }
            true
        }

        model.babyDangers.observe(this) { babyDangers ->
            val unlockedAndBanned = babyDangers.filter { it.isUnlocked && !it.isBanned }
            if(unlockedAndBanned.isEmpty())
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_CHECKLIST)?.removeBadge()
            else
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_CHECKLIST)?.orCreateBadge?.number = unlockedAndBanned.size
        }

        model.safetyTips.observe(this) { safetyTips ->
            val unlockedAndUnread = safetyTips.filter {  it.isUnlocked && !it.isRead }
            if(unlockedAndUnread.isEmpty())
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_TIPS)?.removeBadge()
            else
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_TIPS)?.orCreateBadge?.number = unlockedAndUnread.size
        }
    }

    override fun onResume() {
        super.onResume()
        handleIntentExtras()

        model.loadFromPrefs()
        model.newSafetyTip.postValue(model.newSafetyTip.value)
    }


    private fun createNotificationChannel() {
        // Create the NotificationChannel, but only on API 26+ because
        // the NotificationChannel class is new and not in the support library
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.articles_notification_channel_name)
            val descriptionText = getString(R.string.articles_notification_channel_description)
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(ARTICLES_NOTIFICATION_CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            // Register the channel with the system
            val notificationManager: NotificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun handleIntentExtras() {
        if(intent.extras?.getBoolean("fromArticleNotification", false) == true) {
            binding.mainPager.currentItem = TAB_INDEX_TIPS
        }
    }

    private fun openDisclaimerDialog() {

        MaterialAlertDialogBuilder(this)
            .setView(R.layout.dialog_disclaimer)
            .setPositiveButton(R.string.close) { _, _ ->
            }
            .show()
    }


    private fun startRecommendIntent() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            val subject = getString(R.string.share_app_subject)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            val shareText = getString(R.string.share_app_text)
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(shareIntent)
    }


    private fun startWishlistIntent() = when(model.shoppingNetwork) {
            ShoppingNetwork.AMAZON_DE -> Uri.parse("https://www.amazon.de/baby-reg?tag=techbee03-21")
            ShoppingNetwork.AMAZON_FR -> Uri.parse("http://www.amazon.fr/baby-reg/homepage?tag=techbee05e-21")
            ShoppingNetwork.AMAZON_IT -> Uri.parse("http://www.amazon.it/baby-reg/homepage?tag=techbee067-21")
            ShoppingNetwork.AMAZON_ES -> Uri.parse("http://www.amazon.es/baby-reg/homepage?tag=techbee093-21")
            ShoppingNetwork.AMAZON_UK -> Uri.parse("http://www.amazon.co.uk/baby-reg?tag=techbee061-21")
            ShoppingNetwork.AMAZON_NL -> Uri.parse("https://www.amazon.nl/hz/wishlist/intro?tag=techbee0f-21") //TODO
            ShoppingNetwork.AMAZON_COM -> Uri.parse("https://www.amazon.com/gp/baby/homepage?ref_=assoc_tag_ph_1402131859555&_encoding=UTF8&camp=1789&creative=9325&linkCode=pf4&tag=techbee07-20&linkId=68c02a0aa83214019a288afb5e7e494e")
            ShoppingNetwork.AMAZON_CA -> Uri.parse("https://www.amazon.ca/baby-reg?ref=ca_br_aac_221&_encoding=UTF8&linkCode=ib1&tag=techbee0c-20&linkId=fecf8e4b27aae77a5aebd6bd9d8c2192&ref_=ihub_curatedcontent_f7b0911c-cc88-4f4d-a812-41f53a0e8253")
            ShoppingNetwork.AMAZON_SE -> Uri.parse("https://www.amazon.se/hz/wishlist/intro?tag=babysafe00-21") //TODO!
            else -> Uri.parse("https://www.amazon.com/gp/baby/homepage?ref_=assoc_tag_ph_1402131859555&_encoding=UTF8&camp=1789&creative=9325&linkCode=pf4&tag=techbee07-20&linkId=68c02a0aa83214019a288afb5e7e494e")
        }.let {
        startActivity(Intent(Intent.ACTION_VIEW, it))
    }


    /**
     * Requests a rating in the google play store
     * If no Google Play Services are installed, an error is thrown in the logs, but the app is not affected
     * The rating dialog is shown the earliest one day after installation
     * This code is loaded regularly, it is in Google's hands to decide when the dialog is shown. After it was opened once, it is blocked for a while.
     */
    private fun loadRatingManager() {
        // show rating info from the second day after install
        if(System.currentTimeMillis() < packageManager.getPackageInfo(this.packageName, 0).firstInstallTime + TimeUnit.DAYS.toMillis(1))
            return

        val reviewManager = ReviewManagerFactory.create(this)
        val request = reviewManager.requestReviewFlow()
        request.addOnCompleteListener { task ->
            if (task.isSuccessful)
                reviewManager.launchReviewFlow(this, task.result)
        }
    }
}