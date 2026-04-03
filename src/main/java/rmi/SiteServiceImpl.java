package rmi;

import domain.VisitEvent;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.RemoteException;

public class SiteServiceImpl extends UnicastRemoteObject implements SiteService {
    private ReportingService reportingService; // stub object
    private String siteId;


    public SiteServiceImpl(String siteId, ReportingService reportingService) throws RemoteException {
        super();
        this.siteId = siteId;
        this.reportingService = reportingService;
    }

    public void recordVisit(VisitEvent event) throws RemoteException {
        reportingService.recordVisit(event);
        System.out.println("Forwarding event to Reporting Server... VisitorEvent recorded: " + event.getVisitorId() + ", at " + event.getTimestamp());
    }
}