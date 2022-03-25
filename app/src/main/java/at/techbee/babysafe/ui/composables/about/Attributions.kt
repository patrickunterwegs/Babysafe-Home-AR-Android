package at.techbee.babysafe.ui.composables.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import at.techbee.babysafe.R


    private val defaultPadding = 8.dp
    private val widePadding = 16.dp

    @Composable
    fun Attributions() {

        val context = LocalContext.current

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                ImageVector.vectorResource(id = R.drawable.ic_astronaut_banner),
                null,
                modifier = Modifier
                    .padding(widePadding)
                    .size(300.dp, 300.dp)
            )
            Text(
                stringResource(id = R.string.attributions_header),
                fontSize = 24.sp,
                modifier = Modifier.padding(defaultPadding)
            )
            Text(
                stringResource(id = R.string.attributions_text),
                modifier = Modifier.padding(defaultPadding),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.padding(defaultPadding))

            LottieAttributionsCard()
            GraphicsAttributionsCard()
        }
    }

    @Composable
    private fun LottieAttributionsCard() {
        Card(
            modifier = Modifier
                .padding(defaultPadding)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(8.dp),
            ) {
                Text(stringResource(id = R.string.attributions_lottie_animations),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
                Text(stringResource(id = R.string.attributions_lottie_animations_text),
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())

                Text(stringResource(id = R.string.attributions_lottie_animations_confetti),
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
                Text(stringResource(id = R.string.attributions_lottie_animations_rainbow),
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
                Text(stringResource(id = R.string.attributions_lottie_animations_startblast),
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
            }
        }
    }

    @Composable
    private fun GraphicsAttributionsCard() {
        Card(
            modifier = Modifier
                .padding(defaultPadding)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(8.dp),
            ) {
                Text(stringResource(id = R.string.attributions_graphics),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
                Text(stringResource(id = R.string.attributions_graphics_text),
                    modifier = Modifier
                        .padding(defaultPadding)
                        .fillMaxWidth())
            }
        }
    }

    @Preview
    @Composable
    fun Attributions_preview() {
        Attributions()
    }
