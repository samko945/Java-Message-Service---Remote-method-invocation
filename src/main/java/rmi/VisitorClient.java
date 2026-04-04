package rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class VisitorClient {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    public static void main(String[] args) {
        String targetSiteId = args[0];
        System.out.println("VisitorClient started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            System.out.println("SiteServer " + targetSiteId + " connected to registry on " + registryHost + ":" + registryPort);
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            SiteService siteService = (SiteService) registry.lookup("SiteService" + targetSiteId);

            System.out.println("Client connected to SiteServer-" + targetSiteId);

            long timestamp = System.currentTimeMillis();
            siteService.recordVisit("ADULT", timestamp);

        } catch (RemoteException | NotBoundException e) {
            System.out.println("Failed to connect to registry");
            e.printStackTrace();
        }
    }
}