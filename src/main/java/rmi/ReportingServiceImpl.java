package rmi;

import domain.VisitEvent;

import java.util.HashMap;
import java.util.Map;

public class ReportingServiceImpl implements ReportingService {
    private Map<String, Integer> siteVisits = new HashMap<>();

    public void recordVisit(VisitEvent event) {
        siteVisits.put(
                event.siteId,
                siteVisits.getOrDefault(event.siteId, 0) + 1
        );
        System.out.println("Visit recorded for site: " + event.siteId);
    }

    public int getTotalVisitors(String siteId) {
        return siteVisits.getOrDefault(siteVisits, 0);
    }
}