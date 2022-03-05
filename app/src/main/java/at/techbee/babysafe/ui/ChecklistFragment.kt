package at.techbee.babysafe.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import at.techbee.babysafe.data.BabyDanger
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

        binding.fragmentChecklistButtonUnlock.setOnClickListener {           // button unlocks all baby dangers
            BabyDanger.values().forEach {
                model.udpateDangerUnlocked(it)
            }
            //binding.fragmentChecklistRecycler.adapter?.notifyDataSetChanged()
            checklistItemAdapter.submitList(model.babyDangersUnlocked)
            binding.fragmentChecklistButtonUnlock.visibility = View.GONE
            binding.fragmentChecklistToptext.setText(R.string.checklist_all_unlocked)

        }
        return binding.root
    }

    override fun onResume() {
        super.onResume()
        model.loadDangersFromPrefs()
        checklistItemAdapter.submitList(model.babyDangersUnlocked)
        checklistItemAdapter.notifyDataSetChanged()

        // show UNLOCK button only if threshold is passed in if not all dangers are unlocked  // TODO: Define Threshold!
        when {
            model.babyDangersUnlocked.size.toFloat() / BabyDanger.values().size.toFloat() in 0.7F .. 0.99F -> {
                binding.fragmentChecklistButtonUnlock.visibility = View.VISIBLE
                binding.fragmentChecklistToptext.setText(R.string.checklist_unlock_info)
            }
            model.babyDangersUnlocked.size == BabyDanger.values().size && model.babyDangersBanned.size < BabyDanger.values().size -> {
                binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                binding.fragmentChecklistToptext.setText(R.string.checklist_all_unlocked)
            }
            model.babyDangersUnlocked.size == BabyDanger.values().size && model.babyDangersBanned.size == BabyDanger.values().size -> {
                binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                binding.fragmentChecklistToptext.setText(R.string.checklist_all_banned)
            }
            else -> {
                binding.fragmentChecklistButtonUnlock.visibility = View.GONE
                binding.fragmentChecklistToptext.setText(R.string.checklist_header)
            }
        }

        if(model.babyDangersUnlocked.isNullOrEmpty())
            binding.fragmentChecklistArrows.visibility = View.VISIBLE
        else
            binding.fragmentChecklistArrows.visibility = View.GONE

        model.updateNumNewDangersUnlocked(0)
        model.resetNumNewDangers.postValue(true)
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}