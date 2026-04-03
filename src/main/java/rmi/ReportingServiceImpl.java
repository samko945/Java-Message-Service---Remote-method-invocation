package rmi;

import domain.VisitEvent;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class ReportingServiceImpl extends UnicastRemoteObject implements ReportingService {

    public ReportingServiceImpl() throws RemoteException {
        super();
    }

    private Map<String, Integer> siteVisits = new HashMap<>();

    public void recordVisit(VisitEvent event) {
        String siteId = event.getSiteId();
        siteVisits.put(
                siteId,
                siteVisits.getOrDefault(siteId, 0) + 1
        );
        System.out.println("Visit recorded for site: " + siteId);
    }

    public int getTotalVisitors(String siteId) {
        return siteVisits.getOrDefault(siteVisits, 0);
    }
}