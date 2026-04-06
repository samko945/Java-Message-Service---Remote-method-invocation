package rmi;

import java.rmi.registry.Registry;
import java.rmi.registry.LocateRegistry;

public class AdminClient {
    private static String registryHost = "127.0.0.1";
    private static int registryPort = 1995;

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || "help".equals(args[0])) {
            printUsage();
            return;
        }

        try {
            System.out.println("Connecting to RMI registry at " + registryHost + ":" + registryPort + "...");
            Registry registry = LocateRegistry.getRegistry(registryHost, registryPort);
            System.out.println("Connected to RMI registry.");
            System.out.println("Looking up ReportingService...");
            ReportingService reportingService = (ReportingService) registry.lookup("ReportingService");
            System.out.println("Lookup successful. Connected to ReportingService.");

            String command = args[0];

            if ("total".equals(command)) {
                int total = reportingService.getTotalVisitors();
                System.out.println("Total Visitors: " + total);
            }

            else if ("site".equals(command)) {
                if (args.length < 2) {
                    System.out.println("Usage: site <siteId>");
                    return;
                }
                String siteId = args[1];
                int count = reportingService.getSiteVisitors(siteId);
                System.out.println("Site: " + siteId + ", Visitors: " + count);
            }

            else if ("region".equals(command)) {
                if (args.length < 2) {
                    System.out.println("Usage: region <region>");
                    return;
                }
                String region = args[1];
                int count = reportingService.getRegionVisitors(region);
                System.out.println("Region: " + region + ", Visitors: " + count);
            }

            else if ("ticket".equals(command)) {
                if (args.length < 2) {
                    System.out.println("Usage: ticket <ticketType>");
                    return;
                }
                String ticketType = args[1];
                int count = reportingService.getTotalVisitorsTicketType(ticketType);
                System.out.println("TicketType: " + ticketType + ", Visitors: " + count);
            }

            else if ("regionTicket".equals(command)) {
                if (args.length < 3) {
                    System.out.println("Usage: regionTicket <region> <ticketType>");
                    return;
                }
                String region = args[1];
                String ticketType = args[2];
                int count = reportingService.getRegionVisitorsTicketType(region, ticketType);
                System.out.println("Region: " + region + ", TicketType: " + ticketType + ", Visitors: " + count);
            }

            else if ("siteTicket".equals(command)) {
                if (args.length < 3) {
                    System.out.println("Usage: siteTicket <siteId> <ticketType>");
                    return;
                }
                String siteId = args[1];
                String ticketType = args[2];
                int count = reportingService.getSiteVisitorsTicketType(siteId, ticketType);
                System.out.println("Site: " + siteId + ", TicketType: " + ticketType + ", Visitors: " + count);
            }

            else {
                System.err.println("Unknown command.");
                printUsage();
            }

        } catch (Exception e) {
            System.err.println("Error communicating with ReportingServer: " + e);
            e.printStackTrace();
        }


    }

    private static void printUsage() {
        System.out.println("""
                Available Commands:
                  total
                  region <region>
                  site <siteId>
                  ticket <ticketType>
                  regionTicket <region> <ticketType>
                  siteTicket <siteId> <ticketType>
                """);
    }
}
