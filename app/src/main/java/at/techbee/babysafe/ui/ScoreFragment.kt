package at.techbee.babysafe.ui

import android.os.Bundle
import android.os.CountDownTimer
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.databinding.FragmentScoreBinding
import at.techbee.babysafe.model.BabysafeModel

/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class ScoreFragment : Fragment() {

    private var _binding: FragmentScoreBinding? = null
    private val model: BabysafeModel by activityViewModels()


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding

    private val countdowntime = 2000L
    private val countdowninterval = 10L
    private val progressTimer = object: CountDownTimer(countdowntime, countdowninterval) {
        override fun onTick(millisUntilFinished: Long) {
            val millisPassed = (countdowntime - millisUntilFinished).toFloat()
            val tickPercent = (millisPassed/countdowntime)
            binding?.progressBarNum?.text = (model.progress.value?.times(tickPercent))?.toInt().toString()
            binding?.progressBar?.setProgressCompat((model.progress.value?.times(tickPercent))?.toInt()?:0, true)
        }
        override fun onFinish() {
            binding?.progressBarNum?.text = model.progress.value.toString()
            binding?.progressBar?.setProgressCompat(model.progress.value ?: 0, true)
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        model.progress.observe(viewLifecycleOwner) {
            progressTimer.start()
        }

        _binding = FragmentScoreBinding.inflate(inflater, container, false)
        return binding!!.root
    }


    override fun onPause() {
        super.onPause()
        progressTimer.cancel()
        binding?.progressBarNum?.text = "0"
        binding?.progressBar?.setProgressCompat(0, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}