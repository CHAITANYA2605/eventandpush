package com.trackercom.tracker_kafka_receiver.Batch;
import com.clickhouse.client.api.Client;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

@Configuration
public class ClickhouseConfig {

    @Value("${clickhouse.url:http://localhost:8123}")
    private String url;

    @Value("${clickhouse.database:default}")
    private String database;

    @Value("${clickhouse.username:default}")
    private String username;

    @Value("${clickhouse.password:abcd}")
    private String password;

    @Bean(destroyMethod = "close")
    public Client clickHouseClient() {
        return new Client.Builder()
                .addEndpoint(url)
                .setDefaultDatabase(database)
                .setUsername(username)
                .setPassword(password)
                .build();
    }
}
