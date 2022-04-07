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
import com.squareup.picasso.Picasso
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
            binding.safetytipDetailContent.text = getString(curTip.description, model.babyName)

            if (curTip.image == null)
                binding.safetytipDetailFeatureImage.visibility = View.GONE
            else {
                Picasso.get()
                    .load(curTip.image)
                    .placeholder(R.drawable.ic_babyfeet_banner)
                    .error(R.drawable.ic_babyfeet_banner)
                    .into(binding.safetytipDetailFeatureImage)
                binding.safetytipDetailFeatureImage.visibility = View.VISIBLE
            }

            val links = curTip.getLinks(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(this))
            for (i in links.indices) {
                val chip = LayoutInflater.from(this).inflate(R.layout.chip_shoplink, binding.safetytipDetailChipgroup, false) as Chip
                chip.setText(links[i].buttonTextResId)
                chip.setOnClickListener { openLinkOrChangeShopDialog(curTip, i) }
                binding.safetytipDetailChipgroup.addView(chip, 0)
            }

            binding.safetytipDetailFeatureShare.setOnClickListener {
                startActivity(curTip.getShareIntent(this, model.babyName, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(this)))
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
            this.startActivity(Intent(Intent.ACTION_VIEW, safetyTip.getShoppingUri(shoppingNetwork, pos).uri))
        } ?: ShoppingNetwork.openChangeShopDialog(this, model, safetyTip, pos)
    }
}