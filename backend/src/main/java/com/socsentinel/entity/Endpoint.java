package com.socsentinel.entity;

import com.socsentinel.entity.enums.EndpointStatus;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "endpoints")
public class Endpoint extends BaseTimestampedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agent_id", nullable = false, unique = true, length = 64)
    private String agentId;

    @Column(name = "hostname", nullable = false, length = 128)
    private String hostname;

    @Column(name = "operating_system", length = 100)
    private String operatingSystem;

    @Column(name = "os_version", length = 100)
    private String osVersion;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private EndpointStatus status = EndpointStatus.UNKNOWN;

    @Column(name = "monitoring_enabled", nullable = false)
    private boolean monitoringEnabled = true;

    @Column(name = "last_keep_alive")
    private Instant lastKeepAlive;

    @Column(name = "data_source", nullable = false, length = 40)
    private String dataSource = "WAZUH";

    public Endpoint() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAgentId() {
        return agentId;
    }

    public void setAgentId(String agentId) {
        this.agentId = agentId;
    }

    public String getHostname() {
        return hostname;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public EndpointStatus getStatus() {
        return status;
    }

    public void setStatus(EndpointStatus status) {
        this.status = status;
    }

    public boolean isMonitoringEnabled() {
        return monitoringEnabled;
    }

    public void setMonitoringEnabled(boolean monitoringEnabled) {
        this.monitoringEnabled = monitoringEnabled;
    }

    public Instant getLastKeepAlive() {
        return lastKeepAlive;
    }

    public void setLastKeepAlive(Instant lastKeepAlive) {
        this.lastKeepAlive = lastKeepAlive;
    }

    public String getDataSource() {
        return dataSource;
    }

    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }
}
