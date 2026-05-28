package com.example.tripsense.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tripsense.databinding.FragmentUserHomeBinding
import com.example.tripsense.viewmodel.UserViewModel
import com.example.tripsense.viewmodel.UserViewModel.LocationStatus

class UserHomeFragment : Fragment() {

    private var _binding: FragmentUserHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by viewModels()
    private lateinit var adapter: LocationAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearch()
        setupObservers()

        binding.btnRefreshLocation.setOnClickListener {
            viewModel.detectLocationAndCheckAlerts()
        }

        viewModel.fetchLocations()
        // Automatically detect location and check for nearby outages
        viewModel.detectLocationAndCheckAlerts()
    }

    private fun setupRecyclerView() {
        adapter = LocationAdapter { location ->
            navigateToDetails(location.id, location.name)
        }
        binding.rvLocations.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLocations.adapter = adapter
    }

    private fun navigateToDetails(locationId: String, locationName: String) {
        val action = UserHomeFragmentDirections.actionUserHomeFragmentToOutageDetailsFragment(
            locationId,
            locationName
        )
        findNavController().navigate(action)
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.filterLocations(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupObservers() {
        viewModel.locations.observe(viewLifecycleOwner) { locations ->
            adapter.submitList(locations)
            binding.tvEmpty.visibility = if (locations.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.locationStatus.observe(viewLifecycleOwner) { status ->
            when (status) {
                is LocationStatus.Idle -> {
                    binding.locationProgressBar.visibility = View.GONE
                    binding.btnRefreshLocation.visibility = View.VISIBLE
                }
                is LocationStatus.Loading -> {
                    binding.locationProgressBar.visibility = View.VISIBLE
                    binding.btnRefreshLocation.visibility = View.GONE
                    binding.tvCurrentLocation.text = "📍 Fetching current location..."
                }
                is LocationStatus.Success -> {
                    binding.locationProgressBar.visibility = View.GONE
                    binding.btnRefreshLocation.visibility = View.VISIBLE
                    binding.tvCurrentLocation.text = "📍 Current Location: ${status.location}"
                    
                    // Update toolbar as well
                    val toolbar = (activity as? AppCompatActivity)?.supportActionBar
                    toolbar?.subtitle = "Current: ${status.location}"
                }
                is LocationStatus.Error -> {
                    binding.locationProgressBar.visibility = View.GONE
                    binding.btnRefreshLocation.visibility = View.VISIBLE
                    binding.tvCurrentLocation.text = "📍 ${status.message}"
                }
            }
        }

        viewModel.locationAlert.observe(viewLifecycleOwner) { outage ->
            if (outage != null) {
                binding.cardAlert.visibility = View.VISIBLE
                binding.tvAlertDetails.text = "Upcoming outage in ${outage.locationName} on ${outage.date} from ${outage.startTime}"
                binding.btnViewAlert.setOnClickListener {
                    navigateToDetails(outage.locationId, outage.locationName)
                    viewModel.clearAlert()
                }
            } else {
                binding.cardAlert.visibility = View.GONE
            }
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

    override fun onDestroyView() {
        super.onDestroyView()
        // Clear subtitle when leaving the screen
        (activity as? AppCompatActivity)?.supportActionBar?.subtitle = null
        _binding = null
    }
}