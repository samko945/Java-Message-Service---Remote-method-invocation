package rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SiteService extends Remote {
    // Client records ticketType and sends to site server to enrich and create VisitEvent object to send to ReportingServer
    void recordVisit(String ticketType, long timestampClient) throws RemoteException;
}
