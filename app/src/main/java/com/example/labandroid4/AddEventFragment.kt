package com.example.labandroid4

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.ChipGroup
import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar

class AddEventFragment : Fragment() {

    private val viewModel: EventViewModel by activityViewModels()
    private val args: AddEventFragmentArgs by navArgs()

    private lateinit var tilTitle: TextInputLayout
    private lateinit var etTitle: TextInputEditText
    private lateinit var etDescription: TextInputEditText
    private lateinit var tilDate: TextInputLayout
    private lateinit var etDate: TextInputEditText
    private lateinit var tilTime: TextInputLayout
    private lateinit var etTime: TextInputEditText
    private lateinit var chipGroupCategory: ChipGroup
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_event, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tilTitle = view.findViewById(R.id.tilTitle)
        etTitle = view.findViewById(R.id.etTitle)
        etDescription = view.findViewById(R.id.etDescription)
        tilDate = view.findViewById(R.id.tilDate)
        etDate = view.findViewById(R.id.etDate)
        tilTime = view.findViewById(R.id.tilTime)
        etTime = view.findViewById(R.id.etTime)
        chipGroupCategory = view.findViewById(R.id.chipGroupCategory)
        btnSave = view.findViewById(R.id.btnSave)
        btnCancel = view.findViewById(R.id.btnCancel)

        if (args.preselectedDate.isNotEmpty()) {
            etDate.setText(args.preselectedDate)
        }
        view.findViewById<Chip>(R.id.chipWork).isChecked = true

        etDate.setOnClickListener { showDatePicker() }
        etTime.setOnClickListener { showTimePicker() }
        btnSave.setOnClickListener { saveEvent(view) }
        btnCancel.setOnClickListener { findNavController().popBackStack() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        val t = etDate.text.toString()
        if (t.isNotEmpty()) {
            try { val p = t.split("."); cal.set(p[2].toInt(), p[1].toInt()-1, p[0].toInt()) } catch (_: Exception) {}
        }
        DatePickerDialog(requireContext(), { _, y, m, d ->
            etDate.setText(String.format("%02d.%02d.%04d", d, m+1, y))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        val t = etTime.text.toString()
        if (t.isNotEmpty()) {
            try { val p = t.split(":"); cal.set(Calendar.HOUR_OF_DAY, p[0].toInt()); cal.set(Calendar.MINUTE, p[1].toInt()) } catch (_: Exception) {}
        }
        TimePickerDialog(requireContext(), { _, h, m ->
            etTime.setText(String.format("%02d:%02d", h, m))
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }

    private fun saveEvent(view: View) {
        val title = etTitle.text.toString().trim()
        val desc = etDescription.text.toString().trim()
        val date = etDate.text.toString().trim()
        val time = etTime.text.toString().trim()
        var err = false
        if (title.isEmpty()) { tilTitle.error = getString(R.string.fill_required_fields); err = true } else tilTitle.error = null
        if (date.isEmpty()) { tilDate.error = getString(R.string.select_date); err = true } else tilDate.error = null
        if (time.isEmpty()) { tilTime.error = getString(R.string.select_time); err = true } else tilTime.error = null
        if (err) return
        val cat = when (chipGroupCategory.checkedChipId) {
            R.id.chipWork -> "Work"; R.id.chipPersonal -> "Personal"
            R.id.chipHealth -> "Health"; R.id.chipEducation -> "Education"
            else -> "Other"
        }
        viewModel.addEvent(Event(title = title, description = desc, date = date, time = time, category = cat))
        Snackbar.make(view, R.string.event_saved, Snackbar.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }
}
