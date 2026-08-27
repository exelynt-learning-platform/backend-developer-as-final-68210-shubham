package com.booking_api.service;

import com.booking_api.dto.ResourceRequest;
import com.booking_api.dto.ResourceResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResourceService {
    Page<ResourceResponse> getAllResources(Pageable pageable);
    ResourceResponse getResourceById(Long id);
    ResourceResponse createResource(ResourceRequest request);
    ResourceResponse updateResource(Long id, ResourceRequest request);
    void deleteResource(Long id);
}
