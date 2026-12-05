package soa.lab.gateway_service.rest;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.netflix.loadbalancer.BaseLoadBalancer;
import com.netflix.loadbalancer.ServerStats;

import soa.lab.gateway_service.model.dto.ServerStatsDto;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
@RequestMapping("/ribbon")
public class LoadBalanceController {
    private final SpringClientFactory clientFactory;

    public LoadBalanceController(SpringClientFactory clientFactory){
        this.clientFactory = clientFactory;
    }

    @GetMapping("/{serviceId}")
    public List<ServerStatsDto> getMethodName(@PathVariable String serviceId) {
        BaseLoadBalancer lb = (BaseLoadBalancer) clientFactory.getLoadBalancer(serviceId);

        return lb.getAllServers().stream().map(s -> {
            ServerStats stats = lb.getLoadBalancerStats().getSingleServerStat(s);
            return  new ServerStatsDto(s.getHostPort(), stats.getTotalRequestsCount(), s.isAlive());
        }).collect(Collectors.toList());
    }

}
