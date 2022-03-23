package at.techbee.babysafe.ui

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.currentCompositionLocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import com.google.android.material.card.MaterialCardView

class AboutComposable {

    @Composable
    fun About() {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Image(ImageVector.vectorResource(id = R.mipmap.ic_launcher), contentDescription = "contentDescription")
            Text(stringResource(id = R.string.app_name))
            Text(stringResource(id = R.string.about_app_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
            Text(stringResource(id = R.string.about_app_codename, BuildConfig.versionCodename))
        }
    }

    @Preview
    @Composable
    fun About_preview() {
        About()
    }

}