package com.example.labandroid4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar

class EventListFragment : Fragment() {

    private val viewModel: EventViewModel by activityViewModels()
    private val args: EventListFragmentArgs by navArgs()

    private lateinit var tvEventListHeader: TextView
    private lateinit var tvEventCount: TextView
    private lateinit var rvEvents: RecyclerView
    private lateinit var layoutEmpty: LinearLayout
    private lateinit var fabAddEvent: FloatingActionButton

    private lateinit var adapter: EventAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_event_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views
        tvEventListHeader = view.findViewById(R.id.tvEventListHeader)
        tvEventCount = view.findViewById(R.id.tvEventCount)
        rvEvents = view.findViewById(R.id.rvEvents)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)
        fabAddEvent = view.findViewById(R.id.fabAddEvent)

        // Setup adapter
        adapter = EventAdapter { event ->
            viewModel.deleteEvent(event)
            Snackbar.make(view, R.string.event_deleted, Snackbar.LENGTH_SHORT).show()
        }

        rvEvents.layoutManager = LinearLayoutManager(requireContext())
        rvEvents.adapter = adapter

        // FAB to add event
        fabAddEvent.setOnClickListener {
            val action = EventListFragmentDirections.actionEventListToAddEvent("")
            findNavController().navigate(action)
        }

        // Observe events
        viewModel.events.observe(viewLifecycleOwner) { events ->
            val selectedDate = args.selectedDate

            val displayEvents = if (selectedDate.isNotEmpty()) {
                tvEventListHeader.text = getString(R.string.events_for_date, selectedDate)
                events.filter { it.date == selectedDate }
            } else {
                tvEventListHeader.text = getString(R.string.event_list_header)
                events
            }

            // Sort by date and time
            val sortedEvents = displayEvents.sortedWith(compareBy({ it.date }, { it.time }))

            tvEventCount.text = getString(R.string.event_count, sortedEvents.size)

            if (sortedEvents.isEmpty()) {
                rvEvents.visibility = View.GONE
                layoutEmpty.visibility = View.VISIBLE
            } else {
                rvEvents.visibility = View.VISIBLE
                layoutEmpty.visibility = View.GONE
                adapter.submitList(sortedEvents.toList())
            }
        }
    }
}
