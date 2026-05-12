package com.example.labandroid4

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CalendarFragment : Fragment() {

    private val viewModel: EventViewModel by activityViewModels()

    private lateinit var tvMonthYear: TextView
    private lateinit var gridDayHeaders: GridLayout
    private lateinit var gridCalendar: GridLayout
    private lateinit var btnPrevMonth: MaterialButton
    private lateinit var btnNextMonth: MaterialButton
    private lateinit var tvSelectedDateLabel: TextView
    private lateinit var rvDayEvents: RecyclerView
    private lateinit var tvNoEventsDay: TextView
    private lateinit var btnViewAllEvents: MaterialButton
    private lateinit var fabAddEvent: FloatingActionButton

    private lateinit var adapter: EventAdapter

    private val calendar = Calendar.getInstance()
    private var selectedDay: Int = -1

    private val monthNames = arrayOf(
        "Січень", "Лютий", "Березень", "Квітень", "Травень", "Червень",
        "Липень", "Серпень", "Вересень", "Жовтень", "Листопад", "Грудень"
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_calendar, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Find views
        tvMonthYear = view.findViewById(R.id.tvMonthYear)
        gridDayHeaders = view.findViewById(R.id.gridDayHeaders)
        gridCalendar = view.findViewById(R.id.gridCalendar)
        btnPrevMonth = view.findViewById(R.id.btnPrevMonth)
        btnNextMonth = view.findViewById(R.id.btnNextMonth)
        tvSelectedDateLabel = view.findViewById(R.id.tvSelectedDateLabel)
        rvDayEvents = view.findViewById(R.id.rvDayEvents)
        tvNoEventsDay = view.findViewById(R.id.tvNoEventsDay)
        btnViewAllEvents = view.findViewById(R.id.btnViewAllEvents)
        fabAddEvent = view.findViewById(R.id.fabAddEvent)

        // Setup RecyclerView for day events
        adapter = EventAdapter { event ->
            viewModel.deleteEvent(event)
            Snackbar.make(view, R.string.event_deleted, Snackbar.LENGTH_SHORT).show()
        }
        rvDayEvents.layoutManager = LinearLayoutManager(requireContext())
        rvDayEvents.adapter = adapter

        // Select today by default
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Setup day-of-week headers
        setupDayHeaders()

        // Build initial calendar
        updateCalendar()

        // Month navigation
        btnPrevMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, -1)
            selectedDay = -1
            updateCalendar()
        }

        btnNextMonth.setOnClickListener {
            calendar.add(Calendar.MONTH, 1)
            selectedDay = -1
            updateCalendar()
        }

        // View all events
        btnViewAllEvents.setOnClickListener {
            val action = CalendarFragmentDirections.actionCalendarToEventList("")
            findNavController().navigate(action)
        }

        // FAB: add event with preselected date
        fabAddEvent.setOnClickListener {
            val preDate = if (selectedDay > 0) {
                formatDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), selectedDay)
            } else {
                ""
            }
            val action = CalendarFragmentDirections.actionCalendarToAddEvent(preDate)
            findNavController().navigate(action)
        }

        // Observe events to refresh calendar and day list
        viewModel.events.observe(viewLifecycleOwner) {
            updateCalendar()
        }
    }

    private fun setupDayHeaders() {
        gridDayHeaders.removeAllViews()
        val dayNames = arrayOf(
            R.string.mon, R.string.tue, R.string.wed, R.string.thu,
            R.string.fri, R.string.sat, R.string.sun
        )
        for (i in dayNames.indices) {
            val tv = TextView(requireContext()).apply {
                text = getString(dayNames[i])
                val params = GridLayout.LayoutParams().apply {
                    columnSpec = GridLayout.spec(i, 1f)
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                }
                layoutParams = params
                gravity = android.view.Gravity.CENTER
                textSize = 12f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.light_text_secondary))
                setPadding(8, 8, 8, 8)
                setTypeface(typeface, android.graphics.Typeface.BOLD)
            }
            gridDayHeaders.addView(tv)
        }
    }

    private fun updateCalendar() {
        // Update month/year label
        val month = calendar.get(Calendar.MONTH)
        val year = calendar.get(Calendar.YEAR)
        tvMonthYear.text = "${monthNames[month]} $year"

        // Get dates with events
        val datesWithEvents = viewModel.getDatesWithEvents()

        // Get today info
        val today = Calendar.getInstance()
        val todayDay = today.get(Calendar.DAY_OF_MONTH)
        val todayMonth = today.get(Calendar.MONTH)
        val todayYear = today.get(Calendar.YEAR)
        val isCurrentMonth = (month == todayMonth && year == todayYear)

        // Calculate first day of month
        val tempCal = Calendar.getInstance()
        tempCal.set(year, month, 1)
        var firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - Calendar.MONDAY
        if (firstDayOfWeek < 0) firstDayOfWeek = 6 // Sunday wraps around

        val daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Build grid
        gridCalendar.removeAllViews()

        // Empty cells before first day
        for (i in 0 until firstDayOfWeek) {
            val tv = TextView(requireContext()).apply {
                text = ""
                val params = GridLayout.LayoutParams().apply {
                    columnSpec = GridLayout.spec(i % 7, 1f)
                    rowSpec = GridLayout.spec(0)
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                }
                layoutParams = params
                setPadding(8, 12, 8, 12)
            }
            gridCalendar.addView(tv)
        }

        // Day cells
        for (day in 1..daysInMonth) {
            val col = (firstDayOfWeek + day - 1) % 7
            val row = (firstDayOfWeek + day - 1) / 7

            val dateStr = formatDate(year, month, day)
            val hasEvents = datesWithEvents.contains(dateStr)
            val isToday = isCurrentMonth && day == todayDay
            val isSelected = day == selectedDay

            val tv = TextView(requireContext()).apply {
                text = day.toString()
                val params = GridLayout.LayoutParams().apply {
                    columnSpec = GridLayout.spec(col, 1f)
                    rowSpec = GridLayout.spec(row)
                    width = 0
                    height = ViewGroup.LayoutParams.WRAP_CONTENT
                }
                layoutParams = params
                gravity = android.view.Gravity.CENTER
                textSize = 14f
                setPadding(8, 12, 8, 12)

                // Style based on state
                when {
                    isSelected -> {
                        setBackgroundResource(R.drawable.bg_calendar_selected)
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                    }
                    isToday -> {
                        setBackgroundResource(R.drawable.bg_calendar_today)
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.light_primary))
                        setTypeface(typeface, android.graphics.Typeface.BOLD)
                    }
                    else -> {
                        background = null
                    }
                }

                // Add dot indicator for events
                if (hasEvents && !isSelected) {
                    setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
                    // Use a bold style to indicate events
                    setTypeface(typeface, android.graphics.Typeface.BOLD)
                    if (!isToday) {
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.light_primary))
                    }
                }

                setOnClickListener {
                    selectedDay = day
                    viewModel.setSelectedDate(dateStr)
                    updateCalendar()
                }
            }
            gridCalendar.addView(tv)
        }

        // Update selected date events
        updateDayEvents()
    }

    private fun updateDayEvents() {
        if (selectedDay > 0) {
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val dateStr = formatDate(year, month, selectedDay)
            val dayEvents = viewModel.getEventsForDate(dateStr)

            tvSelectedDateLabel.text = getString(R.string.events_for_date, dateStr)
            tvSelectedDateLabel.visibility = View.VISIBLE

            if (dayEvents.isEmpty()) {
                rvDayEvents.visibility = View.GONE
                tvNoEventsDay.visibility = View.VISIBLE
            } else {
                rvDayEvents.visibility = View.VISIBLE
                tvNoEventsDay.visibility = View.GONE
                adapter.submitList(dayEvents.toList())
            }
        } else {
            tvSelectedDateLabel.visibility = View.GONE
            rvDayEvents.visibility = View.GONE
            tvNoEventsDay.visibility = View.GONE
        }
    }

    private fun formatDate(year: Int, month: Int, day: Int): String {
        return String.format("%02d.%02d.%04d", day, month + 1, year)
    }
}
