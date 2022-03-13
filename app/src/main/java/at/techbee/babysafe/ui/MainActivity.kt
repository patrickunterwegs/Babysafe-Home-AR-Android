package at.techbee.babysafe.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.preference.PreferenceManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.databinding.ActivityMainBinding
import at.techbee.babysafe.databinding.DialogShopSelectBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.color.DynamicColors
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayoutMediator
import com.google.android.play.core.review.ReviewManagerFactory
import java.util.concurrent.TimeUnit


class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding

    private var settings: SharedPreferences? = null
    private val model: BabysafeModel by viewModels()

    companion object {
        const val ARTICLES_NOTIFICATION_CHANNEL_ID = "articlesNotificationChannel"

        const val TAB_INDEX_INTRO = 0
        const val TAB_INDEX_CHECKLIST = 1
        const val TAB_INDEX_SCORE = 2
        const val TAB_INDEX_TIPS = 3
        const val TAB_INDEX_NEWS = 4

        const val SETTING_SHOPPING_NETWORK = "setting_shop_network"
        const val SETTING_BABY_NAME = "setting_baby_name"
        const val SETTING_THEME = "setting_theme"
        const val THEME_DEFAULT = 0
        const val THEME_YELLOW = 1
        const val THEME_BLUE = 2
        const val THEME_GREEN = 3
        const val THEME_PINK = 4
        const val THEME_CONTRAST = 5
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        settings = PreferenceManager.getDefaultSharedPreferences(this)
        when (settings?.getInt(SETTING_THEME, 0) ?: 0) {
            THEME_DEFAULT -> DynamicColors.applyToActivitiesIfAvailable(this.application)
            THEME_YELLOW -> setTheme(R.style.Theme_Babysafe_Yellow)
            THEME_PINK -> setTheme(R.style.Theme_Babysafe)
            THEME_BLUE -> setTheme(R.style.Theme_Babysafe_Blue)
            THEME_GREEN -> setTheme(R.style.Theme_Babysafe_Green)
            THEME_CONTRAST -> setTheme(R.style.Theme_Babysafe_Contrast)
        }
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        createNotificationChannel()
        loadRatingManager()

        //setSupportActionBar(binding.mainToolbar)

        //val navController = findNavController(R.id.nav_host_fragment_content_main)
        //appBarConfiguration = AppBarConfiguration(navController.graph)
        //setupActionBarWithNavController(navController, appBarConfiguration)
        
        binding.mainPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = if(BuildConfig.DEBUG) 5 else 4                   // ATTENTION: NewsFragment is only shown in DEBUG Build!

            override fun createFragment(position: Int): Fragment {
                return when(position) {
                    TAB_INDEX_INTRO -> IntroFragment()
                    TAB_INDEX_CHECKLIST -> ChecklistFragment()
                    TAB_INDEX_SCORE -> ScoreFragment()
                    TAB_INDEX_TIPS -> SafetytipFragment()
                    TAB_INDEX_NEWS -> NewsFragment()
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
                TAB_INDEX_NEWS -> {
                    tab.text = getString(R.string.main_tab_news)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_newspaper)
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
                R.id.menu_main_bottombar_shops -> openChangeShopDialog()
            }
            true
        }

        model.numDangersNotBanned.observe(this) {
            if(it == 0)
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_CHECKLIST)?.removeBadge()
            else
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_CHECKLIST)?.orCreateBadge?.number = it
        }

        model.newSafetyTip.observe(this) {
            if(it.isNullOrEmpty())
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_TIPS)?.removeBadge()
            else
                binding.mainToolbarTabs.getTabAt(TAB_INDEX_TIPS)?.orCreateBadge
        }
    }

    override fun onResume() {
        super.onResume()
        handleIntentExtras()

        model.loadFromPrefs()
        model.numDangersNotBanned.postValue(model.getNumDangersNotBanned())
        model.newSafetyTip.postValue(model.newSafetyTip.value)
    }

    /*
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            R.id.action_about -> openAboutDialog()
            else -> super.onOptionsItemSelected(item)
        }
    }
     */

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration)
                || super.onSupportNavigateUp()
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

    private fun openChangeShopDialog() {

        val dialogShopSelectBinding = DialogShopSelectBinding.inflate(layoutInflater, null, false)
        val arrayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, ShoppingNetwork.getAllDisplayNames())
        dialogShopSelectBinding.dialogShopSelectSpinner.adapter = arrayAdapter
        dialogShopSelectBinding.dialogShopSelectSpinner.setSelection(ShoppingNetwork.values().indexOf(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(this)))

        MaterialAlertDialogBuilder(this)
            .setView(dialogShopSelectBinding.root)
            .setPositiveButton(R.string.save) { _, _, ->
                val newIndex = dialogShopSelectBinding.dialogShopSelectSpinner.selectedItemPosition
                val newShoppingNetwork = ShoppingNetwork.values()[newIndex]
                PreferenceManager.getDefaultSharedPreferences(this).edit().putString(SETTING_SHOPPING_NETWORK, newShoppingNetwork.name).apply()
                model.shoppingNetwork = newShoppingNetwork
            }
            .setNegativeButton(R.string.cancel, null)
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