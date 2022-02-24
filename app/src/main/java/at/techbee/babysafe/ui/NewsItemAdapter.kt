package at.techbee.babysafe.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.Html
import android.util.Log
import android.util.Patterns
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
import at.techbee.babysafe.model.BabysafeModel
import at.techbee.babysafe.wordpress.WPPost
import com.squareup.picasso.Picasso
import java.lang.NullPointerException
import java.util.regex.Matcher


class NewsItemAdapter(var context: Context, private val model: BabysafeModel) :
    ListAdapter<WPPost, NewsItemAdapter.WPPostItemHolder>(ListAdapterCallBack()) {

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

    override fun getItemCount() = model.articleListUnlocked.size

    override fun onBindViewHolder(holder: WPPostItemHolder, pos: Int) {

        val curBlogPost = currentList[pos]
        holder.title.text = curBlogPost.title
        /* val markwonContent = posts.value?.get(pos)?.content ?: ""
        markwon?.setMarkdown(holder.content, markwonContent)
         */

        holder.content.text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
            Html.fromHtml(curBlogPost.content, Html.FROM_HTML_MODE_COMPACT)
        else
            Html.fromHtml(curBlogPost.content)

        if(curBlogPost.image == null)
            holder.featureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(curBlogPost.image)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image_broken)
                .into(holder.featureImage)
            holder.featureImage.visibility = View.VISIBLE
        }

        val link = curBlogPost.content?.let { extractFirstLink(it) }
        if(link!= null) {
            holder.link.visibility = View.VISIBLE
            holder.link.setOnClickListener {
                context.startActivity(Intent(Intent.ACTION_VIEW, link))
            }
        } else
            holder.link.visibility = View.GONE

        holder.share.setOnClickListener {
            startShareIntent(curBlogPost)
        }

        //scrolling is much smoother when isRecyclable is set to false
        holder.setIsRecyclable(false)
    }

    class WPPostItemHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var featureImage: ImageView = itemView.findViewById(R.id.news_item_feature_image)
        var title: TextView = itemView.findViewById(R.id.news_item_title)
        var content: TextView = itemView.findViewById(R.id.news_item_content)
        var link: Button = itemView.findViewById(R.id.news_item_link)
        var share: Button = itemView.findViewById(R.id.news_item_share)

        //var card: MaterialCardView = itemView.findViewById(R.id.news_item_card)
    }

    class ListAdapterCallBack : DiffUtil.ItemCallback<WPPost>() {
        override fun areItemsTheSame(oldItem: WPPost, newItem: WPPost) = oldItem == newItem
        override fun areContentsTheSame(oldItem: WPPost, newItem: WPPost) = oldItem == newItem
    }

    private fun extractFirstLink(text: String): Uri? {
        val m: Matcher = Patterns.WEB_URL.matcher(text)
        while (m.find()) {
            val linkText = m.group()
            try {
                val linkUri = Uri.parse(linkText)
                Log.d("extractFirstLink", "URL extracted: ${m.group()}")
                if(linkUri?.scheme?.startsWith("http") == true)
                    return linkUri
            } catch (e: NullPointerException) {
                Log.d("extractFirstLink", "Uri parsing failed, trying to find another one.")
            }
        }
        return null
    }

    private fun startShareIntent(post: WPPost) {

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            val subject = "TO BE DONE... Babysafe: ${post.title}"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            var shareText = post.title + System.lineSeparator()
            // TODO not working properly, needs more investigation
            shareText+= if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N)
                Html.fromHtml(post.content, Html.FROM_HTML_SEPARATOR_LINE_BREAK_PARAGRAPH or Html.FROM_HTML_MODE_COMPACT)
            else
                Html.fromHtml(post.content)
            shareText += System.lineSeparator() + System.lineSeparator()
            shareText += "Brought to you by Babysafe <link>"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(shareIntent)
    }
}