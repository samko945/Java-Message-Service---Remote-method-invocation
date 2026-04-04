package domain;

import java.io.Serializable;

public class VisitEvent implements Serializable {
    private String visitId; // Composite id of siteId + the nth visit to the site.
    private String ticketType;  // CHILD, ADULT, FAMILY
    private String siteId;
    private long timestampClient;
    private long timestampServer;

    public VisitEvent(String visitId, String ticketType, String siteId, long timestampClient, long timestampServer) {
        this.visitId = visitId;
        this.ticketType = ticketType;
        this.siteId = siteId;
        this.timestampClient = timestampClient;
        this.timestampServer = timestampServer;
    }

    public String getVisitId() {
        return this.visitId;
    }

    public String getTicketType() {
        return this.ticketType;
    }

    public String getSiteId() {
        return this.siteId;
    }

    public long getTimestampClient() {
        return this.timestampClient;
    }

    public long getTimestampServer() {
        return this.timestampClient;
    }
}
