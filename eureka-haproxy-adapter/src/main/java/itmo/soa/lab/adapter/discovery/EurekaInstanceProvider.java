package itmo.soa.lab.adapter.discovery;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EurekaInstanceProvider {

    private final DiscoveryClient discoveryClient;

    public EurekaInstanceProvider(DiscoveryClient discoveryClient) {
        this.discoveryClient = discoveryClient;
    }

    public List<ServiceInstance> getDisciplineInstances() {
        return discoveryClient.getInstances("DISCIPLINE-SERVICE");
    }
}