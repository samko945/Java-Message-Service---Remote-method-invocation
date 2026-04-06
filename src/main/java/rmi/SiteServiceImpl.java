package rmi;

import domain.VisitEvent;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class SiteServiceImpl extends UnicastRemoteObject implements SiteService {
    private ReportingService reportingService; // stub object
    private String siteId;
    private String region;
    private int localVisitorCounter = 0;

    public SiteServiceImpl(String siteId, String region, ReportingService reportingService) throws RemoteException {
        super();
        this.siteId = siteId;
        this.region = region;
        this.reportingService = reportingService;
    }

    // recordVisit was made synchronized to prevent race condition when multiple visitor clients submitted events concurrently (multiple threads) to the same site server, ensuring unique locally generated visit identifiers
    public synchronized void recordVisit(String ticketType, long timestampClient) throws RemoteException {
        long timestampServer = System.currentTimeMillis();
        this.localVisitorCounter++;
        String compositeId = siteId + "-" + this.localVisitorCounter;
        reportingService.recordVisit(new VisitEvent(compositeId, ticketType, siteId, region, timestampClient, timestampServer));

        System.out.println("Event " + compositeId + " sent to reporting server.");
    }
}