package com.socsentinel.controller;

import com.socsentinel.dto.ApiResponse;
import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.endpoint.EndpointDetailResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.entity.enums.EndpointStatus;
import com.socsentinel.service.EndpointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/endpoints")
@PreAuthorize("hasAnyRole('SUPER_ADMIN', 'SOC_ANALYST_L1', 'SOC_ANALYST_L2', 'SOC_ANALYST_L3')")
@Tag(name = "Endpoints", description = "Monitored endpoints synchronized from Wazuh agents")
public class EndpointController {

    private final EndpointService endpointService;

    public EndpointController(EndpointService endpointService) {
        this.endpointService = endpointService;
    }

    @GetMapping
    @Operation(summary = "List monitored endpoints with alert counts")
    public ResponseEntity<ApiResponse<PageResponse<EndpointResponse>>> listEndpoints(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) EndpointStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "hostname") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = "asc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100), sort);
        return ResponseEntity.ok(ApiResponse.ok(endpointService.listEndpoints(search, status, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get endpoint details and recent associated alerts")
    public ResponseEntity<ApiResponse<EndpointDetailResponse>> getEndpoint(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(endpointService.getEndpointById(id)));
    }
}
