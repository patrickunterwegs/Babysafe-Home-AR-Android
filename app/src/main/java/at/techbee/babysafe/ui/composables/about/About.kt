package at.techbee.babysafe.ui.composables.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.R
import com.google.android.material.composethemeadapter3.Mdc3Theme


@Composable
fun About() {

    val context = LocalContext.current
    val defaultPadding = 8.dp
    val widePadding = 16.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            ImageVector.vectorResource(id = R.drawable.ic_babyfootsteps),
            null,
            modifier = Modifier
                .padding(widePadding)
                .size(100.dp, 100.dp)
                .background(Color(0xFFFF0077))
        )
        Text(
            stringResource(id = R.string.app_name),
            fontSize = 24.sp,
            modifier = Modifier.padding(defaultPadding),
        )
        Text(stringResource(id = R.string.about_app_version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
        Text(stringResource(id = R.string.about_app_codename, BuildConfig.versionCodename))

        Spacer(modifier = Modifier.padding(defaultPadding))

        Card(
            modifier = Modifier
                .padding(defaultPadding)
                .fillMaxWidth()
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Text(
                    stringResource(id = R.string.about_app_terms),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(defaultPadding)
                )
                ClickableText(
                    text = AnnotatedString(stringResource(id = R.string.about_app_terms_link), spanStyle = SpanStyle(color = Color(com.airbnb.lottie.R.attr.colorPrimary))),
                    onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.link_congeso)))
                        )
                    }, modifier = Modifier.padding(defaultPadding)
                )
                Text(stringResource(id = R.string.about_app_copyright))
                Text(stringResource(id = R.string.about_app_all_rights_reserved))

                Image(
                    ImageVector.vectorResource(id = R.drawable.logo_techbee),
                    null,
                    modifier = Modifier
                        .padding(defaultPadding)
                        .height(150.dp)
                )

                ClickableText(
                    text = AnnotatedString(stringResource(id = R.string.link_techbee), spanStyle = SpanStyle(color = Color(com.airbnb.lottie.R.attr.colorPrimary))),
                    onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.link_techbee)))
                        )
                    }, modifier = Modifier.padding(defaultPadding)
                )

                Text(
                    stringResource(id = R.string.about_app_in_collab_with),
                    modifier = Modifier.padding(widePadding)
                )

                Image(
                    ImageBitmap.imageResource(id = R.drawable.ic_congeso),
                    null,
                    modifier = Modifier
                        .padding(defaultPadding)
                        .height(150.dp)
                )
                /*Image(ImageVector.vectorResource(id = R.drawable.ic_congeso),
                    null,
                    modifier = Modifier.width(200.dp))

                 */

                ClickableText(
                    text = AnnotatedString(stringResource(id = R.string.link_congeso), spanStyle = SpanStyle(color = Color(com.airbnb.lottie.R.attr.colorPrimary))),
                    onClick = {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.link_congeso)))
                        )
                    }, modifier = Modifier.padding(defaultPadding)
                )
            }
        }

    }
}

@Preview
@Composable
fun About_preview() {
    About()
}


