package rmi;

import domain.VisitEvent;

import java.rmi.Remote;
import java.rmi.RemoteException;


/*

Reporting Service (Interface)
This interface is the system contract that defines:
- What operations are allowed
- What data is exchanged
- How components communicate
All system components (server, client, logic) follow this

 */

public interface ReportingService extends Remote {
    void recordVisit(VisitEvent event) throws RemoteException;

    // Overall level
    int getTotalVisitors() throws RemoteException;
    int getTotalVisitorsTicketType(String ticketType) throws RemoteException;

    // Region level
    int getRegionVisitors(String region) throws RemoteException;
    int getRegionVisitorsTicketType(String region, String ticketType) throws RemoteException;

    // Site level
    int getSiteVisitors(String siteId) throws RemoteException;
    int getSiteVisitorsTicketType(String siteId, String ticketType) throws RemoteException;
}
