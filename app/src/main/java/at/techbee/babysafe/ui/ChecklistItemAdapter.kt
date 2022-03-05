package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.graphics.BlurMaskFilter
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.databinding.DialogFirstBannedBinding
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView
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
        holder.description.text = context.getString(curBabyDanger.description, model.babyName)

        val babyDangerUri = try {
            Uri.parse(curBabyDanger.link?.let { context.getString(it) })
        } catch (e: NullPointerException) {
            Log.w("shopLink", "Failed parsing uri for shopLink. \n$e")
            null
        }

        if(babyDangerUri != null) {
            holder.shoplinkButton.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, babyDangerUri)
                context.startActivity(intent)
            }
            holder.shoplinkButton.visibility = View.VISIBLE
        }
        else {
            holder.shoplinkButton.visibility = View.GONE
        }

        holder.shareButton.setOnClickListener {
            context.startActivity(curBabyDanger.getShareIntent(context, model.babyName))
        }

        holder.card.isChecked = model.babyDangersBanned.contains(curBabyDanger)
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
            if(model.babyDangersBanned.isEmpty())
                showFirstDangerBannedDialog()
            model.udpateDangerBanned(curBabyDanger, holder.card.isChecked)
        }

        //if(curBabyDanger == BabyDanger.FURNITURE_DRAWER) {
            val radiusDesc: Float = holder.description.textSize / 3
            val filterDesc = BlurMaskFilter(radiusDesc, BlurMaskFilter.Blur.NORMAL)
            holder.description.paint.maskFilter = filterDesc
            val radiusTitle: Float = holder.description.textSize / 3
            val filterTitle = BlurMaskFilter(radiusTitle, BlurMaskFilter.Blur.NORMAL)
            holder.title.paint.maskFilter = filterTitle
        //}

        holder.setIsRecyclable(false)
    }

    class ChecklistItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var title: TextView = itemView.findViewById(R.id.checklist_item_title)
        var description: TextView = itemView.findViewById(R.id.checklist_item_description)
        var thumbsup: ImageView = itemView.findViewById(R.id.checklist_item_checkbox_checked)
        //var shoplinkChip: Chip = itemView.findViewById(R.id.checklist_item_shoplink)
        var shoplinkButton: Button = itemView.findViewById(R.id.checklist_item_shoplink_button)
        var shareButton: Button = itemView.findViewById(R.id.checklist_item_share_button)
        var card: MaterialCardView = itemView.findViewById(R.id.checklist_item_card)
    }


    class ListAdapterCallBack : DiffUtil.ItemCallback<BabyDanger>() {
        override fun areItemsTheSame(oldItem: BabyDanger, newItem: BabyDanger) = oldItem == newItem
        override fun areContentsTheSame(oldItem: BabyDanger, newItem: BabyDanger) = oldItem == newItem
    }

    private fun showFirstDangerBannedDialog() {

        val dialogBinding = DialogFirstBannedBinding.inflate(LayoutInflater.from(parentViewGroup?.context), parentViewGroup, false)
        dialogBinding.dialogFirstBannedText.text =  context.getString(R.string.checklist_dialog_first_banned_message, model.babyName)

        MaterialAlertDialogBuilder(context)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.close) { _, _ -> return@setPositiveButton  }
            .show()
    }
}