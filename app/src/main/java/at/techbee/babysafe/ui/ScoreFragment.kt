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
import at.techbee.babysafe.BuildConfig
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
    private var lastScore = 0
    private var curScore = 0

    private var unlockedProgress: Float? = null
    private var bannedProgress: Float? = null
    private var safetyTipProgress: Float? = null


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding

    private val countdowntime = 1000L
    private val countdowninterval = 10L
    private val progressTimer = object: CountDownTimer(countdowntime, countdowninterval) {
        override fun onTick(millisUntilFinished: Long) {
            val millisPassed = (countdowntime - millisUntilFinished).toFloat()
            val tickPercent = (millisPassed/countdowntime)
            val progressDiff = if(curScore-lastScore < 0) 1 else curScore-lastScore
            val progressBase = if(curScore-lastScore < 0) 0 else lastScore
            val tickProgress = progressBase + progressDiff * tickPercent
            binding?.scoreProgressbarNum?.text = tickProgress.toInt().toString()
            binding?.scoreProgressbar?.setProgressCompat(tickProgress.toInt(), true)
        }
        override fun onFinish() {
            binding?.scoreProgressbarNum?.text = curScore.toString()
            binding?.scoreProgressbar?.setProgressCompat(curScore, true)
            lastScore = curScore
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentScoreBinding.inflate(inflater, container, false)

        if(BuildConfig.DEBUG)
            setUpCheatModes()

        model.unlockedProgress.observe(viewLifecycleOwner) {
            if (it == 1.0f) {
                binding?.scoreBadgeUnlocked?.visibility = View.VISIBLE
                binding?.scoreBadgeUnlockedScore?.visibility = View.INVISIBLE
                binding?.scoreBadgeUnlockedSparkle?.playAnimation()
                binding?.scoreBadgeUnlocked?.alpha = 1.0F
            } else {
                binding?.scoreBadgeUnlocked?.visibility = View.INVISIBLE
                binding?.scoreBadgeUnlockedSparkle?.cancelAnimation()
                binding?.scoreBadgeUnlockedScore?.visibility = View.VISIBLE
                binding?.scoreBadgeUnlockedScore?.text = getSpannableForPoints(model.babyDangers.value?.filter { dangers -> dangers.isUnlocked }?.size ?: 0, BabyDanger.values().size)
            }
            unlockedProgress = it
            updateScore()
        }

        model.bannedProgress.observe(viewLifecycleOwner) {
            if(it == 1.0f) {
                binding?.scoreBadgeBanned?.visibility = View.VISIBLE
                binding?.scoreBadgeBannedScore?.visibility = View.INVISIBLE
                binding?.scoreBadgeBannedSparkle?.playAnimation()
                binding?.scoreBadgeBanned?.alpha = 1.0F
            }
            else {
                binding?.scoreBadgeBanned?.visibility = View.INVISIBLE
                binding?.scoreBadgeBannedSparkle?.cancelAnimation()
                binding?.scoreBadgeBannedScore?.visibility = View.VISIBLE
                binding?.scoreBadgeBannedScore?.text = getSpannableForPoints(model.babyDangers.value?.filter { dangers -> dangers.isBanned }?.size ?:0, BabyDanger.values().size)
            }
            bannedProgress = it
            updateScore()
        }

        model.safetyTipsProgress.observe(viewLifecycleOwner) {
            if(it == 1.0f) {
                binding?.scoreBadgeArticles?.visibility = View.VISIBLE
                binding?.scoreBadgeArticlesScore?.visibility = View.INVISIBLE
                binding?.scoreBadgeArticlesSparkle?.playAnimation()
                binding?.scoreBadgeArticles?.alpha = 1.0F
            }
            else {
                binding?.scoreBadgeArticles?.visibility = View.INVISIBLE
                binding?.scoreBadgeArticlesSparkle?.cancelAnimation()
                binding?.scoreBadgeArticlesScore?.visibility = View.VISIBLE
                binding?.scoreBadgeArticlesScore?.text = getSpannableForPoints(model.safetyTips.value?.filter { dangers -> dangers.isRead }?.size ?:0, SafetyTip.values().size)
            }
            safetyTipProgress = it
            updateScore()
        }

        model.babyName.observe(viewLifecycleOwner) {
            updateScore()
        }

        return binding!!.root
    }

    override fun onResume() {
        super.onResume()
        model.loadFromPrefs()
        updateScore()     // Also updates baby name if changed!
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
                model.unlockAllBabyDangers()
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

    private fun updateScore() {

        curScore = getScore() ?: return

        if(lastScore != curScore && curScore != 0) {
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

        if(curScore == BabysafeModel.MAX_SCORE)
            binding?.scoreStarblast?.playAnimation()
        else
            binding?.scoreStarblast?.cancelAnimation()


        binding?.scoreHeader?.text = getString(R.string.score_nothing_unlocked_header)
        binding?.scoreText?.text = getString(R.string.score_nothing_unlocked_text, curScore, model.babyName.value)

        when {
            model.unlockedProgress.value?:0f == 1.0f && model.bannedProgress.value?:0 == 1.0f -> {   // all dangers unlocked and banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_king)
                binding?.scoreHeader?.text = getString(R.string.score_all_banned_header)
                binding?.scoreText?.text = getString(R.string.score_all_banned_text, curScore, model.babyName.value)
            }
            /* percentBanned == 1.0F -> {          // All of the dangers banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_jumping)
                binding?.scoreHeader?.text = getString(R.string.score_all_banned_header)
                binding?.scoreText?.text = getString(R.string.score_all_banned_header, score, model.babyName.value)
            } */
            model.bannedProgress.value?:0f in 0.5 .. 0.99 -> {          // Half of the dangers banned
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_hero)
                binding?.scoreHeader?.text = getString(R.string.score_half_banned_header)
                binding?.scoreText?.text = getString(R.string.score_half_banned_text, curScore, model.babyName.value)
            }
            model.unlockedProgress.value?:0f == 1.0F -> {          // All dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_posing)
                binding?.scoreHeader?.text = getString(R.string.score_all_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_all_unlocked_text, curScore, model.babyName.value)
            }
            model.unlockedProgress.value?:0f in 0.5 .. 0.99 -> {          // Half of the dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_flying)
                binding?.scoreHeader?.text = getString(R.string.score_half_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_half_unlocked_text, curScore, model.babyName.value)
            }
            model.unlockedProgress.value?:0f in 0.1 .. 0.5 -> {          // Half of the dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_jumping)
                binding?.scoreHeader?.text = getString(R.string.score_first_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_first_unlocked_text, curScore, model.babyName.value)
            }
            else ->  {                // No dangers unlocked
                binding?.scoreBottomImage?.setImageResource(R.drawable.ic_astronaut_phone)
                binding?.scoreHeader?.text = getString(R.string.score_nothing_unlocked_header)
                binding?.scoreText?.text = getString(R.string.score_nothing_unlocked_text, curScore, model.babyName.value)
            }
        }
        binding?.scoreBottomImage?.visibility = View.VISIBLE
    }

    /**
     * @return A weighted score based on babyDangersBanned, babyDangersUnlocked and articlesUnlocked
     */
    private fun getScore(): Int? {

        if(unlockedProgress == null || bannedProgress == null || safetyTipProgress == null)
            return null

        val scoreStart = 0.1F * BabysafeModel.MAX_SCORE
        val scoreUnlocked = 0.25F * BabysafeModel.MAX_SCORE * unlockedProgress!!
        val scoreBanned = 0.4F * BabysafeModel.MAX_SCORE * bannedProgress!!
        val scoreTips = 0.25F * BabysafeModel.MAX_SCORE * safetyTipProgress!!

        return (scoreStart + scoreUnlocked + scoreBanned + scoreTips).toInt()
    }
}