package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.data.ShoppingNetwork
import at.techbee.babysafe.databinding.DialogFirstBannedBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder


class ChecklistItemAdapter(var context: Context, private var model: BabysafeModel) :
    ListAdapter<BabyDanger, ChecklistItemAdapter.ChecklistItemHolder>(ListAdapterCallBack()) {

    //private var markwon: Markwon? = null
    private var parentViewGroup: ViewGroup? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChecklistItemHolder {

        parentViewGroup = parent
        val itemHolder = LayoutInflater.from(context).inflate(R.layout.card_checklist_item, parent, false)
        return ChecklistItemHolder(itemHolder)
    }

    override fun onBindViewHolder(holder: ChecklistItemHolder, pos: Int) {

        val curBabyDanger = currentList[pos]
        holder.title.text = context.getString(curBabyDanger.title)
        holder.description.text = context.getString(curBabyDanger.description, model.babyName.value)

        val babyDangerUri = curBabyDanger.getLink(model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context))
        if(babyDangerUri != null) {
            holder.shoplinkButton.setOnClickListener {
                openLinkOrChangeShopDialog(curBabyDanger)
            }
            holder.shoplinkButton.visibility = View.VISIBLE
        }
        else {
            holder.shoplinkButton.visibility = View.GONE
        }

        holder.shareButton.setOnClickListener {
            context.startActivity(curBabyDanger.getShareIntent(context, model.babyName.value ?: context.getString(R.string.intro_default_baby_name), model.shoppingNetwork ?: ShoppingNetwork.getDefaultShoppingNetwork(context)))
        }

        holder.card.isChecked = curBabyDanger.isBanned
        if(holder.card.isChecked)
            holder.thumbsup.visibility = View.VISIBLE
        else
            holder.thumbsup.visibility = View.GONE

        holder.card.setOnClickListener {
            holder.card.isChecked = !holder.card.isChecked
            if(holder.card.isChecked) {
                holder.thumbsup.visibility = View.VISIBLE
                val anim = AnimationUtils.loadAnimation(context, R.anim.thumbsup_checked_animation)
                holder.thumbsup.startAnimation(anim)
            }
            else
                holder.thumbsup.visibility = View.GONE

            //holder.checkbox.isChecked = holder.card.isChecked
            if(model.bannedProgress.value == 0f)
                showFirstDangerBannedDialog()
            curBabyDanger.isBanned = !curBabyDanger.isBanned
            model.babyDangers.value = model.babyDangers.value    // notify observers
            model.saveBabyDangers()
        }

        //holder.checkboxImage.setImageResource(curBabyDanger.image)
        holder.checkboxImage.setImageResource(R.drawable.ic_hurt)

        holder.setIsRecyclable(false)
    }

    class ChecklistItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var title: TextView = itemView.findViewById(R.id.checklist_item_title)
        var description: TextView = itemView.findViewById(R.id.checklist_item_description)
        var checkboxImage: ImageView = itemView.findViewById(R.id.checklist_item_checkbox_image)
        var thumbsup: ImageView = itemView.findViewById(R.id.checklist_item_checkbox_checked)
        //var shoplinkChip: Chip = itemView.findViewById(R.id.checklist_item_shoplink)
        var shoplinkButton: Chip = itemView.findViewById(R.id.checklist_item_shoplink_button)
        var shareButton: Chip = itemView.findViewById(R.id.checklist_item_share_button)
        var card: MaterialCardView = itemView.findViewById(R.id.checklist_item_card)
    }


    class ListAdapterCallBack : DiffUtil.ItemCallback<BabyDanger>() {
        override fun areItemsTheSame(oldItem: BabyDanger, newItem: BabyDanger) = oldItem == newItem
        override fun areContentsTheSame(oldItem: BabyDanger, newItem: BabyDanger) = oldItem == newItem && oldItem.isUnlocked == newItem.isUnlocked && oldItem.isBanned == newItem.isBanned && oldItem.isCurDetected == newItem.isCurDetected && oldItem.isNewInSession == newItem.isNewInSession
    }

    private fun showFirstDangerBannedDialog() {

        val dialogBinding = DialogFirstBannedBinding.inflate(LayoutInflater.from(parentViewGroup?.context), parentViewGroup, false)
        dialogBinding.dialogFirstBannedText.text =  context.getString(R.string.checklist_dialog_first_banned_message, model.babyName.value)

        MaterialAlertDialogBuilder(context)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.close) { _, _ -> return@setPositiveButton  }
            .show()
    }

    private fun openLinkOrChangeShopDialog(babyDanger: BabyDanger) {
        model.shoppingNetwork?.let { shoppingNetwork ->
            babyDanger.getLink(shoppingNetwork)?.let { uri ->
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        } ?: ShoppingNetwork.openChangeShopDialog(context, model, babyDanger)
    }
}