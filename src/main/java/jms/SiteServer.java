package jms;

import domain.VisitEvent;

import javax.jms.Connection;
import javax.jms.MessageConsumer;
import javax.jms.MessageProducer;
import javax.jms.ObjectMessage;
import javax.jms.Queue;
import javax.jms.Session;
import javax.jms.TextMessage;

import org.apache.activemq.ActiveMQConnectionFactory;

import java.util.UUID;

// Listens for raw ticket scans on its own queue, enriches them into a VisitEvent
// then forwards to QUEUE.VISITS for guaranteed delivery to ReportingServer
public class SiteServer {
    public static void main(String[] args) throws Exception {
        String siteId = args[0];
        String region = args[1].toUpperCase();

        System.out.println("SiteServer started | site=" + siteId + " | region=" + region);

        System.out.println("Connecting to ActiveMQ broker at tcp://127.0.0.1:61616...");
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory("tcp://127.0.0.1:61616");
        Connection connection = factory.createConnection();
        connection.start();
        System.out.println("Connected to broker.");

        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        Queue inbound = session.createQueue("SITE." + siteId);
        MessageConsumer consumer = session.createConsumer(inbound);
        System.out.println("Subscribed to inbound queue: SITE." + siteId);

        Queue outbound = session.createQueue("QUEUE.VISITS");
        MessageProducer producer = session.createProducer(outbound);
        System.out.println("Publishing enriched events to queue: QUEUE.VISITS");

        int seqNo = 0;

        System.out.println("Waiting for ticket scans on SITE." + siteId + "...");

        while (true) {
            // Block until a ticket scan arrives from JMSVisitorClient
            javax.jms.Message raw = consumer.receive();

            if (raw instanceof TextMessage) {
                String ticketType = ((TextMessage) raw).getText();

                // Enrich — add the data that only the site server knows
                seqNo++;
                String visitId = UUID.randomUUID().toString();
                long now = System.currentTimeMillis();
                VisitEvent event = new VisitEvent(visitId, ticketType, siteId, region, now, now);

                // Forward to QUEUE.VISITS — held by broker until JMSReportingServer reads it
                producer.send(session.createObjectMessage(event));

                System.out.println("Enriched and queued: #" + seqNo + " | ticket=" + ticketType + " | visitId=" + visitId);
            }
        }
    }
}
