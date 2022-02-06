package at.techbee.babysafe.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import at.techbee.babysafe.BabyDanger
import at.techbee.babysafe.databinding.FragmentChecklistBinding
import at.techbee.babysafe.model.BabysafeModel

/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class ChecklistFragment : Fragment() {

    private var _binding: FragmentChecklistBinding? = null
    private val model: BabysafeModel by activityViewModels()


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentChecklistBinding.inflate(inflater, container, false)

        val babyDangers = MutableLiveData(BabyDanger.values().toList())

        binding.fragmentChecklistRecycler.layoutManager = LinearLayoutManager(context)
        binding.fragmentChecklistRecycler.setHasFixedSize(false)
        binding.fragmentChecklistRecycler.adapter = ChecklistItemAdapter(requireContext(), babyDangers)
        binding.fragmentChecklistRecycler.scheduleLayoutAnimation()

        return binding.root

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}