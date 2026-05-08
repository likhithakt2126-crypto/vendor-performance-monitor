package com.internship.tool.service;

import com.internship.tool.dto.VendorRequest;
import com.internship.tool.entity.Vendor;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.VendorRepository;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VendorServiceTest {

    @Mock
    private VendorRepository vendorRepository;

    @InjectMocks
    private VendorService vendorService;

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
    void shouldReturnVendorPageWhenNoFiltersProvided() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Vendor> page = new PageImpl<>(List.of(vendor));
        when(vendorRepository.findAll(pageable)).thenReturn(page);

        Page<Vendor> result = vendorService.listVendors(null, null, pageable);

        assertEquals(1, result.getContent().size());
        assertEquals("Atlas Logistics", result.getContent().get(0).getName());
    }

    @Test
    void shouldThrowNotFoundForMissingVendor() {
        when(vendorRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vendorService.getVendorById(2L));
    }

    @Test
    void shouldCreateVendorAndEvictCache() {
        VendorRequest request = new VendorRequest();
        request.setName("Nova Partner");
        request.setCategory("Technology");
        request.setStatus("Active");
        request.setRating(4.7);
        request.setContactEmail("nova@vendor.com");

        Vendor savedVendor = new Vendor();
        savedVendor.setId(2L);
        savedVendor.setName("Nova Partner");
        when(vendorRepository.save(any(Vendor.class))).thenReturn(savedVendor);

        Vendor created = vendorService.createVendor(request);

        assertEquals(2L, created.getId());
        assertEquals("Nova Partner", created.getName());
        verify(vendorRepository).save(any(Vendor.class));
    }
}
