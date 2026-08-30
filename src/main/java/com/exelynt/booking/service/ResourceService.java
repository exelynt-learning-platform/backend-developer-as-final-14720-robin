package com.exelynt.booking.service;

import com.exelynt.booking.dto.ResourceRequest;
import com.exelynt.booking.dto.ResourceResponse;
import com.exelynt.booking.entity.Resource;
import com.exelynt.booking.exception.ResourceNotFoundException;
import com.exelynt.booking.repository.ResourceRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ResourceService {

    private final ResourceRepository resourceRepository;


    // ============================================================
    // CREATE RESOURCE
    // ============================================================

    public ResourceResponse createResource(
            ResourceRequest request
    ) {

        Resource resource = Resource.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .location(request.getLocation())
                .pricePerHour(request.getPricePerHour())
                .available(
                        request.getAvailable() == null
                                || request.getAvailable()
                )
                .build();

        Resource savedResource =
                resourceRepository.save(resource);

        return mapToResponse(savedResource);
    }


    // ============================================================
    // GET ALL RESOURCES
    // ============================================================

    @Transactional(readOnly = true)
    public Page<ResourceResponse> getAllResources(
            Pageable pageable
    ) {

        return resourceRepository
                .findAll(pageable)
                .map(this::mapToResponse);
    }


    // ============================================================
    // GET RESOURCE BY ID
    // ============================================================

    @Transactional(readOnly = true)
    public ResourceResponse getResourceById(
            Long id
    ) {

        Resource resource =
                resourceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Resource not found with id: "
                                                + id
                                )
                        );

        return mapToResponse(resource);
    }


    // ============================================================
    // UPDATE RESOURCE
    // ============================================================

    public ResourceResponse updateResource(
            Long id,
            ResourceRequest request
    ) {

        Resource resource =
                resourceRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Resource not found with id: "
                                                + id
                                )
                        );

        resource.setName(
                request.getName()
        );

        resource.setDescription(
                request.getDescription()
        );

        resource.setType(
                request.getType()
        );

        resource.setLocation(
                request.getLocation()
        );

        resource.setPricePerHour(
                request.getPricePerHour()
        );

        if (request.getAvailable() != null) {

            resource.setAvailable(
                    request.getAvailable()
            );
        }

        Resource updatedResource =
                resourceRepository.save(resource);

        return mapToResponse(updatedResource);
    }


    // ============================================================
    // DELETE RESOURCE
    // ============================================================

    public void deleteResource(
            Long id
    ) {

        if (!resourceRepository.existsById(id)) {

            throw new ResourceNotFoundException(
                    "Resource not found with id: " + id
            );
        }

        resourceRepository.deleteById(id);
    }


    // ============================================================
    // ENTITY -> RESPONSE DTO
    // ============================================================

    private ResourceResponse mapToResponse(
            Resource resource
    ) {

        return ResourceResponse.builder()

                .id(resource.getId())

                .name(resource.getName())

                .description(resource.getDescription())

                .type(resource.getType())

                .location(resource.getLocation())

                .pricePerHour(
                        resource.getPricePerHour()
                )

                .available(
                        resource.isAvailable()
                )

                .createdAt(
                        resource.getCreatedAt()
                )

                .updatedAt(
                        resource.getUpdatedAt()
                )

                .build();
    }
}