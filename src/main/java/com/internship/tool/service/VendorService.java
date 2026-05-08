package com.internship.tool.service;

import com.internship.tool.dto.VendorRequest;
import com.internship.tool.entity.Vendor;
import com.internship.tool.exception.ResourceNotFoundException;
import com.internship.tool.repository.VendorRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class VendorService {

    private final VendorRepository vendorRepository;

    public VendorService(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    @Cacheable(value = "vendors", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + (#status != null ? #status : 'all') + '-' + (#search != null ? #search : 'all')")
    public Page<Vendor> listVendors(String status, String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return vendorRepository.findByNameContainingIgnoreCase(search, pageable);
        }
        if (status != null && !status.isBlank()) {
            return vendorRepository.findByStatus(status, pageable);
        }
        return vendorRepository.findAll(pageable);
    }

    @Cacheable(value = "vendor", key = "#id")
    public Vendor getVendorById(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor", id));
    }

    @CacheEvict(value = {"vendors", "vendor"}, allEntries = true)
    public Vendor createVendor(VendorRequest request) {
        Vendor vendor = new Vendor();
        vendor.setName(request.getName());
        vendor.setCategory(request.getCategory());
        vendor.setStatus(request.getStatus());
        vendor.setRating(request.getRating());
        vendor.setContactEmail(request.getContactEmail());
        return vendorRepository.save(vendor);
    }
}
