package rmi;

import domain.VisitEvent;

import java.rmi.Remote;
import java.rmi.RemoteException;


/*

Reporting Service (RMI Interface)
This interface is the system contract that defines:
- What operations are allowed
- What data is exchanged
- How components communicate
All system components (server, client, logic) must follow this

 */

public interface ReportingService extends Remote {
    void recordVisit(VisitEvent event) throws RemoteException;
    int getTotalVisitors(String siteId) throws RemoteException;
}
