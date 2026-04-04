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
        String visitId = event.getVisitId();
        String siteId = event.getSiteId();
        siteVisits.put(
                siteId,
                siteVisits.getOrDefault(siteId, 0) + 1
        );
        System.out.println("VisitId " + visitId + " recorded at siteId " + siteId);
    }

    public int getTotalVisitors(String siteId) {
        return siteVisits.getOrDefault(siteVisits, 0);
    }
}