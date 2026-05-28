package com.example.tripsense.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.tripsense.databinding.FragmentAddOutageBinding
import com.example.tripsense.model.Location
import com.example.tripsense.model.Outage
import com.example.tripsense.viewmodel.AdminViewModel
import java.util.*

class AddOutageFragment : Fragment() {

    private var _binding: FragmentAddOutageBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AdminViewModel by viewModels()
    private var selectedLocation: Location? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddOutageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupPickers()
        setupObservers()

        binding.btnSave.setOnClickListener {
            saveOutage()
        }

        viewModel.fetchLocations()
    }

    private fun setupPickers() {
        val calendar = Calendar.getInstance()

        binding.etDate.setOnClickListener {
            DatePickerDialog(requireContext(), { _, year, month, day ->
                val dateStr = "$year-${month + 1}-$day"
                binding.etDate.setText(dateStr)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.etStartTime.setOnClickListener {
            TimePickerDialog(requireContext(), { _, hour, minute ->
                binding.etStartTime.setText(String.format("%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }

        binding.etEndTime.setOnClickListener {
            TimePickerDialog(requireContext(), { _, hour, minute ->
                binding.etEndTime.setText(String.format("%02d:%02d", hour, minute))
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show()
        }
    }

    private fun setupObservers() {
        viewModel.locations.observe(viewLifecycleOwner) { locations ->
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, locations)
            binding.actvLocation.setAdapter(adapter)
            binding.actvLocation.setOnItemClickListener { _, _, position, _ ->
                selectedLocation = locations[position]
            }
        }

        viewModel.operationSuccess.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
                findNavController().popBackStack()
            }
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !isLoading
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearMessages()
            }
        }
    }

    private fun saveOutage() {
        val loc = selectedLocation
        val date = binding.etDate.text.toString()
        val start = binding.etStartTime.text.toString()
        val end = binding.etEndTime.text.toString()
        val desc = binding.etDescription.text.toString()

        if (loc == null || date.isEmpty() || start.isEmpty() || end.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        val outage = Outage(
            locationId = loc.id,
            locationName = loc.name,
            date = date,
            startTime = start,
            endTime = end,
            description = desc
        )
        viewModel.addOutage(outage)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}