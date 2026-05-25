package com.trackercom.tracker_kafka_receiver.Batch;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Service
public class MessageListener {

    private final ObjectMapper mapper = new ObjectMapper();
    public static final BlockingQueue<EventModel> QUEUE =
            new LinkedBlockingQueue<>(50_000);

    @KafkaListener(topics = "processed_events", groupId = "clickhouse-consumer-group")
    public void read(String message) throws Exception {
        EventModel event = mapper.readValue(message, EventModel.class);
        QUEUE.add(event);
        System.out.println("📥 Received Event Buffered ID: " + event.getId());
    }
}
