package com.trackercom.tracking_processing_layer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrackingProcessingLayerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrackingProcessingLayerApplication.class, args);
    }

}
