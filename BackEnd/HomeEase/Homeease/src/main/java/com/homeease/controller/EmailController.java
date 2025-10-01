package com.homeease.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homeease.service.EmailService;

@RestController
@CrossOrigin
@RequestMapping("/api/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    // -------------------- SEND THANK YOU EMAIL --------------------
    @GetMapping("/send/{orderId}")
    public ResponseEntity<String> sendThankYouEmail(@PathVariable Integer orderId) {
        emailService.sendThankYouEmail(orderId);
        return ResponseEntity.ok("Thank you email sent successfully for order ID: " + orderId);
    }
}