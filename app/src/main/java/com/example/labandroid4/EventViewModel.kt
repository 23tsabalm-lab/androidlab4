package com.example.labandroid4

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class EventViewModel : ViewModel() {

    private val _events = MutableLiveData<MutableList<Event>>(mutableListOf())
    val events: LiveData<MutableList<Event>> = _events

    // Selected date on the calendar (format: dd.MM.yyyy)
    private val _selectedDate = MutableLiveData<String>("")
    val selectedDate: LiveData<String> = _selectedDate

    init {
        // Add some sample events
        val sampleEvents = mutableListOf(
            Event(
                id = 1,
                title = "Зустріч з командою",
                description = "Обговорення нового проєкту та розподіл завдань",
                date = "12.05.2026",
                time = "10:00",
                category = "Work"
            ),
            Event(
                id = 2,
                title = "Тренування",
                description = "Кардіо + силові вправи в залі",
                date = "12.05.2026",
                time = "18:00",
                category = "Health"
            ),
            Event(
                id = 3,
                title = "Лабораторна робота",
                description = "Здати лабораторну роботу №4 з Android",
                date = "13.05.2026",
                time = "09:00",
                category = "Education"
            ),
            Event(
                id = 4,
                title = "День народження друга",
                description = "Купити подарунок та привітати",
                date = "15.05.2026",
                time = "19:00",
                category = "Personal"
            ),
            Event(
                id = 5,
                title = "Візит до лікаря",
                description = "Плановий огляд",
                date = "16.05.2026",
                time = "11:30",
                category = "Health"
            )
        )
        _events.value = sampleEvents
    }

    fun addEvent(event: Event) {
        val currentList = _events.value ?: mutableListOf()
        currentList.add(event)
        _events.value = currentList
    }

    fun deleteEvent(event: Event) {
        val currentList = _events.value ?: mutableListOf()
        currentList.removeAll { it.id == event.id }
        _events.value = currentList
    }

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun getEventsForDate(date: String): List<Event> {
        return _events.value?.filter { it.date == date } ?: emptyList()
    }

    fun getDatesWithEvents(): Set<String> {
        return _events.value?.map { it.date }?.toSet() ?: emptySet()
    }
}
