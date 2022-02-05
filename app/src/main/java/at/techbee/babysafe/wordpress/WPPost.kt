package at.techbee.babysafe.wordpress

import android.net.Uri
import java.time.ZonedDateTime

data class WPPost(
    val datetime: ZonedDateTime?,
    val title: String?,
    val content: String?,
    val image: Uri?
)