package at.techbee.babysafe.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import at.techbee.babysafe.databinding.FragmentNewsBinding
import at.techbee.babysafe.model.BabysafeModel


/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class NewsFragment : Fragment() {

    private var _binding: FragmentNewsBinding? = null
    private val model: BabysafeModel by activityViewModels()


    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentNewsBinding.inflate(inflater, container, false)

        binding.fragmentNewsRecycler.layoutManager = LinearLayoutManager(context)
        binding.fragmentNewsRecycler.setHasFixedSize(false)
        binding.fragmentNewsRecycler.adapter = NewsItemAdapter(requireContext(), model.blogPosts)
        binding.fragmentNewsRecycler.scheduleLayoutAnimation()

        binding.fragmentNewsSwiperefresh.setOnRefreshListener {
            model.loadBlogPosts()
        }

        model.isRefreshingPosts.observe(viewLifecycleOwner) {
            binding.fragmentNewsSwiperefresh.isRefreshing = it
        }

        model.blogPosts.observe(viewLifecycleOwner) {
            if(it.isNotEmpty()) {
                binding.fragmentNewsRecycler.adapter?.notifyDataSetChanged()
                binding.fragmentNewsBroken.visibility = View.GONE
            }
        }

        return binding.root

    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}