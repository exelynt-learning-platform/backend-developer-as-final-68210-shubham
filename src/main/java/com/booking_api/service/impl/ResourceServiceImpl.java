package com.booking_api.service.impl;

import com.booking_api.dto.ResourceRequest;
import com.booking_api.dto.ResourceResponse;
import com.booking_api.entity.Resource;
import com.booking_api.exception.BadRequestException;
import com.booking_api.exception.ResourceNotFoundException;
import com.booking_api.repository.ReservationRepository;
import com.booking_api.repository.ResourceRepository;
import com.booking_api.service.ResourceService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResourceServiceImpl implements ResourceService {
    private final ResourceRepository resourceRepository;
    private final ReservationRepository reservationRepository;

    public ResourceServiceImpl(ResourceRepository resourceRepository, ReservationRepository reservationRepository) {
        this.resourceRepository = resourceRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResourceResponse> getAllResources(Pageable pageable) {
        return resourceRepository.findAll(pageable).map(this::mapResourceToResponse);
    }
    @Override
    @Transactional(readOnly = true)
    public ResourceResponse getResourceById(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));
        return mapResourceToResponse(resource);
    }
    @Override
    @Transactional
    public ResourceResponse createResource(ResourceRequest request) {
        Resource resource = Resource.builder()
                .name(request.getName())
                .type(request.getType())
                .description(request.getDescription())
                .available(request.getAvailable())
                .build();

        Resource savedResource = resourceRepository.save(resource);
        return mapResourceToResponse(savedResource);
    }
    @Override
    @Transactional
    public ResourceResponse updateResource(Long id, ResourceRequest request) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));

        resource.setName(request.getName());
        resource.setType(request.getType());
        resource.setDescription(request.getDescription());
        resource.setAvailable(request.getAvailable());

        Resource updatedResource = resourceRepository.save(resource);
        return mapResourceToResponse(updatedResource);
    }
    @Override
    @Transactional
    public void deleteResource(Long id) {
        Resource resource = resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found with id: " + id));

        if (reservationRepository.existsByResourceId(id)) {
            throw new BadRequestException("Cannot delete resource because it has existing reservations");
        }

        resourceRepository.delete(resource);
    }

    private ResourceResponse mapResourceToResponse(Resource resource) {
        return ResourceResponse.builder()
                .id(resource.getId())
                .name(resource.getName())
                .type(resource.getType())
                .description(resource.getDescription())
                .available(resource.getAvailable())
                .build();
    }
}
