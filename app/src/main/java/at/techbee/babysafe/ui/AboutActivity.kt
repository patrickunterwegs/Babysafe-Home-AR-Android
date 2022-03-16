package at.techbee.babysafe.ui

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.preference.PreferenceManager
import androidx.viewpager2.adapter.FragmentStateAdapter
import at.techbee.babysafe.R
import at.techbee.babysafe.databinding.ActivityAboutBinding
import com.google.android.material.color.DynamicColors
import com.google.android.material.tabs.TabLayoutMediator
import com.mikepenz.aboutlibraries.LibsBuilder

class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding
    private var settings: SharedPreferences? = null

    companion object {
        const val TAB_INDEX_ABOUT = 0
        const val TAB_INDEX_LICENSES = 1
        const val TAB_INDEX_ATTRIBUTIONS = 2
        const val TAB_INDEX_THANKS = 3
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        settings = PreferenceManager.getDefaultSharedPreferences(this)
        // apply theme
        when (settings?.getInt(MainActivity.SETTING_THEME, 0) ?: 0) {
            MainActivity.THEME_DEFAULT -> DynamicColors.applyToActivitiesIfAvailable(this.application)
            MainActivity.THEME_YELLOW -> setTheme(R.style.Theme_Babysafe_Yellow)
            MainActivity.THEME_PINK -> setTheme(R.style.Theme_Babysafe)
            MainActivity.THEME_BLUE -> setTheme(R.style.Theme_Babysafe_Blue)
            MainActivity.THEME_GREEN -> setTheme(R.style.Theme_Babysafe_Green)
            MainActivity.THEME_CONTRAST -> setTheme(R.style.Theme_Babysafe_Contrast)
        }
        super.onCreate(savedInstanceState)

        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // START Set up ViewPager
        binding.aboutPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = 4

            override fun createFragment(position: Int): Fragment {
                return when(position) {
                    TAB_INDEX_ABOUT -> AboutFragment()
                    TAB_INDEX_LICENSES -> LibsBuilder()
                        .withLicenseShown(true)
                        .withVersionShown(true)
                        .supportFragment()
                    TAB_INDEX_ATTRIBUTIONS -> Fragment(R.layout.fragment_attributions)
                    TAB_INDEX_THANKS -> Fragment(R.layout.fragment_thanks)
                    else -> AboutFragment()
                }
            }
        }

        TabLayoutMediator(binding.aboutToolbarTabs, binding.aboutPager) { tab, position ->
            when(position) {
                TAB_INDEX_ABOUT -> {
                    tab.text = getString(R.string.about_tab_app)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_information)
                }
                TAB_INDEX_LICENSES -> {
                    tab.text = getString(R.string.about_tab_libraries)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_code)
                }
                TAB_INDEX_ATTRIBUTIONS -> {
                    tab.text = getString(R.string.about_tab_attributions)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_handshake)
                }
                TAB_INDEX_THANKS -> {
                    tab.text = getString(R.string.about_tab_thanks)
                    tab.icon = ContextCompat.getDrawable(this, R.drawable.ic_hand_heart)
                }
            }
        }.attach()
        // END Set up ViewPager


        binding.aboutBottomBar.setOnMenuItemClickListener { menuItem ->
            when(menuItem.itemId) {
                R.id.menu_about_bottombar_back -> startActivity(Intent(this, MainActivity::class.java))
            }
            true
        }
    }
}