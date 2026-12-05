package itmo.soa.lab.adapter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "adapter")
public record AdapterProperties(
        Haproxy haproxy,
        Synchronization synchronization) {
    public record Haproxy(
            String host,
            int port,
            String backend) {
    }

    public record Synchronization(
            long interval) {
    }
}