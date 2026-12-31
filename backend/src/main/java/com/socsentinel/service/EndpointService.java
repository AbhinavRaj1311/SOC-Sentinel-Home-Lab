package com.socsentinel.service;

import com.socsentinel.dto.PageResponse;
import com.socsentinel.dto.endpoint.EndpointDetailResponse;
import com.socsentinel.dto.endpoint.EndpointResponse;
import com.socsentinel.entity.enums.EndpointStatus;
import org.springframework.data.domain.Pageable;

public interface EndpointService {

    PageResponse<EndpointResponse> listEndpoints(String search, EndpointStatus status, Pageable pageable);

    EndpointDetailResponse getEndpointById(Long id);
}
