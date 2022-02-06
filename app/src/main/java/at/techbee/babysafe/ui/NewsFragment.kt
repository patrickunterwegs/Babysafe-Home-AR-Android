package at.techbee.babysafe.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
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

    companion object {
        const val PREFS_NEWS = "prefsNews"
        const val PREFS_NEWS_POSTSREAD = "prefsNewsPostsread"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val prefs = requireActivity().getSharedPreferences(PREFS_NEWS, Context.MODE_PRIVATE)
        model.blogPostsRead.postValue(prefs.getStringSet(PREFS_NEWS_POSTSREAD, emptySet())?.toMutableList() ?: mutableListOf())

        _binding = FragmentNewsBinding.inflate(inflater, container, false)

        binding.fragmentNewsRecycler.setHasFixedSize(false)
        binding.fragmentNewsRecycler.adapter = NewsItemAdapter(requireContext(), model)
        binding.fragmentNewsRecycler.scheduleLayoutAnimation()



        binding.fragmentNewsSwiperefresh.setOnRefreshListener {
            model.loadBlogPosts()
        }

        model.isRefreshingPosts.observe(viewLifecycleOwner) {
            binding.fragmentNewsSwiperefresh.isRefreshing = it
        }

        model.blogPostsRead.observe(viewLifecycleOwner) {
            Log.d("BlogPostRead", "Registered read blog post")
            if(it.isNotEmpty()) {
                prefs.edit().putStringSet(PREFS_NEWS_POSTSREAD, model.blogPostsRead.value?.toSet() ?: emptySet<String>()).apply()
                binding.fragmentNewsRecycler.adapter?.notifyDataSetChanged()           // recycler view did not set the checked status of the first items correctly, that's why we refresh here. TODO: Find a better solution!
            }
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