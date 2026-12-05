package itmo.soa.lab.adapter.synchronization;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import itmo.soa.lab.adapter.discovery.EurekaInstanceProvider;
import itmo.soa.lab.adapter.haproxy.HaproxyRuntimeClient;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class InstanceSynchronizer {

    private static final String PREFIX = "disc_";

    private final EurekaInstanceProvider instanceProvider;
    private final HaproxyRuntimeClient haproxy;

    public InstanceSynchronizer(
            EurekaInstanceProvider instanceProvider,
            HaproxyRuntimeClient haproxy) {

        this.instanceProvider = instanceProvider;
        this.haproxy = haproxy;
    }

    @Scheduled(fixedDelayString = "${adapter.synchronization.interval:5000}")
    public void synchronize() {

        List<ServiceInstance> instances = instanceProvider.getDisciplineInstances();

        Map<String, ServiceInstance> desired = instances.stream()
                .collect(Collectors.toMap(
                        this::getServerName,
                        instance -> instance,
                        (first, second) -> first));

        Set<String> current = new HashSet<>(
                haproxy.getServerNames());

        // Добавляем новые экземпляры
        desired.forEach((name, instance) -> {

            if (!current.contains(name)) {

                haproxy.addServer(
                        name,
                        instance.getHost(),
                        instance.getPort());
            }
        });

        // Удаляем остановленные экземпляры
        current.stream()
                .filter(name -> name.startsWith(PREFIX))
                .filter(name -> !desired.containsKey(name))
                .forEach(haproxy::removeServer);
    }

    private String getServerName(ServiceInstance instance) {

        String host = instance.getHost()
                .replaceAll("[^a-zA-Z0-9_]", "_");

        return PREFIX + host + "_" + instance.getPort();
    }
}