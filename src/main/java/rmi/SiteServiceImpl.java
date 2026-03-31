package rmi;

import domain.VisitEvent;

import java.rmi.server.UnicastRemoteObject;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.RemoteException;

public class SiteServiceImpl extends UnicastRemoteObject implements SiteService {
    private ReportingService reportingService; // stub object
    private String siteId;

    public SiteServiceImpl(String siteId, String registryHost, int registryPort) throws RemoteException {
        super();
        this.siteId = siteId;

        try {
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            // Type cast

            this.reportingService = (ReportingService) registry.lookup("ReportingService");
        } catch (Exception e) {
            System.out.println("Exception thrown while server " + siteId + " looking up" + registryHost + ":" + registryPort);
        }

    }

    public void recordVisit(VisitEvent event) throws RemoteException {
        reportingService.recordVisit(event);
    }
}