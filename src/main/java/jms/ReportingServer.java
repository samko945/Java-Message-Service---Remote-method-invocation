package jms;

import domain.VisitEvent;

import javax.jms.Connection;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.Topic;
import javax.jms.Message;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.activemq.ActiveMQConnectionFactory;

import java.io.File;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

// Reads VisitEvents from QUEUE.VISITS and aggregates events
// Publishes a stats snapshot to TOPIC.STATS every 10 seconds
public class ReportingServer {

    private static final File STATE_FILE = new File("reporting-state.json");
    private static final ObjectMapper mapper = new ObjectMapper();

    private int totalVisits = 0;
    private Map<String, Integer> siteVisits = new HashMap<>();
    private Map<String, Integer> regionVisits = new HashMap<>();
    private Map<String, Integer> ticketVisits = new HashMap<>();

    public static void main(String[] args) throws Exception {
        System.out.println("ReportingServer started.");
        new ReportingServer().run();
    }

    private void run() throws Exception {
        loadState();
        System.out.println("Connecting to ActiveMQ broker at tcp://127.0.0.1:61616...");
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("tcp://127.0.0.1:61616");
        factory.setTrustedPackages(Arrays.asList("domain"));

        Connection connection = factory.createConnection();
        connection.start();
        System.out.println("Connected to broker.");

        // CLIENT_ACKNOWLEDGE — broker only marks a message as delivered after acknowledge() is called
        // If this server crashes mid-processing, the broker redelivers the message on reconnect
        Session session = connection.createSession(false, Session.CLIENT_ACKNOWLEDGE);


        /* If this server goes offline, the broker holds any unacknowledged message for ~60 seconds
        before redelivering. This 60s countdown runs while the server is offline,
        so messages arrive immediately on restart if the server was down for more than 60 seconds.  */
        Queue visitsQueue = session.createQueue("QUEUE.VISITS");
        MessageConsumer consumer = session.createConsumer(visitsQueue);
        System.out.println("Subscribed to queue: QUEUE.VISITS");

        // use TOPIC.STATS to broadcast snapshot to all connected admin dashboards
        Topic statsTopic = session.createTopic("TOPIC.STATS");
        MessageProducer publisher = session.createProducer(statsTopic);
        System.out.println("Publishing snapshots to topic: TOPIC.STATS");

        // Publish a snapshot every 10 seconds regardless of visit activity
        new Timer().scheduleAtFixedRate(new TimerTask() {
            public void run() {
                try {
                    publisher.send(session.createTextMessage(buildSnapshot()));
                    System.out.println("Published periodic snapshot to TOPIC.STATS");
                } catch (Exception e) { e.printStackTrace(); }
            }
        }, 0, 10_000);

        System.out.println("Reading from QUEUE.VISITS - Publishing to TOPIC.STATS every 10s.");

        while (true) {
            Message message = consumer.receive();
            if (message instanceof ObjectMessage) {
                VisitEvent event = (VisitEvent) ((ObjectMessage) message).getObject();
                aggregate(event);
                saveState();
                message.acknowledge(); // confirm processing — broker removes message from queue
                // publisher.send(session.createTextMessage(buildSnapshot())); // push update immediately after a message is received
            }
        }
    }

    private void aggregate(VisitEvent event) {
        totalVisits++;
        String siteId = event.getSiteId();
        String region = event.getRegion();
        String ticketType = event.getTicketType();

        siteVisits.put(siteId, siteVisits.getOrDefault(siteId, 0) + 1);
        regionVisits.put(region, regionVisits.getOrDefault(region, 0) + 1);
        ticketVisits.put(ticketType, ticketVisits.getOrDefault(ticketType, 0) + 1);

        System.out.println("Aggregating... Visit #" + totalVisits + " | " + event.getVisitId()
                + " | site=" + siteId
                + " | region=" + region
                + " | ticket=" + ticketType);
    }

    private void loadState() {
        System.out.println("Looking for state file at: " + STATE_FILE.getAbsolutePath());
        if (!STATE_FILE.exists()) {
            System.out.println("No state file found. Starting new file for persistence.");
            return;
        }
        try {
            Map<String, Object> state = mapper.readValue(STATE_FILE, Map.class);
            totalVisits  = (int) state.get("totalVisits");
            siteVisits   = (Map<String, Integer>) state.get("siteVisits");
            regionVisits = (Map<String, Integer>) state.get("regionVisits");
            ticketVisits = (Map<String, Integer>) state.get("ticketVisits");
            System.out.println("Resuming from previous state — totalVisits=" + totalVisits);
        } catch (Exception e) {
            System.out.println("Could not load state file, starting fresh: " + e.getMessage());
        }
    }

    private void saveState() {
        try {
            Map<String, Object> state = new HashMap<>();
            state.put("totalVisits",  totalVisits);
            state.put("siteVisits",   siteVisits);
            state.put("regionVisits", regionVisits);
            state.put("ticketVisits", ticketVisits);
            mapper.writeValue(STATE_FILE, state);
        } catch (Exception e) {
            System.out.println("Could not save state: " + e.getMessage());
        }
    }

    private String buildSnapshot() {
        return "\n=== STATS SNAPSHOT ==="
                + "\n | total=" + totalVisits
                + "\n | sites=" + siteVisits
                + "\n | regions=" + regionVisits
                + "\n | tickets=" + ticketVisits;
    }
}