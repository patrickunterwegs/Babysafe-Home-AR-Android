package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.R
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip


class ChecklistItemAdapter(var context: Context, private var model: BabysafeModel, private val adapterMode: Int) :
    RecyclerView.Adapter<ChecklistItemAdapter.ChecklistItemHolder>() {

    //private var markwon: Markwon? = null

    companion object {
        const val ADAPTER_MODE_SHOW_UNLOCKED = 0
        const val ADAPTER_MODE_SHOW_ON_SCREEN = 1
        const val ADAPTER_MODE_SHOW_ALL = 2
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChecklistItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_checklist_item, parent, false)

        return ChecklistItemHolder(itemHolder)
    }

    override fun getItemCount() = when(adapterMode) {
        ADAPTER_MODE_SHOW_UNLOCKED -> model.babyDangersUnlocked.size
        ADAPTER_MODE_SHOW_ON_SCREEN -> model.babyDangersCurrentlyDisplayed.value?.size ?:0
        ADAPTER_MODE_SHOW_ALL -> BabyDanger.values().size
        else -> BabyDanger.values().size
    }

    override fun onBindViewHolder(holder: ChecklistItemHolder, pos: Int) {

        val curBabyDanger = when(adapterMode) {
            ADAPTER_MODE_SHOW_UNLOCKED -> model.babyDangersUnlocked[pos]
            ADAPTER_MODE_SHOW_ON_SCREEN -> model.babyDangersCurrentlyDisplayed.value?.get(pos) ?: return
            ADAPTER_MODE_SHOW_ALL -> BabyDanger.values()[pos]
            else -> BabyDanger.values()[pos]
        }
        holder.title.text = context.getString(curBabyDanger.title ?: return)
        holder.description.text = context.getString(curBabyDanger.description ?: return, model.babyName)

        if(curBabyDanger.image == null)
            holder.image.visibility = View.GONE
        else {
            holder.image.setImageDrawable(ContextCompat.getDrawable(context, curBabyDanger.image))
            holder.image.visibility = View.VISIBLE
        }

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
            holder.shoplinkChip.visibility = View.GONE
            holder.shoplinkButton.visibility = View.GONE
        }

        /*
        holder.checkbox.isChecked = model.babyDangersBanned.contains(curBabyDanger)
        holder.checkbox.setOnCheckedChangeListener { _, isChecked ->
            model.udpateDangerBanned(curBabyDanger, isChecked)
        }

         */

        holder.card.isChecked = model.babyDangersBanned.contains(curBabyDanger)
        if(holder.card.isChecked)
            holder.shiba.visibility = View.VISIBLE
        else
            holder.shiba.visibility = View.INVISIBLE

        holder.card.setOnClickListener {
            holder.card.isChecked = !holder.card.isChecked
            model.udpateDangerBanned(curBabyDanger, holder.card.isChecked)
            if(holder.card.isChecked)
                holder.shiba.visibility = View.VISIBLE
            else
                holder.shiba.visibility = View.INVISIBLE
        }


        holder.setIsRecyclable(false)
    }

    class ChecklistItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var image: ImageView = itemView.findViewById(R.id.checklist_item_image)
        var title: TextView = itemView.findViewById(R.id.checklist_item_title)
        var description: TextView = itemView.findViewById(R.id.checklist_item_description)
        //var checkbox: CheckBox = itemView.findViewById(R.id.checklist_item_checkbox)
        var shiba: ImageView = itemView.findViewById(R.id.checklist_item_shiba)
        var shoplinkChip: Chip = itemView.findViewById(R.id.checklist_item_shoplink)
        //var shoplinkText: TextView = itemView.findViewById(R.id.checklist_item_shoplink_text)
        var shoplinkButton: TextView = itemView.findViewById(R.id.checklist_item_shoplink_button)

        var card: MaterialCardView = itemView.findViewById(R.id.checklist_item_card)
    }
}