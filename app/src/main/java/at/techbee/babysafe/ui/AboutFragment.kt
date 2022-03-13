package at.techbee.babysafe.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import at.techbee.babysafe.databinding.FragmentAboutBinding

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    //private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val composeView = ComposeView(requireContext()).apply {
            setContent {
                AboutScreen()
            }
        }

        /*
        _binding = FragmentAboutBinding.inflate(inflater, container, false)

        binding.aboutAppTechbeeLogo.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link_techbee))))
        }
        binding.aboutAppCongesoLogo.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.link_congeso))))
        }
        binding.aboutAppVersion.text = getString(R.string.about_app_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE)
        binding.aboutAppCodename.text = getString(R.string.about_app_codename, BuildConfig.versionCodename)


         */
        //return binding.root
        return composeView
    }

    override fun onDestroyView() {
        super.onDestroyView()
        //_binding = null
    }


    @Composable
    private fun AboutScreen() {

        Card(modifier = Modifier.padding(8.dp)) {
            Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                //Image(painterResource(id = R.mipmap.ic_launcher), "")
                Image(painterResource(id = R.drawable.ic_launcher_foreground), "")
                Text(stringResource(id = R.string.app_name))
                Text(stringResource(id = R.string.about_app_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
                Text(stringResource(id = R.string.about_app_codename, BuildConfig.versionCodename))
                Text(stringResource(id = R.string.about_app_terms))
                Text(stringResource(id = R.string.about_app_terms_link))
                Text(stringResource(id = R.string.about_app_copyright))
                Text(stringResource(id = R.string.about_app_all_rights_reserved))
            }
        }
    }

    @Preview
    @Composable
    fun AboutScreenPreview() {
        AboutScreen()
    }
}