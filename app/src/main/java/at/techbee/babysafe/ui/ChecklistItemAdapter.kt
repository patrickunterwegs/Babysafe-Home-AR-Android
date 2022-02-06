package at.techbee.babysafe.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.R
import com.google.android.material.card.MaterialCardView


class ChecklistItemAdapter(var context: Context, var dangers: LiveData<List<BabyDanger>>) :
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


        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(true)
    }

    class ChecklistItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var image: ImageView = itemView.findViewById(R.id.checklist_item_image)
        var title: TextView = itemView.findViewById(R.id.checklist_item_title)
        var description: TextView = itemView.findViewById(R.id.checklist_item_description)
        var checkbox: CheckBox = itemView.findViewById(R.id.checklist_item_checkbox)

        var card: MaterialCardView = itemView.findViewById(R.id.checklist_item_card)
    }
}