package com.kalavidara.balaga

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.kalavidara.balaga.databinding.FragmentBookingsListBinding

class ActiveBookingsFragment : Fragment() {
    private var _binding: FragmentBookingsListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = BookingListAdapter { booking ->
            // Navigate to detail
        }
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter
        
        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            val active = bookings.filter { it.status == "confirmed" || it.status == "pending" }
            adapter.submitList(active)
            binding.tvEmpty.visibility = if (active.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class PreviousBookingsFragment : Fragment() {
    private var _binding: FragmentBookingsListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = BookingListAdapter { booking -> }
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter
        
        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            val previous = bookings.filter { it.status == "completed" }
            adapter.submitList(previous)
            binding.tvEmpty.visibility = if (previous.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

class CancellationsFragment : Fragment() {
    private var _binding: FragmentBookingsListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ArtistViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookingsListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = BookingListAdapter { booking -> }
        binding.rvBookings.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBookings.adapter = adapter
        
        viewModel.bookings.observe(viewLifecycleOwner) { bookings ->
            val cancelled = bookings.filter { it.status == "cancelled" }
            adapter.submitList(cancelled)
            binding.tvEmpty.visibility = if (cancelled.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
