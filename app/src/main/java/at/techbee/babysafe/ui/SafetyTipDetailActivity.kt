package at.techbee.babysafe.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import at.techbee.babysafe.R
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.databinding.ActivitySafetytipDetailBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.chip.Chip
import java.lang.IllegalArgumentException

class SafetyTipDetailActivity : AppCompatActivity() {

    private lateinit var model: BabysafeModel
    private lateinit var binding: ActivitySafetytipDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(MainActivity.getUserTheme(this))
        super.onCreate(savedInstanceState)

        binding = ActivitySafetytipDetailBinding.inflate(layoutInflater)
        model = ViewModelProvider(this)[BabysafeModel::class.java]

        try {
            val curTip = SafetyTip.valueOf(intent.extras?.getString("curTip") ?: throw IllegalArgumentException())

            binding.safetytipDetailTitle.text = getString(curTip.title)
            binding.safetytipDetailContent.text = getString(curTip.description, model.babyName.value)

            if (curTip.image == null)
                binding.safetytipDetailFeatureImage.visibility = View.GONE
            else {
                binding.safetytipDetailFeatureImage.setImageResource(curTip.image)
                binding.safetytipDetailFeatureImage.visibility = View.VISIBLE
            }

            val links = curTip.getLinks(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(this))
            if(links.isEmpty())
                binding.safetytipDetailShoppingCard.visibility = View.GONE
            else {
                for (i in links.indices) {
                    val chip = LayoutInflater.from(this).inflate(R.layout.chip_shoplink, binding.safetytipDetailShoppingLinkContainer, false) as Chip
                    chip.setText(links[i].buttonTextResId)
                    chip.setOnClickListener { openLinkOrChangeShopDialog(curTip, i) }
                    binding.safetytipDetailShoppingLinkContainer.addView(chip)
                }
            }

            binding.safetytipDetailFeatureShare.setOnClickListener {
                startActivity(curTip.getShareIntent(this, model.babyName.value ?: getString(R.string.intro_default_baby_name), model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(this)))
            }

            binding.safetytipDetailFeatureClose.setOnClickListener {
                onBackPressed()
            }

        } catch (e: IllegalArgumentException) {
            finish()
        }

        setContentView(binding.root)
    }


    private fun openLinkOrChangeShopDialog(safetyTip: SafetyTip, pos: Int) {

        model.shoppingNetwork?.let { shoppingNetwork ->
            val uri =  safetyTip.getShoppingUri(shoppingNetwork, pos)?.uri
            if (uri == null)
                this.recreate()               // shopping network doesn't have the same number of links, restart activity
            else
                this.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } ?: ShoppingNetwork.openChangeShopDialog(this, model, safetyTip, pos)
    }
}