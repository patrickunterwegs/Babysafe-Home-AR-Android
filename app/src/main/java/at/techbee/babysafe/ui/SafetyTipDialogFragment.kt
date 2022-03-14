package at.techbee.babysafe.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import at.techbee.babysafe.R
import at.techbee.babysafe.data.SafetyTip
import at.techbee.babysafe.databinding.DialogSafetytipBinding
import com.squareup.picasso.Picasso


/**
 * A simple [Fragment] subclass as the second destination in the navigation.
 */
class SafetyTipDialogFragment(private val safetyTip: SafetyTip) : DialogFragment() {

    private var _binding: DialogSafetytipBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = DialogSafetytipBinding.inflate(inflater, container, false)
        binding.dialogSafetytipItemTitle.setText(safetyTip.title)
        binding.dialogSafetytipItemContent.setText(safetyTip.description)

        if(safetyTip.image == null)
            binding.dialogSafetytipItemFeatureImage.visibility = View.GONE
        else {
            Picasso.get()
                .load(safetyTip.image)
                .placeholder(R.drawable.ic_image)
                .error(R.drawable.ic_image_broken)
                .into(binding.dialogSafetytipItemFeatureImage)
            binding.dialogSafetytipItemFeatureImage.visibility = View.VISIBLE
        }



        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}