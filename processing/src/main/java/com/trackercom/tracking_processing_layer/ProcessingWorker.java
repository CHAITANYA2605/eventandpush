package com.trackercom.tracking_processing_layer;

import com.trackercom.tracking_processing_layer.Repo.*;
import com.trackercom.tracking_processing_layer.model.*;
import com.trackercom.tracking_processing_layer.service.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProcessingWorker {

    private static final Logger log = LoggerFactory.getLogger(ProcessingWorker.class);

    private final RawEventRepository rawRepo;
    private final ProcessedEventRepository processedRepo;
    private final EventProcessor eventProcessor;
    private final UserProfileService userProfileService;

    @Value("${processing.batch-size:500}")
    private int batchSize;


    @Value("${processing.poll-interval-ms:2000}")
    private long pollIntervalMs;

    @Scheduled(fixedDelayString = "${processing.poll-interval-ms:2000}")
    public void processBatch() {

        long start = System.currentTimeMillis();

        try {
            // 1. Fetch raw unprocessed events
            List<Input_Event> batch = rawRepo.findTop500ByProcessedFalse();
            if (batch.isEmpty()) {
                log.debug("No raw events to process.");
                return;
            }

            log.info("Processing {} raw events", batch.size());

            // 2. Convert raw → processed
            List<ProcessedEvent> processed = batch.stream()
                    .map(eventProcessor::enrich)
                    .collect(Collectors.toList());

            // 3. Bulk save processed events
            processedRepo.saveAll(processed);

            // 4. Update user profiles
            batch.forEach(userProfileService::upsertFromRawEvent);

            // 5. Mark raw events as processed
            batch.forEach(ev -> {
                ev.setProcessed(true);
                ev.setProcessedAt(Instant.now());
            });
            rawRepo.saveAll(batch);

            long duration = System.currentTimeMillis() - start;
            log.info("Processed {} events in {} ms", batch.size(), duration);

        } catch (Exception ex) {
            log.error("Error processing events: {}", ex.getMessage(), ex);
            // optional: add DLQ or retry logic later
        }
    }
}
