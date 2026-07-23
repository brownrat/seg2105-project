package com.brownrat.eventplanner.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Event {

    private int id;

    private String name;

    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private String location;

    private List<Attendee> attendees = new ArrayList<>();

    public Event() {
    }

    // getters and setters
}