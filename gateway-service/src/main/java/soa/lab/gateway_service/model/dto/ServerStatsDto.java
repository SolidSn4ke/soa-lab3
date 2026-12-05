package soa.lab.gateway_service.model.dto;

public class ServerStatsDto {
    String host;

    Long totalRequests;

    Boolean isAlive;

    public ServerStatsDto(String host, Long totalRequests, Boolean isAlive) {
        this.host = host;
        this.totalRequests = totalRequests;
        this.isAlive = isAlive;
    }

    public String getHost() {
        return host;
    }

    public Long getTotalRequests() {
        return totalRequests;
    }

    public Boolean getIsAlive() {
        return isAlive;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public void setTotalRequests(Long totalRequests) {
        this.totalRequests = totalRequests;
    }

    public void setIsAlive(Boolean isAlive) {
        this.isAlive = isAlive;
    }

}
