package com.internship.tool.service;

import com.internship.tool.entity.Role;
import com.internship.tool.entity.User;
import com.internship.tool.entity.Vendor;
import com.internship.tool.repository.UserRepository;
import com.internship.tool.repository.VendorRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataSeeder {

    private final UserRepository userRepository;
    private final VendorRepository vendorRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
            VendorRepository vendorRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.vendorRepository = vendorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void seed() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@vendor-monitor.local");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRole(Role.ROLE_ADMIN);

            User analyst = new User();
            analyst.setUsername("analyst");
            analyst.setEmail("analyst@vendor-monitor.local");
            analyst.setPassword(passwordEncoder.encode("Analyst@123"));
            analyst.setRole(Role.ROLE_USER);

            userRepository.saveAll(List.of(admin, analyst));
        }

        if (vendorRepository.count() == 0) {
            vendorRepository.saveAll(List.of(
                    createVendor("Atlas Logistics", "Logistics", "Active", 4.6, "atlas.support@vendor.com"),
                    createVendor("BrightSource", "Energy", "Active", 4.2, "contact@brightsource.com"),
                    createVendor("ClearSignal", "Telecom", "Active", 3.8, "ops@clearsignal.com"),
                    createVendor("Delta Procurement", "Supply", "At Risk", 3.1, "procurement@deltaproc.com"),
                    createVendor("Eagle Materials", "Construction", "Active", 4.9, "info@eaglematerials.com"),
                    createVendor("Fusion Foods", "Food Services", "Active", 4.1, "service@fusionfoods.com"),
                    createVendor("GreenWave", "Sustainability", "Review", 3.5, "support@greenwave.com"),
                    createVendor("Helix IT", "Technology", "Active", 4.4, "team@helixit.com"),
                    createVendor("Iris Security", "Security", "Active", 4.7, "security@irissecurity.com"),
                    createVendor("Juno Analytics", "Data", "Active", 4.3, "contact@junoanalytics.com"),
                    createVendor("Kinetic Services", "Maintenance", "Review", 3.9, "info@kineticservices.com"),
                    createVendor("Lumen Media", "Marketing", "Active", 4.0, "hello@lumenmedia.com"),
                    createVendor("Matrix Supply", "Hardware", "At Risk", 2.9, "support@matrixsupply.com"),
                    createVendor("Nimbus Works", "Cloud Services", "Active", 4.8, "team@nimbusworks.com"),
                    createVendor("Orion Health", "Healthcare", "Review", 3.7, "care@orionhealth.com"),
                    createVendor("Pioneer Components", "Manufacturing", "Active", 4.5, "sales@pioneercomponents.com"),
                    createVendor("Quantum Delivery", "Logistics", "Active", 4.0, "dispatch@quantumdelivery.com"),
                    createVendor("Radius Consulting", "Consulting", "Active", 4.4, "consult@radiusconsulting.com"),
                    createVendor("Summit Technologies", "Software", "Active", 4.6, "support@summittech.com"),
                    createVendor("Titan Infrastructure", "Construction", "At Risk", 3.2, "info@titaninfra.com"),
                    createVendor("Unity Services", "Facilities", "Review", 3.6, "contact@unityservices.com"),
                    createVendor("Vantage Analytics", "Data", "Active", 4.7, "analytics@vantage.com"),
                    createVendor("WavePoint", "Telecom", "Active", 4.2, "help@wavepoint.com"),
                    createVendor("Xceed Logistics", "Logistics", "Active", 4.1, "service@xceedlogistics.com"),
                    createVendor("Yield Systems", "Software", "Active", 4.3, "info@yieldsystems.com"),
                    createVendor("Zenith Energy", "Energy", "Review", 3.4, "support@zenithenergy.com"),
                    createVendor("Aurora Builders", "Construction", "Active", 4.8, "builders@aurora.com"),
                    createVendor("Beacon Labs", "Research", "Active", 4.5, "lab@beaconlabs.com"),
                    createVendor("Catalyst Retail", "Retail", "At Risk", 3.0, "sales@catalystretail.com")
            ));
        }
    }

    private Vendor createVendor(String name, String category, String status, double rating, String email) {
        Vendor vendor = new Vendor();
        vendor.setName(name);
        vendor.setCategory(category);
        vendor.setStatus(status);
        vendor.setRating(rating);
        vendor.setContactEmail(email);
        return vendor;
    }
}
