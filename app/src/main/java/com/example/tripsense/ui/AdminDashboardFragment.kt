package com.example.tripsense.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.tripsense.R
import com.example.tripsense.databinding.FragmentAdminDashboardBinding
import com.example.tripsense.viewmodel.AdminViewModel

class AdminDashboardFragment : Fragment() {

    private var _binding: FragmentAdminDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: OutageAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAdminDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()

        binding.btnAddLocation.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_addLocationFragment)
        }

        binding.btnAddOutage.setOnClickListener {
            findNavController().navigate(R.id.action_adminDashboardFragment_to_addOutageFragment)
        }

        viewModel.outages.observe(viewLifecycleOwner) { outages ->
            adapter.submitList(outages)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
            }
        }

        // Initialize mock data if needed and fetch outages
        viewModel.initializeData()
    }

    private fun setupRecyclerView() {
        adapter = OutageAdapter()
        binding.rvOutages.layoutManager = LinearLayoutManager(requireContext())
        binding.rvOutages.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}