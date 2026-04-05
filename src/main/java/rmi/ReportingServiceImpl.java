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

    public void recordVisit(VisitEvent event) throws RemoteException {
        String visitId = event.getVisitId();
        String siteId = event.getSiteId();
        String region = event.getRegion();
        siteVisits.put(
                siteId,
                siteVisits.getOrDefault(siteId, 0) + 1
        );
        System.out.println("VisitId " + visitId + " recorded at siteId " + siteId + " in region " + region);
    }

    public int getTotalVisitors() throws RemoteException {
        int total = 0;
        for (int count : siteVisits.values()) {
            total += count;
        }
        return total;
    }

    public int getSiteVisitors(String siteId) throws RemoteException {
        return siteVisits.getOrDefault(siteId, 0);
    }
}