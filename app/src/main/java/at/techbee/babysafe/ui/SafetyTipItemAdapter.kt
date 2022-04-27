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
import at.techbee.babysafe.model.BabysafeModel
import com.google.android.material.card.MaterialCardView


class SafetyTipItemAdapter(var context: Context, private var model: BabysafeModel) :
    ListAdapter<SafetyTip, SafetyTipItemAdapter.SafetyTipItemHolder>(ListAdapterCallBack()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SafetyTipItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_safetytip_item, parent, false)

        return SafetyTipItemHolder(itemHolder)
    }

    override fun onBindViewHolder(holder: SafetyTipItemHolder, pos: Int) {

        val curTip = currentList[pos]
        holder.title.text = context.getString(curTip.title)
        holder.content.text = context.getString(curTip.description, model.babyName.value)

        if(curTip.image == null)
            holder.featureImage.visibility = View.GONE
        else {
            holder.featureImage.setImageResource(curTip.image)
            holder.featureImage.visibility = View.VISIBLE
        }

        if(curTip.isRead)
            holder.tipReadDot.visibility = View.GONE

        holder.card.setOnClickListener {
            curTip.isRead = true
            model.saveSafetyTips()
            holder.tipReadDot.visibility = View.GONE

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
        var tipReadDot: ImageView = itemView.findViewById(R.id.safetytip_item_dot)
    }

    class ListAdapterCallBack : DiffUtil.ItemCallback<SafetyTip>() {
        override fun areItemsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
        override fun areContentsTheSame(oldItem: SafetyTip, newItem: SafetyTip) = oldItem == newItem
    }
}