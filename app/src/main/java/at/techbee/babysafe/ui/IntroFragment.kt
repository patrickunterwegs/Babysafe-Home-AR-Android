package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.preference.PreferenceManager
import at.techbee.babysafe.R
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
        binding.introColorfabStandard.setOnClickListener { restartActivityWithTheme(MainActivity.THEME_CONTRAST)    }


        val isDarkMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        if(isDarkMode) {
            binding.introColorfabYellow.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_dark_primaryContainer_yellow)))
            binding.introColorfabBlue.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_dark_primaryContainer_blue)))
            binding.introColorfabGreen.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_dark_primaryContainer_green)))
            binding.introColorfabPink.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_dark_primaryContainer)))
            binding.introColorfabStandard.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_dark_primaryContainer_contrast)))

        }
        else {
            binding.introColorfabYellow.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_light_primaryContainer_yellow)))
            binding.introColorfabBlue.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_light_primaryContainer_blue)))
            binding.introColorfabGreen.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_light_primaryContainer_green)))
            binding.introColorfabPink.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_light_primaryContainer)))
            binding.introColorfabStandard.backgroundTintList = ColorStateList.valueOf((ContextCompat.getColor(requireContext(), R.color.md_theme_light_primaryContainer_contrast)))
        }

        binding.introNameEdittext.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {    }
            override fun onTextChanged(text: CharSequence?, p1: Int, p2: Int, p3: Int) {
                model.babyName = text.toString()
            }
            override fun afterTextChanged(p0: Editable?) {  }
        })
        binding.introNameEdittext.setOnFocusChangeListener { _, hasFocus ->
            if(model.babyName.isBlank()) {
                model.babyName = getString(R.string.intro_default_baby_name)
                binding.introNameEdittext.setText(R.string.intro_default_baby_name)
            }
            if(hasFocus)
                binding.introNameSave.visibility = View.VISIBLE
            else
                binding.introNameSave.visibility = View.GONE
        }
        binding.introNameSave.setOnClickListener {
            binding.introNameEdittext.clearFocus()
            val imm = activity?.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.hideSoftInputFromWindow(requireView().windowToken, 0)
        }

        binding.introNameEdittext.setText(model.babyName)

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

    override fun onPause() {
        super.onPause()
        if(model.babyName.isBlank())
            model.babyName = getString(R.string.intro_default_baby_name)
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