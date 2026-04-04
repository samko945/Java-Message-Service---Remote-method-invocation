package rmi;

import domain.VisitEvent;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class VisitorClient {
    public static void main(String[] args) {
        String targetSiteId = args[0];
        try {
            Registry registry = LocateRegistry.getRegistry(1995);
            SiteService siteService = (SiteService) registry.lookup("SiteService" + targetSiteId);

            System.out.println("Client connected to Site " + targetSiteId);

            int timestamp = System.currentTimeMillis();
            siteService.recordVisit(new VisitEvent("00001", targetSiteId, timestamp));

        } catch (RemoteException | NotBoundException e) {
            System.out.println("Failed to connect to registry");
            e.printStackTrace();
        }
    }
}
