package at.techbee.babysafe.ui.composables.about

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.tooling.preview.Preview
import at.techbee.babysafe.R
import com.google.android.material.composethemeadapter3.Mdc3Theme

class AboutActivityCompose : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            Mdc3Theme() {
                Surface(modifier = Modifier.fillMaxSize()) {
                    //Greeting("Android")
                    About()
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String) {
    Column {

    TabRow(selectedTabIndex = 0) {
        Tab(
            selected = true,
            onClick = { /*TODO*/ },
            text = { Text(stringResource(id = R.string.about_tab_app)) },
            icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_information), contentDescription = null) }
        )
        Tab(
            selected = true,
            onClick = { /*TODO*/ },
            text = { Text(stringResource(id = R.string.about_tab_libraries)) },
            icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_code), contentDescription = null) }
        )
        Tab(
            selected = true,
            onClick = { /*TODO*/ },
            text = { Text(stringResource(id = R.string.about_tab_attributions)) },
            icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_handshake), contentDescription = null) }
        )
        Tab(
            selected = true,
            onClick = { /*TODO*/ },
            text = { Text(stringResource(id = R.string.about_tab_thanks)) },
            icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_hand_heart), contentDescription = null) }
        )
    }
    Attributions()

    }

}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    Mdc3Theme() {
        Greeting("Android")
    }
}