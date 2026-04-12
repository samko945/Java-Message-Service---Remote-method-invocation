package jms;

import org.apache.activemq.broker.BrokerService;

// The central message broker — the JMS equivalent of the RMI registry.
// All other processes (SiteServer, ReportingServer) connect to this broker
// by its TCP address. It must be started first.
public class BrokerServer {
    public static void main(String[] args) throws Exception {
        BrokerService broker = new BrokerService();

        // Bind to a TCP port so any process on the network can connect by address.
        // This is what makes the system distributed — each component is a separate JVM.
        broker.addConnector("tcp://127.0.0.1:61616");

        // Persist messages to disk (KahaDB) messages survive even if the broker restarts
        // This means visit events queued in QUEUE.VISITS are never lost, even in a full outage
        broker.setPersistent(true);

        broker.start();
        System.out.println("JMS broker started on tcp://127.0.0.1:61616");

        // Keep the broker alive until manually stopped
        Thread.sleep(Long.MAX_VALUE);
    }
}