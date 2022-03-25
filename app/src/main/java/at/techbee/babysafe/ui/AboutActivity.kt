package at.techbee.babysafe.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import at.techbee.babysafe.R
import at.techbee.babysafe.ui.composables.about.About
import at.techbee.babysafe.ui.composables.about.Attributions
import at.techbee.babysafe.ui.composables.about.Thanks
import com.google.android.material.composethemeadapter3.Mdc3Theme


class AboutActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(MainActivity.getUserTheme(this))
        super.onCreate(savedInstanceState)

        setContent {
            // Use MdcTheme instead of MaterialTheme
            // Colors, typography, and shape have been read from the
            // View-based theme used in this Activity

            Mdc3Theme {

                val navController = rememberNavController()
                Scaffold(
                    topBar = { TabNavigationBar(navController = navController) },
                ) {
                    Navigation(navController = navController)
                }

                About()
            }
        }
    }
}


@Composable
fun Navigation(navController: NavHostController) {

    NavHost(navController = navController, startDestination = "about_app") {

        composable(route = "about_app") {
            About()
        }
        composable(route = "about_attributions") {
            Attributions()
        }
        composable(route = "about_thanks") {
            Thanks()
        }
        composable(route = "about_libraries") {
            About()
        }
    }
}

@Composable
fun TabNavigationBar(
    navController: NavController
) {

    val backStackEntry = navController.currentBackStackEntryAsState()

    TopAppBar() {

        TabRow(selectedTabIndex = 0) {
            Tab(
                selected = backStackEntry.value?.destination?.route == "about_app",
                onClick = { /*TODO*/ },
                text = { Text(stringResource(id = R.string.about_tab_app)) },
                icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_information), contentDescription = null) }
            )
            Tab(
                selected = backStackEntry.value?.destination?.route == "about_libraries",
                onClick = { /*TODO*/ },
                text = { Text(stringResource(id = R.string.about_tab_libraries)) },
                icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_code), contentDescription = null) }
            )
            Tab(
                selected = backStackEntry.value?.destination?.route == "about_attributions",
                onClick = { /*TODO*/ },
                text = { Text(stringResource(id = R.string.about_tab_attributions)) },
                icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_handshake), contentDescription = null) }
            )
            Tab(
                selected = backStackEntry.value?.destination?.route == "about_thanks",
                onClick = { /*TODO*/ },
                text = { Text(stringResource(id = R.string.about_tab_thanks)) },
                icon = { Icon(imageVector = ImageVector.vectorResource(id = R.drawable.ic_hand_heart), contentDescription = null) }
            )
        }

    }

}