package at.techbee.babysafe.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.model.BabysafeModel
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

        holder.content.text = context.getString(curTip.description)

        if(curTip.image == null)
            holder.featureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(curTip.image)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image_broken)
                .into(holder.featureImage)
            holder.featureImage.visibility = View.VISIBLE
        }

        // TODO
        /*
        val link = curTip.content?.let { extractFirstLink(it) }
        if(link!= null) {
            holder.link.visibility = View.VISIBLE
            holder.link.setOnClickListener {
                context.startActivity(Intent(Intent.ACTION_VIEW, link))
            }
        } else
            holder.link.visibility = View.GONE
         */


        holder.share.setOnClickListener {
            context.startActivity(curTip.getShareIntent(context, model.babyName, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(false)
    }

    class SafetyTipItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var featureImage: ImageView = itemView.findViewById(R.id.safetytip_item_feature_image)
        var title: TextView = itemView.findViewById(R.id.safetytip_item_title)
        var content: TextView = itemView.findViewById(R.id.safetytip_item_content)
        var link: Button = itemView.findViewById(R.id.safetytip_item_link)
        var share: Button = itemView.findViewById(R.id.safetytip_item_share)

        //var card: MaterialCardView = itemView.findViewById(R.id.news_item_card)
    }

    class ListAdapterCallBack : DiffUtil.ItemCallback<SafetyTip>() {
        override fun areItemsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
        override fun areContentsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
    }

}