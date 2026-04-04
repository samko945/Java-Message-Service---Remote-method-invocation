package rmi;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class SiteServer {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    public static void main(String[] args) {
        try {
            String siteId = args[0];

            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");

            SiteService siteService = new SiteServiceImpl(siteId, reportingService);

            registry.rebind("SiteService" + siteId, siteService);

            System.out.println("Site " + siteId + " server running");
        } catch (RemoteException e) {
            System.out.println("RMI error while starting Site Server: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error in Site Server : " + e);
            e.printStackTrace();
        }
    }
}
