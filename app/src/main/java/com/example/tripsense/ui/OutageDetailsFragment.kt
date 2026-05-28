package com.example.tripsense.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tripsense.databinding.FragmentOutageDetailsBinding
import com.example.tripsense.viewmodel.UserViewModel
import java.util.*

class OutageDetailsFragment : Fragment() {

    private var _binding: FragmentOutageDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by viewModels()
    private val args: OutageDetailsFragmentArgs by navArgs()
    
    private lateinit var upcomingAdapter: OutageAdapter
    private lateinit var pastAdapter: OutageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOutageDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupObservers()
        setupDatePicker()

        viewModel.fetchOutages(args.locationId)
    }

    private fun setupRecyclerViews() {
        upcomingAdapter = OutageAdapter()
        binding.rvUpcoming.layoutManager = LinearLayoutManager(requireContext())
        binding.rvUpcoming.adapter = upcomingAdapter

        pastAdapter = OutageAdapter()
        binding.rvPast.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPast.adapter = pastAdapter
    }

    private fun setupObservers() {
        viewModel.upcomingOutages.observe(viewLifecycleOwner) { outages ->
            upcomingAdapter.submitList(outages)
            binding.tvNoUpcoming.visibility = if (outages.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.pastOutages.observe(viewLifecycleOwner) { outages ->
            pastAdapter.submitList(outages)
            binding.tvNoPast.visibility = if (outages.isEmpty()) View.GONE else View.VISIBLE // Wait, the header should stay, only text should hide
            binding.tvNoPast.visibility = if (outages.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }
    }

    private fun setupDatePicker() {
        val calendar = Calendar.getInstance()
        binding.btnFilterDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                val selectedDate = String.format(Locale.getDefault(), "%d-%d-%d", year, month + 1, day)
                filterByDate(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }
    }

    private fun filterByDate(date: String) {
        val currentUpcoming = viewModel.upcomingOutages.value ?: emptyList()
        val currentPast = viewModel.pastOutages.value ?: emptyList()
        
        upcomingAdapter.submitList(currentUpcoming.filter { it.date == date })
        pastAdapter.submitList(currentPast.filter { it.date == date })
        
        Toast.makeText(requireContext(), "Showing results for $date", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}