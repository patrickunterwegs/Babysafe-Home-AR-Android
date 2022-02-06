package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.R
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip


class ChecklistItemAdapter(var context: Context, private var dangers: LiveData<List<BabyDanger>>) :
    RecyclerView.Adapter<ChecklistItemAdapter.ChecklistItemHolder>() {

    //private var markwon: Markwon? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChecklistItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_checklist_item, parent, false)

        return ChecklistItemHolder(itemHolder)

    }

    override fun getItemCount() = dangers.value?.size ?: 0

    override fun onBindViewHolder(holder: ChecklistItemHolder, pos: Int) {

        holder.title.text = context.getString(dangers.value?.get(pos)?.title ?: return)
        holder.description.text = context.getString(dangers.value?.get(pos)?.description ?: return)

        if(dangers.value?.get(pos)?.image == null)
            holder.image.visibility = View.GONE
        else {
            holder.image.setImageDrawable(ContextCompat.getDrawable(context, dangers.value?.get(pos)?.image!!))
            holder.image.visibility = View.VISIBLE
        }

        if(dangers.value?.get(pos)?.link != null) {
            holder.shoplinkChip.visibility = View.VISIBLE
            holder.shoplinkChip.text = dangers.value?.get(pos)?.link.toString()
            holder.shoplinkChip.setOnClickListener {
                val intent = Intent(Intent.ACTION_VIEW, dangers.value?.get(pos)?.link)
                context.startActivity(intent)
            }
            holder.shoplinkText.visibility = View.VISIBLE
        }
        else {
            holder.shoplinkChip.visibility = View.GONE
            holder.shoplinkText.visibility = View.GONE
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(true)
    }

    class ChecklistItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var image: ImageView = itemView.findViewById(R.id.checklist_item_image)
        var title: TextView = itemView.findViewById(R.id.checklist_item_title)
        var description: TextView = itemView.findViewById(R.id.checklist_item_description)
        var checkbox: CheckBox = itemView.findViewById(R.id.checklist_item_checkbox)
        var shoplinkChip: Chip = itemView.findViewById(R.id.checklist_item_shoplink)
        var shoplinkText: TextView = itemView.findViewById(R.id.checklist_item_shoplink_text)


        var card: MaterialCardView = itemView.findViewById(R.id.checklist_item_card)
    }
}