package jms;

import javax.jms.Connection;
import javax.jms.MessageProducer;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

// Sends a raw ticket scan to the site's queue.
// Visitor Client only needs to know about siteId and ticketType,
//   (does not know about regions, visit IDs, or the reporting server)
public class VisitorClient {

    public static void main(String[] args) throws Exception {
        String siteId = args[0];  // e.g S1
        String ticketType = args[1]; // ADULT, CHILD, FAMILY

        System.out.println("Connecting to ActiveMQ broker at tcp://127.0.0.1:61616...");
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("tcp://127.0.0.1:61616");
        Connection connection = factory.createConnection();
        connection.start();
        System.out.println("Connected to broker.");

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        // Point-to-point queue — addressed to this specific site only.
        // Each site has its own queue by siteId: SITE.S1, SITE.S2, etc
        Queue queue = session.createQueue("SITE." + siteId);

        MessageProducer producer = session.createProducer(queue);

        // Send a plain TextMessage with the ticket type.
        // The SiteServer will enrich this into a full VisitEvent (adds region, visitId, timestamp).
        TextMessage message = session.createTextMessage(ticketType);
        producer.send(message);

        System.out.println("Sent ticket scan: " + ticketType + " to SITE." + siteId);

        session.close();
        connection.close();
    }
}