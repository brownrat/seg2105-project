package com.brownrat.eventplanner.service;

import java.util.List;

import com.brownrat.eventplanner.dao.EventDAO;
import com.brownrat.eventplanner.model.Event;

public class EventService {

    private final EventDAO eventDAO;
    private final ValidationService validator;

    public EventService() {
        this.eventDAO = new EventDAO();
        this.validator = new ValidationService();
    }

    /**
     * Creates a new event.
     *
     * @param event the event to create
     * @return the generated event ID
     * @throws ValidationException if the event is invalid
     */
    public int createEvent(Event event) throws ValidationException {

        validator.validate(event);

        return eventDAO.insert(event);
    }

    /**
     * Updates an existing event.
     *
     * @param event the updated event
     * @throws ValidationException if the event is invalid
     */
    public void updateEvent(Event event) throws ValidationException {

        validator.validate(event);

        eventDAO.update(event);
    }

    /**
     * Deletes an event.
     *
     * @param eventId the ID of the event
     */
    public void deleteEvent(int eventId) {

        eventDAO.delete(eventId);
    }

    /**
     * Returns the event with the given ID.
     *
     * @param eventId the event ID
     * @return the event, or null if not found
     */
    public Event getEvent(int eventId) {

        return eventDAO.findById(eventId);
    }

    /**
     * Returns all events in chronological order.
     *
     * @return list of events
     */
    public List<Event> getAllEvents() {

        return eventDAO.findAll();
    }

    /**
     * Searches events by name.
     *
     * @param searchText text to search for
     * @return matching events
     */
    public List<Event> searchEvents(String searchText) {

        return eventDAO.searchByName(searchText);
    }
}