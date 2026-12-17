package itmo.soa.lab.adapter.service.schedule;

import itmo.soa.lab.adapter.service.client.EurekaInstanceProvider;
import itmo.soa.lab.adapter.service.client.HaproxyRuntimeClient;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DisciplineInstanceSyncService {

    private final EurekaInstanceProvider instanceProvider;
    private final HaproxyRuntimeClient haproxy;

    @Scheduled(fixedRate = 5000)
    public void synchronize() {
        log.info("Fetching instances from eureka server...");
        Map<String, ServiceInstance> fetched = instanceProvider
            .getDisciplineInstances()
            .stream()
            .collect(
                Collectors.toMap(
                    instance ->
                        String.format(
                            "%s:%s",
                            instance.getHost(),
                            instance.getPort()
                        ),
                    instance -> instance
                )
            );

        Set<String> current = new HashSet<>(haproxy.getServerNames());
        log.info(
            String.format(
                "Fetched size: %d, Current size: %d",
                fetched.size(),
                current.size()
            )
        );

        fetched.forEach((name, instance) -> {
            if (!current.contains(name)) haproxy.addServer(
                name,
                instance.getHost(),
                instance.getPort()
            );
        });

        current
            .stream()
            .filter(name -> !fetched.containsKey(name))
            .forEach(haproxy::removeServer);
    }
}
