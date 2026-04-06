package rmi;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ReportingServer {
    private static int REGISTRY_PORT = 1995;

    public static void main(String[] args) {
        System.out.println("ReportingServer started.");
        String pid = java.lang.management.ManagementFactory.getRuntimeMXBean().getName();
        System.out.println("PID: " + pid);

        try {
            System.out.println("Starting RMI registry on port " + REGISTRY_PORT + "...");
            Registry registry = LocateRegistry.createRegistry(REGISTRY_PORT);
            System.out.println("RMI registry started successfully. ");

            ReportingService service = new ReportingServiceImpl();

            System.out.println("Binding ReportingService to RMI registry...");
            registry.rebind("ReportingService", service);
            System.out.println("ReportingService successfully bound to registry.");

            System.out.println("ReportingServer running...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (Exception e) {
            System.out.println("Reporting Server failed to register ReportingService: " + e);
        }
    }
}