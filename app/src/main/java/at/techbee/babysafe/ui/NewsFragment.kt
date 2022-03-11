package at.techbee.babysafe.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.databinding.FragmentNewsBinding
import at.techbee.babysafe.model.BabysafeModel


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

        model.articleList.observe(viewLifecycleOwner) {
            newsItemAdapter.submitList(it)
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}