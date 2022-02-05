package at.techbee.babysafe.ui

import android.content.Context
import android.os.Build
import android.text.Html
import android.text.Html.FROM_HTML_MODE_COMPACT
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.wordpress.WPPost
import com.google.android.material.card.MaterialCardView
import com.squareup.picasso.Picasso
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


class NewsItemAdapter(var context: Context, var posts: List<WPPost>) :
    RecyclerView.Adapter<NewsItemAdapter.WPPostItemHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WPPostItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_news_item, parent, false)
        return WPPostItemHolder(itemHolder)

    }

    override fun getItemCount() = posts.size

    override fun onBindViewHolder(holder: WPPostItemHolder, pos: Int) {

        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.FULL, FormatStyle.SHORT)
        holder.datetime.text = posts[pos].datetime?.format(formatter)
        holder.title.text = posts[pos].title

        holder.content.text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            Html.fromHtml(posts[pos].content, FROM_HTML_MODE_COMPACT)
         else
            Html.fromHtml(posts[pos].content)

        if(posts[pos].image == null)
            holder.featureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(posts[pos].image)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image_broken)
                .into(holder.featureImage)
            holder.featureImage.visibility = View.VISIBLE
        }

        holder.card.setOnClickListener {
            if(holder.content.maxLines <=3)
                holder.content.maxLines = 1000
            else
                holder.content.maxLines = 3
            //holder.title.text = posts[pos].title
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(true)
    }

    class WPPostItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var featureImage: ImageView = itemView.findViewById(R.id.news_item_feature_image)
        var datetime: TextView = itemView.findViewById(R.id.news_item_datetime)
        var title: TextView = itemView.findViewById(R.id.news_item_title)
        var content: TextView = itemView.findViewById(R.id.news_item_content)

        var card: MaterialCardView = itemView.findViewById(R.id.news_item_card)
    }
}