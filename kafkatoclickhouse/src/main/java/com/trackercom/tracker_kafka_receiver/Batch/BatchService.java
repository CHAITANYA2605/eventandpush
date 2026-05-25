package com.trackercom.tracker_kafka_receiver.Batch;

import com.clickhouse.client.api.Client;
import com.clickhouse.client.api.insert.InsertResponse;
import com.clickhouse.data.ClickHouseFormat;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import javax.sql.DataSource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BatchService {

    private final Client client;
    private final ObjectMapper mapper = new ObjectMapper();

    public BatchService(Client client) {
        this.client = client;
    }

    @Scheduled(fixedRateString = "${batch.interval}")
    public void uploadBatch() {

        List<EventModel> batch = new ArrayList<>();
        MessageListener.QUEUE.drainTo(batch, 5_000);

        if (batch.isEmpty()) {
            return;
        }

        try {
            Map<String, List<EventModel>> batchesByDatabase = batch.stream()
                    .collect(Collectors.groupingBy(event -> cleanDatabase(event.getAnalyticsDatabase())));

            for (Map.Entry<String, List<EventModel>> entry : batchesByDatabase.entrySet()) {
                StringBuilder json = new StringBuilder(entry.getValue().size() * 256);
                for (EventModel event : entry.getValue()) {
                    json.append(mapper.writeValueAsString(event)).append('\n');
                }

                try (InputStream in =
                             new ByteArrayInputStream(json.toString().getBytes());
                     InsertResponse response =
                             client.insert(
                                     entry.getKey() + ".processed_events",
                                     in,
                                     ClickHouseFormat.JSONEachRow
                             ).get()) {

                    System.out.println("💾 Inserted " + entry.getValue().size() + " into " + entry.getKey());
                }
            }

        } catch (Exception ex) {
            // requeue on failure
            batch.forEach(MessageListener.QUEUE::offer);
            throw new RuntimeException(ex);
        }
    }

    private String cleanDatabase(String database) {
        if (database == null || database.isBlank()) {
            return "default";
        }
        if (!database.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("Invalid ClickHouse database: " + database);
        }
        return database;
    }
}
