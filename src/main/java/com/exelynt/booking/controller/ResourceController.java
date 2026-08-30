package com.exelynt.booking.controller;

import com.exelynt.booking.dto.ResourceRequest;
import com.exelynt.booking.dto.ResourceResponse;
import com.exelynt.booking.service.ResourceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
@Tag(
        name = "Resources",
        description = "Resource management APIs"
)
public class ResourceController {

    private final ResourceService resourceService;


    // ============================================================
    // ADMIN - CREATE RESOURCE
    // ============================================================

    @PostMapping
    public ResponseEntity<ResourceResponse> createResource(

            @Valid
            @RequestBody
            ResourceRequest request

    ) {

        ResourceResponse response =
                resourceService.createResource(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ============================================================
    // USER + ADMIN - GET ALL RESOURCES
    // ============================================================

    @GetMapping
    public ResponseEntity<Page<ResourceResponse>> getAllResources(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction

    ) {

        Pageable pageable =
                createPageable(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(
                resourceService.getAllResources(
                        pageable
                )
        );
    }


    // ============================================================
    // USER + ADMIN - GET RESOURCE BY ID
    // ============================================================

    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponse> getResourceById(

            @PathVariable
            Long id

    ) {

        return ResponseEntity.ok(
                resourceService.getResourceById(id)
        );
    }


    // ============================================================
    // ADMIN - UPDATE RESOURCE
    // ============================================================

    @PutMapping("/{id}")
    public ResponseEntity<ResourceResponse> updateResource(

            @PathVariable
            Long id,

            @Valid
            @RequestBody
            ResourceRequest request

    ) {

        return ResponseEntity.ok(
                resourceService.updateResource(
                        id,
                        request
                )
        );
    }


    // ============================================================
    // ADMIN - DELETE RESOURCE
    // ============================================================

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(

            @PathVariable
            Long id

    ) {

        resourceService.deleteResource(id);

        return ResponseEntity
                .noContent()
                .build();
    }


    // ============================================================
    // CREATE PAGEABLE
    // ============================================================

    private Pageable createPageable(

            int page,

            int size,

            String sortBy,

            String direction

    ) {

        if (page < 0) {
            page = 0;
        }

        if (size < 1 || size > 100) {
            size = 10;
        }

        Sort.Direction sortDirection =
                direction.equalsIgnoreCase("asc")
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        return PageRequest.of(
                page,
                size,
                Sort.by(
                        sortDirection,
                        sortBy
                )
        );
    }
}