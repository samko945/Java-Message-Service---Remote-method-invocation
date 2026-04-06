package rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

public class SiteServer {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    private static final List<String> VALID_REGIONS = List.of("LONDON", "SOUTH_EAST", "SOUTH_WEST", "MIDLANDS", "NORTH_EAST", "NORTH_WEST");

    public static void main(String[] args) {
        String region = args[0].toUpperCase();
        if (!VALID_REGIONS.contains(region)) {
            System.err.println("Invalid region: " + region);
            System.err.println("Valid regions are: " + VALID_REGIONS);
            return;
        }

        String siteId = args[1];
        System.out.println("SiteServer-" + siteId + " started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            System.out.println("Connecting to RMI registry at " + registryHost + ":" + registryPort + "...");
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            System.out.println("Connected to RMI registry.");
            System.out.println("Looking up ReportingService...");
            ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");
            System.out.println("Connected to ReportingService.");

            SiteService siteService = new SiteServiceImpl(siteId, region, reportingService);

            System.out.println("Binding SiteService-" + siteId + " to RMI registry...");
            registry.rebind("SiteService-" + siteId, siteService);
            System.out.println("SiteService-" + siteId + " successfully bound to registry.");

            System.out.println("SiteServer-" + siteId + " running...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (RemoteException e) {
            System.err.println("RMI error while starting SiteServer-" + siteId + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error in SiteServer-" + siteId + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
