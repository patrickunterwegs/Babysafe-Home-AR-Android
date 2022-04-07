package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.squareup.picasso.Picasso


class SafetyTipItemAdapter(var context: Context, private var model: BabysafeModel) :
    ListAdapter<SafetyTip, SafetyTipItemAdapter.SafetyTipItemHolder>(ListAdapterCallBack()) {

    //private var markwon: Markwon? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SafetyTipItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_safetytip_item, parent, false)

        /* markwon = Markwon.builder(context)
            .usePlugin(HtmlPlugin.create())
            .build()
         */

        return SafetyTipItemHolder(itemHolder)
    }

    override fun onBindViewHolder(holder: SafetyTipItemHolder, pos: Int) {

        val curTip = currentList[pos]
        holder.title.text = context.getString(curTip.title)
        /* val markwonContent = posts.value?.get(pos)?.content ?: ""
        markwon?.setMarkdown(holder.content, markwonContent)
         */

        holder.content.text = context.getString(curTip.description, model.babyName)

        if(curTip.image == null)
            holder.featureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(curTip.image)
                .placeholder(R.drawable.ic_babyfeet_banner)
                .error(R.drawable.ic_babyfeet_banner)
                .into(holder.featureImage)
            holder.featureImage.visibility = View.VISIBLE
        }

        /*
        val links = curTip.getLinks(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context))
        for (i in links.indices)  {
            val chip = LayoutInflater.from(context).inflate(R.layout.chip_shoplink, holder.chipgroup, false) as Chip
            chip.setText(links[i].buttonTextResId)
            chip.setOnClickListener { openLinkOrChangeShopDialog(curTip, i) }
            holder.chipgroup.addView(chip, 0)
        }



        holder.share.setOnClickListener {
            context.startActivity(curTip.getShareIntent(context, model.babyName, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))
        }

         */

        holder.card.setOnClickListener {
            val intent = Intent(context, SafetyTipDetailActivity::class.java)
            intent.putExtra("curTip", curTip.name)
            val options: ActivityOptionsCompat = ActivityOptionsCompat.makeSceneTransitionAnimation(
                context as AppCompatActivity, holder.card, context.getString(R.string.transition_safety_tip))
            context.startActivity(intent, options.toBundle())
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(false)
    }

    class SafetyTipItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var card: MaterialCardView = itemView.findViewById(R.id.safetytip_item_card)
        var featureImage: ImageView = itemView.findViewById(R.id.safetytip_item_feature_image)
        var title: TextView = itemView.findViewById(R.id.safetytip_item_title)
        var content: TextView = itemView.findViewById(R.id.safetytip_item_content)
        //var chipgroup: ChipGroup = itemView.findViewById(R.id.safetytip_chipgroup)
        //var share: Chip = itemView.findViewById(R.id.safetytip_item_share)

        //var card: MaterialCardView = itemView.findViewById(R.id.news_item_card)
    }

    class ListAdapterCallBack : DiffUtil.ItemCallback<SafetyTip>() {
        override fun areItemsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
        override fun areContentsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
    }


    private fun openLinkOrChangeShopDialog(safetyTip: SafetyTip, pos: Int) {

        model.shoppingNetwork?.let { shoppingNetwork ->
            context.startActivity(Intent(Intent.ACTION_VIEW, safetyTip.getShoppingUri(shoppingNetwork, pos).uri))
        } ?: ShoppingNetwork.openChangeShopDialog(context, model, safetyTip, pos)
    }
}