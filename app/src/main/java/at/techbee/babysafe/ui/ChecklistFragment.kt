package at.techbee.babysafe.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.R
import at.techbee.babysafe.databinding.FragmentChecklistBinding
import at.techbee.babysafe.model.BabysafeModel

/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class ChecklistFragment : Fragment() {

    private var _binding: FragmentChecklistBinding? = null
    private val model: BabysafeModel by activityViewModels()

    private lateinit var checklistItemAdapter: ChecklistItemAdapter

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentChecklistBinding.inflate(inflater, container, false)

        checklistItemAdapter = ChecklistItemAdapter(requireContext(), model)

        binding.fragmentChecklistRecycler.setHasFixedSize(false)
        binding.fragmentChecklistRecycler.adapter = checklistItemAdapter
        binding.fragmentChecklistRecycler.scheduleLayoutAnimation()
        checklistItemAdapter.submitList(model.babyDangers.value?.filter { it.isUnlocked })

        binding.fragmentChecklistButtonUnlock.setOnClickListener {           // button unlocks all baby dangers
            model.unlockAllBabyDangers()
        }

        model.babyDangers.observe(viewLifecycleOwner) { babyDangers ->
            checklistItemAdapter.submitList(babyDangers.filter { it.isUnlocked })

            binding.fragmentChecklistArrows.visibility = if(babyDangers.filter { it.isUnlocked }.size == 1) View.VISIBLE else View.GONE

            // show UNLOCK button only if threshold is passed in if not all dangers are unlocked  // TODO: Define Threshold!
            when {
                (model.unlockedProgress.value ?: 0f) in BabysafeModel.UNLOCK_ALL_THRESHOLD..0.99F -> {
                    binding.fragmentChecklistButtonUnlock.visibility = View.VISIBLE
                    binding.fragmentChecklistToptext.setText(R.string.checklist_unlock_info)
                }
                (model.unlockedProgress.value ?: 0f) == 1.0f && (model.bannedProgress.value ?: 0f) < 1.0f -> {
                    binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                    binding.fragmentChecklistToptext.setText(R.string.checklist_all_unlocked)
                }
                (model.unlockedProgress.value ?: 0f) == 1.0f && (model.bannedProgress.value ?: 0f) == 1.0f -> {
                    binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                    binding.fragmentChecklistToptext.setText(R.string.checklist_all_banned)
                }
                else -> {
                    binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                    binding.fragmentChecklistToptext.setText(R.string.checklist_header)
                }
            }
        }

        model.babyName.observe(viewLifecycleOwner) {
            checklistItemAdapter.notifyDataSetChanged()   // make sure the baby name gets updated!
        }

        return binding.root
    }

    override fun onResume() {
        super.onResume()
        model.loadFromPrefs()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}