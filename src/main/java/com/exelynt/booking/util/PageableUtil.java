package com.exelynt.booking.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageableUtil {

    private PageableUtil() {
        // Utility class
    }


    public static Pageable createPageable(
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


        if (sortBy == null
                || sortBy.isBlank()) {

            sortBy = "createdAt";
        }


        Sort.Direction sortDirection =
                "asc".equalsIgnoreCase(direction)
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