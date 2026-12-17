package itmo.soa.lab.adapter.service.client;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EurekaInstanceProvider {

    private final DiscoveryClient discoveryClient;

    public List<ServiceInstance> getDisciplineInstances() {
        return discoveryClient.getInstances("DISCIPLINE-SERVICE");
    }
}