package at.techbee.babysafe.ui

import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.databinding.FragmentScoreBinding
import at.techbee.babysafe.model.BabysafeModel
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.model.KeyPath
import com.google.android.material.color.MaterialColors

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
            binding?.progressBarNum?.text = tickProgress.toInt().toString()
            binding?.progressBar?.setProgressCompat(tickProgress.toInt(), true)
        }
        override fun onFinish() {
            binding?.progressBarNum?.text = model.getProgress().toString()
            binding?.progressBar?.setProgressCompat(model.getProgress(), true)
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
        return binding!!.root
    }

    override fun onResume() {
        super.onResume()
        if(lastProgress != model.getProgress())
            progressTimer.start()

        val badgeHiddenColor = MaterialColors.getColor(requireContext(), com.google.android.material.R.attr.colorSecondaryContainer, Color.LTGRAY)
        binding?.scoreBadgeBannedShadow?.addValueCallback(KeyPath("**"), LottieProperty.COLOR_FILTER) {
            PorterDuffColorFilter(badgeHiddenColor, PorterDuff.Mode.SRC_ATOP)
        }
        binding?.scoreBadgeUnlockedShadow?.addValueCallback(KeyPath("**"), LottieProperty.COLOR_FILTER) {
            PorterDuffColorFilter(badgeHiddenColor, PorterDuff.Mode.SRC_ATOP)
        }
        binding?.scoreBadgeArticlesShadow?.addValueCallback(KeyPath("**"), LottieProperty.COLOR_FILTER) {
            PorterDuffColorFilter(badgeHiddenColor, PorterDuff.Mode.SRC_ATOP)
        }

        if(model.babyDangersUnlocked.size == BabyDanger.values().size)
            binding?.scoreBadgeUnlocked?.visibility = View.VISIBLE
        else
            binding?.scoreBadgeUnlocked?.visibility = View.INVISIBLE
        if(model.babyDangersBanned.size == BabyDanger.values().size)
            binding?.scoreBadgeBanned?.visibility = View.VISIBLE
        else
            binding?.scoreBadgeBanned?.visibility = View.INVISIBLE
        if(model.articleListUnlocked.size == model.articleList.size && model.articleList.isNotEmpty())
            binding?.scoreBadgeArticles?.visibility = View.VISIBLE
        else
            binding?.scoreBadgeArticles?.visibility = View.INVISIBLE
    }


    override fun onPause() {
        super.onPause()
        progressTimer.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}