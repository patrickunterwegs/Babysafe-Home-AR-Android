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
        R.drawable.ic_undraw_broken,
        Uri.parse("https://www.orf.at")
    ),
    POWERPLUG2(
        emptyList(),
        R.string.sample2,
        R.string.sample2,
        R.drawable.ic_undraw_broken,
        Uri.parse("https://www.amazon.at")
    ),
    POWERPLUG3(
    emptyList(),
    R.string.sample3,
    R.string.sample3,
    R.drawable.ic_image,
    null
    )
}