package com.internship.tool.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class VendorResponse {

    private final Long id;
    private final String name;
    private final String category;
    private final String status;
    private final Double rating;
    private final String contactEmail;
    private final Instant createdAt;
    private final Instant updatedAt;
}
