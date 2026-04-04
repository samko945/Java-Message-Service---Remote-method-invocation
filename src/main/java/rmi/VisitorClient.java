package rmi;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Random;

public class VisitorClient {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;
    private static Random random = new Random();

    public static void main(String[] args) {
        String targetSiteId = args[0];
        int count = Integer.parseInt(args[1]);
        System.out.println("VisitorClient started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            System.out.println("SiteServer " + targetSiteId + " connected to registry on " + registryHost + ":" + registryPort);
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            SiteService siteService = (SiteService) registry.lookup("SiteService" + targetSiteId);

            System.out.println("Client connected to SiteServer-" + targetSiteId);

            for (int i = 0; i < count; i++) {
                long timestamp = System.currentTimeMillis();
                String ticketType = getRandomTicket();
                System.out.println("Sending event ticketType " + ticketType);
                siteService.recordVisit(ticketType, timestamp);
                Thread.sleep(700);
            }

        } catch (RemoteException | NotBoundException | InterruptedException e) {
            System.out.println("Failed to connect to registry");
            e.printStackTrace();
        }
    }

    private static String getRandomTicket() {
        String[] types = {"CHILD", "ADULT", "FAMILY"};
        return types[random.nextInt(types.length)];
    }
}