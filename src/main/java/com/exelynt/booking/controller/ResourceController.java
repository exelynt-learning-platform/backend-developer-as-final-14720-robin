package com.exelynt.booking.controller;

import com.exelynt.booking.dto.ResourceRequest;
import com.exelynt.booking.dto.ResourceResponse;
import com.exelynt.booking.service.ResourceService;
import com.exelynt.booking.util.PageableUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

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

    @Operation(
            summary = "Create resource",
            description = "Create a new resource. ADMIN only."
    )
    @PostMapping
    public ResponseEntity<ResourceResponse> createResource(
            @Valid @RequestBody ResourceRequest request
    ) {

        ResourceResponse response =
                resourceService.createResource(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ============================================================
    // USER / ADMIN - GET ALL RESOURCES
    // ============================================================

    @Operation(
            summary = "Get all resources",
            description = "Get all resources with pagination and sorting."
    )
    @GetMapping
    public ResponseEntity<Page<ResourceResponse>> getAllResources(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "name")
            String sortBy,

            @RequestParam(defaultValue = "asc")
            String direction
    ) {

        Pageable pageable =
                PageableUtil.createPageable(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(
                resourceService.getAllResources(pageable)
        );
    }


    // ============================================================
    // USER / ADMIN - GET RESOURCE BY ID
    // ============================================================

    @Operation(
            summary = "Get resource by ID",
            description = "Get a resource using its ID."
    )
    @GetMapping("/{id}")
    public ResponseEntity<ResourceResponse> getResourceById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                resourceService.getResourceById(id)
        );
    }


    // ============================================================
    // ADMIN - UPDATE RESOURCE
    // ============================================================

    @Operation(
            summary = "Update resource",
            description = "Update an existing resource. ADMIN only."
    )
    @PutMapping("/{id}")
    public ResponseEntity<ResourceResponse> updateResource(

            @PathVariable Long id,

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

    @Operation(
            summary = "Delete resource",
            description = "Delete an existing resource. ADMIN only."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteResource(
            @PathVariable Long id
    ) {

        resourceService.deleteResource(id);

        return ResponseEntity
                .noContent()
                .build();
    }
}