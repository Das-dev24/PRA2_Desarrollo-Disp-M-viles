package edu.uoc.uocludoteca

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import edu.uoc.uocludoteca.databinding.ChallengeItemListBinding
import kotlinx.coroutines.launch

class ChallengesFragment : Fragment() {

    private var _binding: ChallengeItemListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ChallengeItemListBinding.inflate(inflater, container, false)
        binding.list.layoutManager = LinearLayoutManager(context)

        val activity = requireActivity() as ChallengesActivity

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                activity.viewModel.challenges.collect { challenges ->
                    binding.list.adapter = ChallengesRecyclerViewAdapter(challenges, activity)
                }
            }
        }

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
