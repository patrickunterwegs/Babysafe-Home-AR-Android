package at.techbee.babysafe.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.preference.PreferenceManager
import at.techbee.babysafe.databinding.FragmentIntroBinding
import at.techbee.babysafe.model.BabysafeModel

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class IntroFragment : Fragment() {

    private var _binding: FragmentIntroBinding? = null
    private val model: BabysafeModel by activityViewModels()


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentIntroBinding.inflate(inflater, container, false)

        binding.introColorfabYellow.setOnClickListener { restartActivityWithTheme(MainActivity.THEME_YELLOW)     }
        binding.introColorfabPink.setOnClickListener { restartActivityWithTheme(MainActivity.THEME_PINK)   }
        binding.introColorfabGreen.setOnClickListener { restartActivityWithTheme(MainActivity.THEME_GREEN)    }
        binding.introColorfabBlue.setOnClickListener { restartActivityWithTheme(MainActivity.THEME_BLUE)    }

        binding.introNameEdittext.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {    }
            override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                PreferenceManager.getDefaultSharedPreferences(requireContext()).edit().putString(MainActivity.SETTING_BABY_NAME, text.toString()).apply()
            }
            override fun afterTextChanged(p0: Editable?) {  }
        })

        binding.introNameEdittext.setText(PreferenceManager.getDefaultSharedPreferences(requireContext()).getString(MainActivity.SETTING_BABY_NAME, "Little Sunshine"))

        /*
        binding.firstBabyAnmiation.addValueCallback(
            KeyPath("cloud outline Outlines", "**"),
            LottieProperty.COLOR_FILTER
        ) {
            PorterDuffColorFilter(
                Color.CYAN,
                PorterDuff.Mode.SRC_ATOP
            )
        }

         */

        return binding.root

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun restartActivityWithTheme(themeId: Int) {
        PreferenceManager.getDefaultSharedPreferences(requireContext()).edit().putInt(MainActivity.SETTING_THEME, themeId).apply()
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
    }
}