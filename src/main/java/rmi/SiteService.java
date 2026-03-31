package rmi;

import domain.VisitEvent;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface SiteService extends Remote {
    void recordVisit(VisitEvent event) throws RemoteException;
}
