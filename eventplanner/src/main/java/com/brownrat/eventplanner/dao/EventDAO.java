package com.brownrat.eventplanner.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.brownrat.eventplanner.model.Attendee;
import com.brownrat.eventplanner.model.Event;

public class EventDAO {
	
	// helper method
	private Set<Attendee> loadAttendees(Connection connection, int eventId)
	        throws SQLException {

	    Set<Attendee> attendees = new LinkedHashSet<>();

	    String sql = """
	        SELECT name, email
	        FROM attendees
	        WHERE event_id = ?
	        """;

	    try (PreparedStatement statement = connection.prepareStatement(sql)) {

	        statement.setInt(1, eventId);

	        try (ResultSet rs = statement.executeQuery()) {

	            while (rs.next()) {

	                attendees.add(new Attendee(
	                        rs.getString("name"),
	                        rs.getString("email")
	                ));
	            }
	        }
	    }

	    return attendees;
	}

	// insert event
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

    // update event
    public void update(Event event) {

        String updateEvent = """
            UPDATE events
            SET name = ?,
                event_date = ?,
                start_time = ?,
                end_time = ?,
                location = ?
            WHERE id = ?
            """;

        String deleteAttendees = """
            DELETE FROM attendees
            WHERE event_id = ?
            """;

        String insertAttendee = """
            INSERT INTO attendees
            (event_id, name, email)
            VALUES (?, ?, ?)
            """;

        try (Connection connection = SQLiteConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement statement =
                        connection.prepareStatement(updateEvent)) {

                    statement.setString(1, event.getName());
                    statement.setString(2, event.getDate().toString());
                    statement.setString(3, event.getStartTime().toString());
                    statement.setString(4, event.getEndTime().toString());
                    statement.setString(5, event.getLocation());
                    statement.setInt(6, event.getId());

                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(deleteAttendees)) {

                    statement.setInt(1, event.getId());
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                        connection.prepareStatement(insertAttendee)) {

                    for (Attendee attendee : event.getAttendees()) {

                        statement.setInt(1, event.getId());
                        statement.setString(2, attendee.getName());
                        statement.setString(3, attendee.getEmail());

                        statement.executeUpdate();
                    }
                }

                connection.commit();

            } catch (SQLException e) {

                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // delete an event
    public void delete(int eventId) {

        String sql = """
            DELETE FROM events
            WHERE id = ?
            """;

        try (Connection connection = SQLiteConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, eventId);

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // find an event by ID
    public Event findById(int eventId) {

        String sql = """
            SELECT *
            FROM events
            WHERE id = ?
            """;

        try (Connection connection = SQLiteConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setInt(1, eventId);

            try (ResultSet rs = statement.executeQuery()) {

                if (!rs.next()) {
                    return null;
                }

                Event event = new Event();

                event.setId(rs.getInt("id"));
                event.setName(rs.getString("name"));
                event.setDate(LocalDate.parse(rs.getString("event_date")));
                event.setStartTime(LocalTime.parse(rs.getString("start_time")));
                event.setEndTime(LocalTime.parse(rs.getString("end_time")));
                event.setLocation(rs.getString("location"));

                event.setAttendees(loadAttendees(connection, event.getId()));

                return event;
            }

        } catch (SQLException e) {

            e.printStackTrace();
            return null;
        }
    }

    // return events in chronological order
    public List<Event> findAll() {

        List<Event> events = new ArrayList<>();

        String sql = """
            SELECT *
            FROM events
            ORDER BY event_date, start_time
            """;

        try (Connection connection = SQLiteConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                Event event = new Event();

                event.setId(rs.getInt("id"));
                event.setName(rs.getString("name"));
                event.setDate(LocalDate.parse(rs.getString("event_date")));
                event.setStartTime(LocalTime.parse(rs.getString("start_time")));
                event.setEndTime(LocalTime.parse(rs.getString("end_time")));
                event.setLocation(rs.getString("location"));

                event.setAttendees(loadAttendees(connection, event.getId()));

                events.add(event);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }

    // search events by name
    public List<Event> searchByName(String searchText) {

        List<Event> events = new ArrayList<>();

        String sql = """
            SELECT *
            FROM events
            WHERE LOWER(name) LIKE LOWER(?)
            ORDER BY event_date, start_time
            """;

        try (Connection connection = SQLiteConnection.getConnection();
             PreparedStatement statement =
                    connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchText + "%");

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    Event event = new Event();

                    event.setId(rs.getInt("id"));
                    event.setName(rs.getString("name"));
                    event.setDate(LocalDate.parse(rs.getString("event_date")));
                    event.setStartTime(LocalTime.parse(rs.getString("start_time")));
                    event.setEndTime(LocalTime.parse(rs.getString("end_time")));
                    event.setLocation(rs.getString("location"));

                    event.setAttendees(loadAttendees(connection, event.getId()));

                    events.add(event);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return events;
    }
}