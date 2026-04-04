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
    int getTotalVisitors() throws RemoteException;
    int getSiteVisitors(String siteId) throws RemoteException;
}
