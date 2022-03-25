package at.techbee.babysafe.ui.composables.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import at.techbee.babysafe.R


@Composable
fun Thanks() {

    val defaultPadding = 8.dp
    val widePadding = 16.dp

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            ImageVector.vectorResource(id = R.drawable.ic_penguin_sleeping),
            null,
            modifier = Modifier
                .padding(widePadding)
                .size(300.dp, 300.dp)
        )
        Text(
            stringResource(id = R.string.thanks_header),
            fontSize = 24.sp,
            modifier = Modifier.padding(defaultPadding)
        )

        Spacer(modifier = Modifier.padding(defaultPadding))

        Card(
            modifier = Modifier
                .padding(defaultPadding)
                .fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
            ) {
                Text(
                    stringResource(id = R.string.thanks_text),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview
@Composable
fun Thanks_preview() {
    Thanks()
}

