package edu.uoc.uocludoteca

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import edu.uoc.uocludoteca.databinding.GameItemListBinding
import edu.uoc.uocludoteca.viewmodel.CollectionUiState
import edu.uoc.uocludoteca.viewmodel.CollectionViewModel
import kotlinx.coroutines.launch

class GamesFragment : Fragment() {

    private var _binding: GameItemListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionViewModel by activityViewModels()

    var adapter: GamesRecyclerViewAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = GameItemListBinding.inflate(inflater, container, false)
        binding.list.layoutManager = LinearLayoutManager(context)

        adapter = GamesRecyclerViewAdapter(mutableListOf(), requireActivity())
        binding.list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is CollectionUiState.Loading -> binding.list.alpha = 0.3f
                        is CollectionUiState.Success -> {
                            binding.list.alpha = 1f
                            adapter?.updateGames(state.games)
                        }
                        is CollectionUiState.Error -> {
                            binding.list.alpha = 1f
                            Toast.makeText(context, state.message, Toast.LENGTH_LONG).show()
                        }
                    }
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
