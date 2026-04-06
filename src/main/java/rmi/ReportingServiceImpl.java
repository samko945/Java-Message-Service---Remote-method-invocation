package rmi;

import domain.VisitEvent;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;

public class ReportingServiceImpl extends UnicastRemoteObject implements ReportingService {
    private int totalVisits = 0;
    private Map<String, Integer> regionVisits = new HashMap<>();
    private Map<String, Integer> siteVisits = new HashMap<>();
    private Map<String, Integer> ticketTypeVisits = new HashMap<>();
    private Map<String, Map<String, Integer>> regionTicketTypeVisits = new HashMap<>();
    private Map<String, Map<String, Integer>> siteTicketTypeVisits = new HashMap<>();

    public ReportingServiceImpl() throws RemoteException {
        super();
    }

    // The RMI runtime manages threads, and concurrent requests are handled safely by using the synchronized keyword
    public synchronized void recordVisit(VisitEvent event) throws RemoteException {
        String visitId = event.getVisitId();
        String siteId = event.getSiteId();
        String region = event.getRegion();
        String ticketType = event.getTicketType();

        totalVisits++;
        regionVisits.put(region, regionVisits.getOrDefault(region, 0) + 1);
        siteVisits.put(siteId, siteVisits.getOrDefault(siteId, 0) + 1);
        ticketTypeVisits.put(ticketType, ticketTypeVisits.getOrDefault(ticketType, 0) + 1);

        // Get the inner map of the corresponding region (or create it)
        Map<String, Integer> regionTicketMap = regionTicketTypeVisits.computeIfAbsent(region, k -> new HashMap<>());
        // Update the count of the TicketType (or create it)
        regionTicketMap.put(ticketType, regionTicketMap.getOrDefault(ticketType, 0) + 1);

        Map<String, Integer> siteTicketMap = siteTicketTypeVisits.computeIfAbsent(siteId, k -> new HashMap<>());
        siteTicketMap.put(ticketType, siteTicketMap.getOrDefault(ticketType, 0) + 1);

        // TODO update to include absolute count? + ticketType
        System.out.println("VisitId " + visitId + " recorded at siteId " + siteId + " in region " + region);
    }

    public synchronized int getTotalVisitors() throws RemoteException {
        return totalVisits;
    }

    public synchronized int getTotalVisitorsTicketType(String ticketType) throws RemoteException {
        return ticketTypeVisits.getOrDefault(ticketType, 0);
    }

    public synchronized int getRegionVisitors(String region) throws RemoteException {
        return regionVisits.getOrDefault(region, 0);
    }

    public synchronized int getRegionVisitorsTicketType(String region, String ticketType) {
        Map<String, Integer> regionTicketMap = regionTicketTypeVisits.get(region);
        if (regionTicketMap == null) return 0;
        return regionTicketMap.getOrDefault(ticketType, 0);
    }

    public synchronized int getSiteVisitors(String siteId) throws RemoteException {
        return siteVisits.getOrDefault(siteId, 0);
    }

    public synchronized int getSiteVisitorsTicketType(String siteId, String ticketType) throws RemoteException {
        Map<String, Integer> siteTicketMap = siteTicketTypeVisits.get(siteId);
        if (siteTicketMap == null) return 0;
        return siteTicketMap.getOrDefault(ticketType, 0);
    }
}