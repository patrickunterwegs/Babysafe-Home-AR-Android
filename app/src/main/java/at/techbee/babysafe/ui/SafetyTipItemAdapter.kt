package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.preference.PreferenceManager
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.databinding.DialogShopSelectBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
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

        val safetyTipUri1 = curTip.getLink1(context, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context))
        if(safetyTipUri1 != null) {
            holder.link1.setOnClickListener { openLinkOrChangeShopDialog1(curTip) }
            holder.link1.visibility = View.VISIBLE
        }
        else {
            holder.link1.visibility = View.GONE
        }

        val safetyTipUri2 = curTip.getLink1(context, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context))
        if(safetyTipUri2 != null) {
            holder.link2.setOnClickListener { openLinkOrChangeShopDialog2(curTip) }
            holder.link2.visibility = View.VISIBLE
        }
        else {
            holder.link2.visibility = View.GONE
        }

        holder.share.setOnClickListener {
            context.startActivity(curTip.getShareIntent(context, model.babyName, model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))
        }

        holder.card.setOnClickListener {
            if(holder.content.maxLines == 3)
                holder.content.maxLines = 1000
            else
                holder.content.maxLines = 3
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(false)
    }

    class SafetyTipItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var card: MaterialCardView = itemView.findViewById(R.id.safetytip_item_card)
        var featureImage: ImageView = itemView.findViewById(R.id.safetytip_item_feature_image)
        var title: TextView = itemView.findViewById(R.id.safetytip_item_title)
        var content: TextView = itemView.findViewById(R.id.safetytip_item_content)
        var link1: Chip = itemView.findViewById(R.id.safetytip_item_link1)
        var link2: Chip = itemView.findViewById(R.id.safetytip_item_link2)
        var share: Chip = itemView.findViewById(R.id.safetytip_item_share)

        //var card: MaterialCardView = itemView.findViewById(R.id.news_item_card)
    }

    class ListAdapterCallBack : DiffUtil.ItemCallback<SafetyTip>() {
        override fun areItemsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
        override fun areContentsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
    }


    private fun openLinkOrChangeShopDialog1(safetyTip: SafetyTip) {

        if(model.shoppingNetwork != null) {
            val intent = Intent(Intent.ACTION_VIEW, safetyTip.getLink1(context, model.shoppingNetwork!!))
            context.startActivity(intent)
        }
        else {
            val dialogShopSelectBinding = DialogShopSelectBinding.inflate(LayoutInflater.from(context), null, false)
            val arrayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, ShoppingNetwork.getAllDisplayNames())
            dialogShopSelectBinding.dialogShopSelectSpinner.adapter = arrayAdapter
            dialogShopSelectBinding.dialogShopSelectSpinner.setSelection(ShoppingNetwork.values().indexOf(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))

            MaterialAlertDialogBuilder(context)
                .setView(dialogShopSelectBinding.root)
                .setPositiveButton(R.string.save) { _, _ ->
                    val newIndex = dialogShopSelectBinding.dialogShopSelectSpinner.selectedItemPosition
                    val newShoppingNetwork = ShoppingNetwork.values()[newIndex]
                    PreferenceManager.getDefaultSharedPreferences(context).edit().putString(MainActivity.SETTING_SHOPPING_NETWORK, newShoppingNetwork.name).apply()
                    model.shoppingNetwork = newShoppingNetwork

                    val intent = Intent(Intent.ACTION_VIEW, safetyTip.getLink1(context, model.shoppingNetwork!!))
                    context.startActivity(intent)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }


    private fun openLinkOrChangeShopDialog2(safetyTip: SafetyTip) {

        if(model.shoppingNetwork != null) {
            val intent = Intent(Intent.ACTION_VIEW, safetyTip.getLink2(context, model.shoppingNetwork!!))
            context.startActivity(intent)
        }
        else {
            val dialogShopSelectBinding = DialogShopSelectBinding.inflate(LayoutInflater.from(context), null, false)
            val arrayAdapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, ShoppingNetwork.getAllDisplayNames())
            dialogShopSelectBinding.dialogShopSelectSpinner.adapter = arrayAdapter
            dialogShopSelectBinding.dialogShopSelectSpinner.setSelection(ShoppingNetwork.values().indexOf(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))

            MaterialAlertDialogBuilder(context)
                .setView(dialogShopSelectBinding.root)
                .setPositiveButton(R.string.save) { _, _ ->
                    val newIndex = dialogShopSelectBinding.dialogShopSelectSpinner.selectedItemPosition
                    val newShoppingNetwork = ShoppingNetwork.values()[newIndex]
                    PreferenceManager.getDefaultSharedPreferences(context).edit().putString(MainActivity.SETTING_SHOPPING_NETWORK, newShoppingNetwork.name).apply()
                    model.shoppingNetwork = newShoppingNetwork

                    val intent = Intent(Intent.ACTION_VIEW, safetyTip.getLink2(context, model.shoppingNetwork!!))
                    context.startActivity(intent)
                }
                .setNegativeButton(R.string.cancel, null)
                .show()
        }
    }
}