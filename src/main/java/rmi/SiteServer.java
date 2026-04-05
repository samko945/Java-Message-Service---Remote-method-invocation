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
            System.exit(1);
        }

        String siteId = args[1];
        System.out.println("SiteServer-" + siteId + " started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            System.out.println("SiteServer-" + siteId + " connected to registry on " + registryHost + ":" + registryPort);
            ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");

            SiteService siteService = new SiteServiceImpl(siteId, region, reportingService);

            registry.rebind("SiteService" + siteId, siteService);

            System.out.println("SiteServer-" + siteId + " server running...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (RemoteException e) {
            System.out.println("RMI error while starting Site Server: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in Site Server : " + e);
            e.printStackTrace();
        }
    }
}
