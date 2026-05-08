package com.internship.tool.controller;

import com.internship.tool.dto.VendorRequest;
import com.internship.tool.entity.Vendor;
import com.internship.tool.service.VendorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorControllerTest {

    @Mock
    private VendorService vendorService;

    @InjectMocks
    private VendorController vendorController;

    private Vendor vendor;

    @BeforeEach
    void setUp() {
        vendor = new Vendor();
        vendor.setId(1L);
        vendor.setName("Atlas Logistics");
        vendor.setCategory("Logistics");
        vendor.setStatus("Active");
        vendor.setRating(4.6);
        vendor.setContactEmail("atlas@vendor.com");
    }

    @Test
    void shouldReturnVendorPageOnGetAll() {
        Page<Vendor> page = new PageImpl<>(List.of(vendor));
        Pageable pageable = PageRequest.of(0, 10);
        when(vendorService.listVendors(null, null, pageable)).thenReturn(page);

        ResponseEntity<?> response = vendorController.getAllVendors(0, 10, null, null);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldReturnVendorById() {
        when(vendorService.getVendorById(1L)).thenReturn(vendor);

        ResponseEntity<?> response = vendorController.getVendorById(1L);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody());
    }

    @Test
    void shouldReturnCreatedResponseForCreateVendor() {
        VendorRequest request = new VendorRequest();
        request.setName("Nova Partner");
        request.setCategory("Technology");
        request.setStatus("Active");
        request.setRating(4.7);
        request.setContactEmail("nova@vendor.com");

        Vendor created = new Vendor();
        created.setId(2L);
        created.setName("Nova Partner");
        when(vendorService.createVendor(request)).thenReturn(created);

        ResponseEntity<?> response = vendorController.createVendor(request);

        assertEquals(201, response.getStatusCodeValue());
        assertEquals(true, ((com.internship.tool.dto.ApiResponse) response.getBody()).isSuccess());
    }
}
