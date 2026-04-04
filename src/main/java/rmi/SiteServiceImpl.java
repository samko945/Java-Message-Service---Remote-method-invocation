package rmi;

import domain.VisitEvent;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class SiteServiceImpl extends UnicastRemoteObject implements SiteService {
    private ReportingService reportingService; // stub object
    private String siteId;
    private int localVisitorCounter = 0;

    public SiteServiceImpl(String siteId, ReportingService reportingService) throws RemoteException {
        super();
        this.siteId = siteId;
        this.reportingService = reportingService;
    }

    public void recordVisit(String ticketType, long timestampClient) throws RemoteException {
        long timestampServer = System.currentTimeMillis();
        this.localVisitorCounter++;
        String compositeId = siteId + "-" + this.localVisitorCounter;
        reportingService.recordVisit(new VisitEvent(compositeId, ticketType, siteId, timestampClient, timestampServer));

        System.out.println("Event " + compositeId + " sent to reporting server.");
    }
}