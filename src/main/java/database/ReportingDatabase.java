package database;

import domain.VisitEvent;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ReportingDatabase {
    private Connection connection;

    public ReportingDatabase() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");

        Statement stmt = connection.createStatement();
        stmt.execute("""
            CREATE TABLE visit_events (
                visit_id TEXT,
                ticket_type TEXT,
                site_id TEXT,
                region TEXT,
                timestamp_client INTEGER,
                timestamp_server INTEGER
            )
        """);
    }

    public void insertVisitEvent(VisitEvent event) throws Exception {
        PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO visit_events (visit_id, ticket_type, site_id, region, timestamp_client, timestamp_server) VALUES (?, ?, ?, ?, ?, ?)"
        );
        ps.setString(1, event.getVisitId());
        ps.setString(2, event.getTicketType());
        ps.setString(3, event.getSiteId());
        ps.setString(4, event.getRegion());
        ps.setLong(5, event.getTimestampClient());
        ps.setLong(6, event.getTimestampServer());

        ps.executeUpdate();
    }

    public int getTotalVisits() throws Exception {
        Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM visit_events");
        return rs.getInt(1);
    }
}
