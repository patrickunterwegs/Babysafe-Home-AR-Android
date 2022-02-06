package at.techbee.babysafe

import android.net.Uri

enum class BabyDanger(
    val objectIds: List<String>,
    val title: Int?,
    val description: Int?,
    val image: Int?,
    val link: Uri?
) {
    POWERPLUG(
        emptyList(),
        R.string.sample,
        R.string.sample,
        R.drawable.ic_image,
        Uri.parse("https://www.orf.at")
    )
}