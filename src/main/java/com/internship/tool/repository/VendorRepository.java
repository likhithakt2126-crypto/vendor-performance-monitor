package com.internship.tool.repository;

import com.internship.tool.entity.Vendor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<Vendor, Long> {

    Page<Vendor> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Vendor> findByStatus(String status, Pageable pageable);

    Page<Vendor> findByCategoryContainingIgnoreCase(String category, Pageable pageable);
}
