package com.socsentinel.service.impl;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.alert.AlertSummaryResponse;
import com.socsentinel.dto.endpoint.EndpointDetailResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.entity.Endpoint;
import com.socsentinel.entity.SecurityAlert;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.exception.ResourceNotFoundException;
import com.socsentinel.mapper.SocMappers;
import com.socsentinel.repository.EndpointRepository;
import com.socsentinel.repository.SecurityAlertRepository;
import com.socsentinel.service.EndpointService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class EndpointServiceImpl implements EndpointService {

    private final EndpointRepository endpointRepository;
    private final SecurityAlertRepository alertRepository;

    public EndpointServiceImpl(EndpointRepository endpointRepository,
                               SecurityAlertRepository alertRepository) {
        this.endpointRepository = endpointRepository;
        this.alertRepository = alertRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EndpointResponse> listEndpoints(String search, EndpointStatus status, Pageable pageable) {
        Specification<Endpoint> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("hostname")), pattern),
                        cb.like(cb.lower(root.get("agentId")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("ipAddress"), "")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("operatingSystem"), "")), pattern)
                ));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<EndpointResponse> page = endpointRepository.findAll(spec, pageable)
                .map(ep -> SocMappers.toEndpointResponse(ep, alertRepository.countByEndpointId(ep.getId())));
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public EndpointDetailResponse getEndpointById(Long id) {
        Endpoint endpoint = endpointRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Endpoint not found with id: " + id));
        long count = alertRepository.countByEndpointId(endpoint.getId());

        Specification<SecurityAlert> alertSpec = (root, query, cb) ->
                cb.equal(root.get("endpoint").get("id"), endpoint.getId());
        List<AlertSummaryResponse> recentAlerts = alertRepository
                .findAll(alertSpec, PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "detectedAt")))
                .map(SocMappers::toAlertSummary)
                .getContent();

        return new EndpointDetailResponse(
                endpoint.getId(),
                endpoint.getAgentId(),
                endpoint.getHostname(),
                endpoint.getOperatingSystem(),
                endpoint.getOsVersion(),
                endpoint.getIpAddress(),
                endpoint.getStatus(),
                endpoint.isMonitoringEnabled(),
                endpoint.getLastKeepAlive(),
                endpoint.getDataSource(),
                count,
                recentAlerts,
                endpoint.getCreatedAt(),
                endpoint.getUpdatedAt()
        );
    }
}
