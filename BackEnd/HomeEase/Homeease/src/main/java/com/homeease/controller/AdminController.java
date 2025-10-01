package com.homeease.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homeease.dto.AdminResponse;
import com.homeease.entity.Admin;
import com.homeease.entity.Feedback;
import com.homeease.entity.PropertyOwner;
import com.homeease.entity.ServiceProvider;
import com.homeease.service.AdminService;
import com.homeease.service.EmailService;
import com.homeease.service.PropertyOwnerService;
import com.homeease.service.ServiceProviderService;

@RestController
@CrossOrigin
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PropertyOwnerService propertyOwnerService;

    @Autowired
    private ServiceProviderService serviceProviderService;

    // -------------------- ADMIN REGISTRATION --------------------
    @PostMapping("/register")
    public AdminResponse registerAdmin(@RequestBody Admin admin) {
        if (adminService.isAdminExists()) {
            return new AdminResponse("Admin already registered.");
        }
        adminService.registerAdmin(admin);
        return new AdminResponse("Admin registered successfully.");
    }

    // -------------------- ADMIN LOGIN --------------------
    @PostMapping("/login")
    public AdminResponse loginAdmin(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");

        if (adminService.validateAdminCredentials(email, password)) {
            AdminResponse adminRespone = new AdminResponse("Admin login successful!");
            adminRespone.setStatus(true);
            return adminRespone;
        } else {
            AdminResponse adminRespone = new AdminResponse("Invalid Credentials!");
            adminRespone.setStatus(false);
            return adminRespone;
        }
    }

    // -------------------- PROPERTY OWNER APPROVAL --------------------
    @GetMapping("/owners/pending")
    public List<PropertyOwner> pendingOwners() {
        return adminService.propertyOwnerForValidation();
    }

    @GetMapping("/owners/approve/{id}")
    public void approveOwner(@PathVariable int id) {
        PropertyOwner propertyOwner = adminService.validationApprovedForOwner(id);
        propertyOwnerService.approvalByHost(propertyOwner);
        emailService.sendEmailApproval(propertyOwner);
    }

    @GetMapping("/owners/reject/{id}")
    public void rejectOwner(@PathVariable int id) {
        PropertyOwner propertyOwner = adminService.validationRejectedForOwner(id);
        propertyOwnerService.rejectByHost(propertyOwner);
    }

    // -------------------- SERVICE PROVIDER APPROVAL --------------------
    @GetMapping("/providers/pending")
    public List<ServiceProvider> pendingProviders() {
        return adminService.providerForValidation();
    }

    @GetMapping("/providers/approve/{id}")
    public ResponseEntity<String> approveProvider(@PathVariable int id) {
        ServiceProvider serviceProvider = adminService.validationApprovedForProvider(id);
        serviceProviderService.approvalByHost(serviceProvider);
        emailService.sendEmailApprovalServiceProvider(serviceProvider);

        return ResponseEntity.ok("Profile has been approved by admin");
    }

    @GetMapping("/providers/reject/{id}")
    public ResponseEntity<String> rejectProvider(@PathVariable int id) {
        ServiceProvider serviceProvider = adminService.validationRejectedForProvider(id);
        serviceProviderService.rejectedByHost(serviceProvider);

        return ResponseEntity.ok("Your Profile has been rejected");
    }

    // -------------------- FEEDBACK --------------------
    @GetMapping("/feedback")
    public List<Feedback> getFeedbackDetails() {
        return adminService.getFeedbackDetails();
    }
}