package at.techbee.babysafe.ui

import android.os.Bundle
import android.os.CountDownTimer
import android.text.SpannableString
import android.text.style.RelativeSizeSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.R
import at.techbee.babysafe.data.BabyDanger
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.databinding.FragmentScoreBinding
import at.techbee.babysafe.model.BabysafeModel


/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class ScoreFragment : Fragment() {

    private var _binding: FragmentScoreBinding? = null
    private val model: BabysafeModel by activityViewModels()
    private var lastProgress = 0


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding

    private val countdowntime = 1000L
    private val countdowninterval = 10L
    private val progressTimer = object: CountDownTimer(countdowntime, countdowninterval) {
        override fun onTick(millisUntilFinished: Long) {
            val millisPassed = (countdowntime - millisUntilFinished).toFloat()
            val tickPercent = (millisPassed/countdowntime)
            val progressDiff = if(model.getProgress()-lastProgress < 0) 1 else model.getProgress()-lastProgress
            val progressBase = if(model.getProgress()-lastProgress < 0) 0 else lastProgress
            val tickProgress = progressBase + progressDiff * tickPercent
            binding?.scoreProgressbarNum?.text = tickProgress.toInt().toString()
            binding?.scoreProgressbar?.setProgressCompat(tickProgress.toInt(), true)
        }
        override fun onFinish() {
            binding?.scoreProgressbarNum?.text = model.getProgress().toString()
            binding?.scoreProgressbar?.setProgressCompat(model.getProgress(), true)
            lastProgress = model.getProgress()
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentScoreBinding.inflate(inflater, container, false)
        lastProgress = model.getProgress()

        progressTimer.start()
        if(model.getProgress() != 0)
            binding?.scoreFireworks?.playAnimation()

        setUpCheatModes()

        return binding!!.root
    }

    override fun onResume() {
        super.onResume()
        model.loadFromPrefs()
        if(lastProgress != model.getProgress() && model.getProgress() != 0) {
            progressTimer.start()
            binding?.scoreFireworks?.playAnimation()
        }


        // add some randomness to not sparkle synchronously
        binding?.scoreBadgeUnlockedSparkle?.speed = 0.95F
        binding?.scoreBadgeBannedSparkle?.speed = 1F
        binding?.scoreBadgeArticlesSparkle?.speed = 0.9F

        binding?.scoreBadgeUnlockedSparkle?.progress = 0F
        binding?.scoreBadgeBannedSparkle?.progress = 0F
        binding?.scoreBadgeArticlesSparkle?.progress = 0F
        binding?.scoreStarblast?.progress = 0F

        /* REVEAL EFFECT */
        /*
        ClipDrawable(binding?.scoreBadgeUnlocked?.drawable, Gravity.BOTTOM, ClipDrawable.VERTICAL).apply {
            level = (model.getUnlockedProgress() * 10000).toInt()
            binding?.scoreBadgeUnlocked?.setImageDrawable(this)
        }
        ClipDrawable(binding?.scoreBadgeBanned?.drawable, Gravity.BOTTOM, ClipDrawable.VERTICAL).apply {
            level = (model.getBannedProgress() * 10000).toInt()
            binding?.scoreBadgeBanned?.setImageDrawable(this)

        }
        ClipDrawable(binding?.scoreBadgeArticles?.drawable, Gravity.BOTTOM, ClipDrawable.VERTICAL).apply {
            level = (model.getSafetyTipsProgress() * 10000).toInt()
            binding?.scoreBadgeArticles?.setImageDrawable(this)
        }
         */

        if(model.babyDangersUnlocked.size == BabyDanger.values().size) {
            binding?.scoreBadgeUnlocked?.visibility = View.VISIBLE
            binding?.scoreBadgeUnlockedScore?.visibility = View.INVISIBLE
            binding?.scoreBadgeUnlockedSparkle?.playAnimation()
            binding?.scoreBadgeUnlocked?.alpha = 1.0F
        }
        else {
            binding?.scoreBadgeUnlocked?.visibility = View.INVISIBLE
            binding?.scoreBadgeUnlockedSparkle?.cancelAnimation()
            binding?.scoreBadgeUnlockedScore?.visibility = View.VISIBLE
            binding?.scoreBadgeUnlockedScore?.text = getSpannableForPoints(model.babyDangersUnlocked.count(), BabyDanger.values().size)
        }

        if(model.babyDangersBanned.size == BabyDanger.values().size) {
            binding?.scoreBadgeBanned?.visibility = View.VISIBLE
            binding?.scoreBadgeBannedScore?.visibility = View.INVISIBLE
            binding?.scoreBadgeBannedSparkle?.playAnimation()
            binding?.scoreBadgeBanned?.alpha = 1.0F
        }
        else {
            binding?.scoreBadgeBanned?.visibility = View.INVISIBLE
            binding?.scoreBadgeBannedSparkle?.cancelAnimation()
            binding?.scoreBadgeBannedScore?.visibility = View.VISIBLE
            binding?.scoreBadgeBannedScore?.text = getSpannableForPoints(model.babyDangersBanned.count(), BabyDanger.values().size)
        }

        if(model.safetyTipsRead.size == SafetyTip.values().size) {
            binding?.scoreBadgeArticles?.visibility = View.VISIBLE
            binding?.scoreBadgeArticlesScore?.visibility = View.INVISIBLE
            binding?.scoreBadgeArticlesSparkle?.playAnimation()
            binding?.scoreBadgeArticles?.alpha = 1.0F
        }
        else {
            binding?.scoreBadgeArticles?.visibility = View.INVISIBLE
            binding?.scoreBadgeArticlesSparkle?.cancelAnimation()
            binding?.scoreBadgeArticlesScore?.visibility = View.VISIBLE
            binding?.scoreBadgeArticlesScore?.text = getSpannableForPoints(model.safetyTipsUnlocked.count(), SafetyTip.values().size)
        }

        if(model.getProgress() == BabysafeModel.MAX_SCORE)
            binding?.scoreStarblast?.playAnimation()
        else
            binding?.scoreStarblast?.cancelAnimation()


        binding?.scoreHeader?.text = getString(R.string.score_nothing_unlocked_header)
        binding?.scoreText?.text = getString(R.string.score_nothing_unlocked_text, model.getProgress(), model.babyName)

        val percentUnlocked = model.babyDangersUnlocked.size.toFloat() / BabyDanger.values().size.toFloat()
        val percentBanned =  model.babyDangersBanned.size.toFloat() / BabyDanger.values().size.toFloat()

        when {
            model.babyDangersUnlocked.size == BabyDanger.values().size && model.babyDangersBanned.size == BabyDanger.values().size -> {   // all dangers unlocked and banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_king)
                binding?.scoreHeader?.text = getString(R.string.score_all_banned_header)
                binding?.scoreText?.text = getString(R.string.score_all_banned_text, model.getProgress(), model.babyName)
            }
            /* percentBanned == 1.0F -> {          // All of the dangers banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_jumping)
                binding?.scoreHeader?.text = getString(R.string.score_all_banned_header)
                binding?.scoreText?.text = getString(R.string.score_all_banned_header, model.getProgress(), model.babyName)
            } */
            percentBanned in 0.5 .. 0.99 -> {          // Half of the dangers banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_hero)
                binding?.scoreHeader?.text = getString(R.string.score_half_banned_header)
                binding?.scoreText?.text = getString(R.string.score_half_banned_text, model.getProgress(), model.babyName)
            }
            percentUnlocked == 1.0F -> {          // All dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_posing)
                binding?.scoreHeader?.text = getString(R.string.score_all_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_all_unlocked_text, model.getProgress(), model.babyName)
            }
            percentUnlocked in 0.5 .. 0.99 -> {          // Half of the dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_flying)
                binding?.scoreHeader?.text = getString(R.string.score_half_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_half_unlocked_text, model.getProgress(), model.babyName)
            }
            percentUnlocked in 0.1 .. 0.5 && percentBanned < 0.5 -> {          // Half of the dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_jumping)
                binding?.scoreHeader?.text = getString(R.string.score_first_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_first_unlocked_text, model.getProgress(), model.babyName)
            }
            else ->  {                // No dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_phone)
                binding?.scoreHeader?.text = getString(R.string.score_nothing_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_nothing_unlocked_text, model.getProgress(), model.babyName)
            }
        }
        binding?.scoreBottomImage?.visibility = View.VISIBLE
    }


    override fun onPause() {
        super.onPause()
        progressTimer.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun setUpCheatModes() {

        // unlock all Dangers on clicking 10 times on the unlock badge shadow
        var cheatUnlockAllCount = 0
        binding?.scoreBadgeUnlockedShadow?.setOnClickListener {
            if(cheatUnlockAllCount < 10)
                cheatUnlockAllCount++
            else {
                BabyDanger.values().forEach {
                    model.udpateDangerUnlocked(it)
                }
                Toast.makeText(context, "Cheater!", Toast.LENGTH_SHORT).show()
            }
        }

        // unlock all Articles on clicking 10 times on the unlock badge shadow
        var cheatUnlockAllArticlesCount = 0
        binding?.scoreBadgeArticlesShadow?.setOnClickListener {
            if(cheatUnlockAllArticlesCount < 10)
                cheatUnlockAllArticlesCount++
            else {
                model.unlockAllSafetyTips()
                Toast.makeText(context, "Cheater!", Toast.LENGTH_SHORT).show()
            }
        }

        // Reset dangers and articles
        var cheatResetAllCount = 0
        binding?.scoreBottomImage?.setOnClickListener {
            if(cheatResetAllCount < 10)
                cheatResetAllCount++
            else {
                model.resetAll()
                Toast.makeText(context, "You can start over now :-)", Toast.LENGTH_SHORT).show()
            }
        }

        var rainbowCount = 0
        binding?.scoreBadgeBannedShadow?.setOnClickListener {
            if(rainbowCount < 10)
                rainbowCount++
            else {
                binding?.scoreRainbow?.playAnimation()
            }
        }
    }

    /**
     * create spannable to make the total points smaller (from indexOf("/")), the actual points stay in he normal size
     */
    private fun getSpannableForPoints(points: Int, total: Int): SpannableString {
        val text = SpannableString("$points/$total")
        text.setSpan(RelativeSizeSpan(0.7f), text.indexOf("/"), text.length, 0)
        return text
    }
}