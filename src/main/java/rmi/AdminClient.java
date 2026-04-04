package rmi;

import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;

public class AdminClient {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    public static void main(String[] args) throws Exception {
        Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
        ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");

        String command = args[0];

        if (command.equals("total")) {
            int total = reportingService.getTotalVisitors();
            System.out.println("Total visits: " + total);
        }

        if (command.equals("site")) {
            String siteId = args[1];
            int count = reportingService.getSiteVisitors(siteId);
            System.out.println("Site " + siteId + " visitors: " + count);
        }
    }
}
