package at.techbee.babysafe.ui

import android.app.AlarmManager
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.NotificationCompat
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.BuildConfig
import at.techbee.babysafe.NotificationPublisher
import at.techbee.babysafe.R
import at.techbee.babysafe.databinding.FragmentNewsBinding
import at.techbee.babysafe.model.BabysafeModel
import at.techbee.babysafe.wordpress.WPPost
import java.util.concurrent.TimeUnit


/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val model: BabysafeModel by activityViewModels()
    private lateinit var newsItemAdapter: NewsItemAdapter

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentNewsBinding.inflate(inflater, container, false)

        binding.fragmentNewsRecycler.setHasFixedSize(false)
        newsItemAdapter = NewsItemAdapter(requireContext())
        binding.fragmentNewsRecycler.adapter = newsItemAdapter
        binding.fragmentNewsRecycler.scheduleLayoutAnimation()

        /*
        binding.fragmentNewsSwiperefresh.setOnRefreshListener {
            model.loadBlogPosts()
        }

        model.isRefreshingArticles.observe(viewLifecycleOwner) {
            binding.fragmentNewsSwiperefresh.isRefreshing = it
        }
         */

        model.articleListUnlocked.observe(viewLifecycleOwner) {
            newsItemAdapter.submitList(it)
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        model.unlockArticleIfApplicable()
        val unlockedPost = model.getNextArticleToUnlock()
        if(unlockedPost != null) {
            val nextNotification = if(BuildConfig.DEBUG)
                System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(2)
            else
                System.currentTimeMillis() + TimeUnit.DAYS.toMillis(1)
            scheduleNotification(nextNotification, unlockedPost)
        }
        model.updateNumNewArticlesUnlocked(0)
        model.resetNumNewArticles.postValue(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }


    private fun scheduleNotification(triggerTime: Long, unlockedPost: WPPost) {

        val firstReminderDelay = if(BuildConfig.DEBUG)
            TimeUnit.MINUTES.toMillis(3)
        else
            TimeUnit.DAYS.toMillis(3)
        val secondReminderDelay = if(BuildConfig.DEBUG)
            TimeUnit.MINUTES.toMillis(7)
        else
            TimeUnit.DAYS.toMillis(7)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            // prepare the intent that is passed to the notification in setContentIntent(...)
            // this will be the intent that is executed when the user clicks on the notification
            val mainActivityIntent = Intent(requireContext(), MainActivity::class.java)
            mainActivityIntent.putExtra("fromArticleNotification", true)
            val contentIntent = PendingIntent.getActivity(requireContext(), unlockedPost.id, mainActivityIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

            // this is the notification itself that will be put as an Extra into the notificationIntent
            val notification = NotificationCompat.Builder(requireContext(), MainActivity.ARTICLES_NOTIFICATION_CHANNEL_ID).apply {
                setSmallIcon(R.drawable.ic_baby_heart)
                setContentTitle(getText(R.string.articles_notification_title))
                setContentText(unlockedPost.title)
                setContentIntent(contentIntent)
                priority = NotificationCompat.PRIORITY_DEFAULT
                setWhen(triggerTime)
                //.setStyle(NotificationCompat.BigTextStyle().bigText(text))
            }.build()
            notification.flags = notification.flags or Notification.FLAG_AUTO_CANCEL

            // the notificationIntent that is an Intent of the NotificationPublisher Class
            val notificationIntent = Intent(context, NotificationPublisher::class.java).apply {
                putExtra(NotificationPublisher.NOTIFICATION_ID, unlockedPost.id)
                putExtra(NotificationPublisher.NOTIFICATION, notification)
            }

            // the pendingIntent is initiated that is passed on to the alarm manager
            val pendingIntent = PendingIntent.getBroadcast(context,0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

            // the alarmManager finally takes care, that the pendingIntent is queued to start the notification Intent that on click would start the contentIntent
            val alarmManager = context?.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent)


            // HANDLE FIRST REMINDER
            // this is the notification itself that will be put as an Extra into the notificationIntent
            val notificationFirstReminder = NotificationCompat.Builder(requireContext(), MainActivity.ARTICLES_NOTIFICATION_CHANNEL_ID).apply {
                setSmallIcon(R.drawable.ic_baby_heart)
                setContentTitle(getText(R.string.articles_notification_firstreminder_title))
                setContentText(unlockedPost.title)
                setContentIntent(contentIntent)
                priority = NotificationCompat.PRIORITY_DEFAULT
                setWhen(triggerTime + firstReminderDelay)
            }.build()
            notification.flags = notification.flags or Notification.FLAG_AUTO_CANCEL

            // the notificationIntent that is an Intent of the NotificationPublisher Class
            val notificationIntentFirstReminder = Intent(context, NotificationPublisher::class.java).apply {
                putExtra(NotificationPublisher.NOTIFICATION_ID, unlockedPost.id)
                putExtra(NotificationPublisher.NOTIFICATION, notificationFirstReminder)
            }

            // the pendingIntent is initiated that is passed on to the alarm manager
            val pendingIntentFirstReminder =
                PendingIntent.getBroadcast(context, 1, notificationIntentFirstReminder, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime + firstReminderDelay, pendingIntentFirstReminder)


            // HANDLE SECOND REMINDER
            // this is the notification itself that will be put as an Extra into the notificationIntent
            val notificationSecondReminder = NotificationCompat.Builder(requireContext(), MainActivity.ARTICLES_NOTIFICATION_CHANNEL_ID).apply {
                setSmallIcon(R.drawable.ic_baby_heart)
                setContentTitle(getText(R.string.articles_notification_secondreminder_title))
                setContentText(unlockedPost.title)
                setContentIntent(contentIntent)
                priority = NotificationCompat.PRIORITY_DEFAULT
                setWhen(triggerTime + secondReminderDelay)
            }.build()
            notification.flags = notification.flags or Notification.FLAG_AUTO_CANCEL

            // the notificationIntent that is an Intent of the NotificationPublisher Class
            val notificationIntentSecondReminder = Intent(context, NotificationPublisher::class.java).apply {
                putExtra(NotificationPublisher.NOTIFICATION_ID, unlockedPost.id)
                putExtra(NotificationPublisher.NOTIFICATION, notificationSecondReminder)
            }

            // the pendingIntent is initiated that is passed on to the alarm manager
            val pendingIntentSecondReminder =
                PendingIntent.getBroadcast(context, 2, notificationIntentSecondReminder, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerTime + secondReminderDelay, pendingIntentSecondReminder)

        } else {
            Log.i("scheduleNotification", "Due to necessity of PendingIntent.FLAG_IMMUTABLE, the notification functionality can only be used from Build Versions > M (Api-Level 23)")
        }
    }
}