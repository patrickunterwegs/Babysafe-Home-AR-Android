package at.techbee.babysafe.ui

import android.content.Context
import android.os.Build
import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.LiveData
import androidx.recyclerview.widget.RecyclerView
import at.techbee.babysafe.R
import at.techbee.babysafe.wordpress.WPPost
import com.google.android.material.card.MaterialCardView
import com.squareup.picasso.Picasso
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle


class NewsItemAdapter(var context: Context, var posts: LiveData<List<WPPost>>) :
    RecyclerView.Adapter<NewsItemAdapter.WPPostItemHolder>() {

    //private var markwon: Markwon? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WPPostItemHolder {

        val itemHolder = LayoutInflater.from(parent.context)
            .inflate(R.layout.card_news_item, parent, false)

        /* markwon = Markwon.builder(context)
            .usePlugin(HtmlPlugin.create())
            .build()
         */

        return WPPostItemHolder(itemHolder)

    }

    override fun getItemCount() = posts.value?.size ?: 0

    override fun onBindViewHolder(holder: WPPostItemHolder, pos: Int) {

        val formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.FULL, FormatStyle.SHORT)
        holder.datetime.text = posts.value?.get(pos)?.datetime?.format(formatter)
        holder.title.text = posts.value?.get(pos)?.title
        /* val markwonContent = posts.value?.get(pos)?.content ?: ""
        markwon?.setMarkdown(holder.content, markwonContent)
         */

        holder.content.text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            Html.fromHtml(posts.value?.get(pos)?.content, Html.FROM_HTML_MODE_COMPACT)
        else
            Html.fromHtml(posts.value?.get(pos)?.content)

        if(posts.value?.get(pos)?.image == null)
            holder.featureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(posts.value?.get(pos)?.image)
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