package com.brownrat.eventplanner.service;

import java.time.LocalDate;

import com.brownrat.eventplanner.model.Attendee;
import com.brownrat.eventplanner.model.Event;

public class ValidationService {
	
	public void validate(Event event) throws ValidationException {

	    validateRequiredFields(event);

	    validateDate(event);

	    validateTimes(event);

	    validateName(event);

	    validateAttendees(event);

	    applyDefaultName(event);
	}
	
	private void validateRequiredFields(Event event)
	        throws ValidationException {

	    if (event.getDate() == null)
	        throw new ValidationException("Date is required.");

	    if (event.getStartTime() == null)
	        throw new ValidationException("Start time is required.");

	    if (event.getEndTime() == null)
	        throw new ValidationException("End time is required.");
	}

	
	private void validateDate(Event event)
	        throws ValidationException {

	    if (event.getDate().compareTo(LocalDate.now()) < 0)
	        throw new ValidationException("Date must not be in the past.");
	}
	
	private void validateTimes(Event event)
	        throws ValidationException {

		if (!event.getEndTime().isAfter(event.getStartTime())) {
		    throw new ValidationException(
		        "End time must be after start time."
		    );
		}
	}
	
	private void validateName(Event event)
			throws ValidationException {

		if (event.getName() != null && event.getName().length() > 100) {
		    throw new ValidationException(
		        "Name must not be longer than 100 characters."
		    );
		}
	}
	 
	private void validateAttendees(Event event)
			throws ValidationException {
		for (Attendee attendee : event.getAttendees()) {
			if (attendee.getName() == null || attendee.getName().isBlank()) {
			    throw new ValidationException(
			        "Attendees must have names."
			    );
			}
		}
	}
	
	private void applyDefaultName(Event event) {

	    if (event.getName() == null ||
	        event.getName().isBlank()) {

	        event.setName(
	            "Event at " + event.getStartTime()
	        );
	    }
	}

}
