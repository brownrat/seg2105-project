package com.brownrat.eventplanner.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.brownrat.eventplanner.model.Attendee;
import com.brownrat.eventplanner.model.Event;

public class EventDAO {

    public int insert(Event event) {

        try (Connection connection = SQLiteConnection.getConnection()) {
        	
        	connection.setAutoCommit(false);
        	
        	try {

	        	// insert the event
        		String insertEvent = """
        			    INSERT INTO events
        			    (name, event_date, start_time, end_time, location)
        			    VALUES (?, ?, ?, ?, ?)
        			    """;

        			PreparedStatement statement =
        			    connection.prepareStatement(insertEvent, Statement.RETURN_GENERATED_KEYS);

        			statement.setString(1, event.getName());
        			statement.setString(2, event.getDate().toString());
        			statement.setString(3, event.getStartTime().toString());
        			statement.setString(4, event.getEndTime().toString());
        			statement.setString(5, event.getLocation());

        			statement.executeUpdate();
		    	
		    	// retrieve the generated key
		    	ResultSet keys = statement.getGeneratedKeys();
		
		    	if (keys.next()) {
		    	    int id = keys.getInt(1);
		    	    event.setId(id);
		    	}
		    	
		    	// insert attendees
		    	for (Attendee attendee : event.getAttendees()) {
		            
		            String insertAttendee = """
		            	    INSERT INTO attendees
		            	    (event_id, name, email)
		            	    VALUES (?, ?, ?)
		            	    """;

		            	PreparedStatement statement1 =
		            	    connection.prepareStatement(insertAttendee, Statement.RETURN_GENERATED_KEYS);

		            	statement1.setInt(1, event.getId());
		            	statement1.setString(2, attendee.getName());
		            	statement1.setString(3, attendee.getEmail());

		            	statement1.executeUpdate();
		    	}
		    	
		    	connection.commit();
        	} catch (SQLException e) {
            	connection.rollback();

                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
        
    	return event.getId();
    }

    public void update(Event event) {
    	
    }

    public void delete(int eventId) {
    	
    }

    public Event findById(int eventId) {
    	return new Event(); //fix
    }

    //public List<Event> findAll() {
    //	
    //}

    //public List<Event> searchByName(String searchText);
}