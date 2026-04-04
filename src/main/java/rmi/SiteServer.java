package rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class SiteServer {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    public static void main(String[] args) {
        String siteId = args[0];
        System.out.println("SiteServer-" + siteId + " started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            System.out.println("SiteServer-" + siteId + " connected to registry on " + registryHost + ":" + registryPort);
            ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");

            SiteService siteService = new SiteServiceImpl(siteId, reportingService);

            registry.rebind("SiteService" + siteId, siteService);

            System.out.println("SiteServer-" + siteId + " server running...");
        } catch (RemoteException e) {
            System.out.println("RMI error while starting Site Server: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in Site Server : " + e);
            e.printStackTrace();
        }
    }
}
