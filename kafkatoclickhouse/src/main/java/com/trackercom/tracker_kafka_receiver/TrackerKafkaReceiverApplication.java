package com.trackercom.tracker_kafka_receiver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableScheduling
@SpringBootApplication
public class TrackerKafkaReceiverApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrackerKafkaReceiverApplication.class, args);
    }

}
