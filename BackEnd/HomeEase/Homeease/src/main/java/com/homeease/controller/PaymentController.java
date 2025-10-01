package com.homeease.controller;

import com.homeease.entity.Payment;
import com.homeease.repository.PaymentRepository;
import com.homeease.util.Signature;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/api")
public class PaymentController {

    private static final String RAZORPAY_KEY = "key_secret";
    private static final String RAZORPAY_SECRET = "xNjqzwcBiVIwri31ADNIV6HE";

    @Autowired
    private PaymentRepository paymentRepository;

    // -------------------- GET ALL PAYMENTS --------------------
    @GetMapping("/payments")
    public List<Payment> getPayments() {
        return paymentRepository.findAll();
    }

    // -------------------- CREATE ORDER --------------------
    @PostMapping("/create_order")
    public String createOrder(@RequestBody Map<String, Object> data) throws RazorpayException {
        int amount = Integer.parseInt(data.get("amount").toString());

        RazorpayClient razorpayClient = new RazorpayClient(RAZORPAY_KEY, RAZORPAY_SECRET);

        JSONObject ob = new JSONObject();
        ob.put("amount", amount * 100); // amount in paise
        ob.put("currency", "INR");
        ob.put("receipt", "rec_1234");

        Order order = razorpayClient.Orders.create(ob);
        System.out.println(order);

        return order.toString();
    }

    // -------------------- VERIFY & SAVE PAYMENT --------------------
    @PostMapping("/payment")
    public ResponseEntity<?> createPayment(@RequestBody Payment payment) throws SignatureException {
        String generatedSignature = Signature.calculateRFC2104HMAC(
                payment.getRazorpayOrderId() + "|" + payment.getRazorpayPaymentId(),
                RAZORPAY_SECRET
        );

        if (payment.getRazorpaySignature().equals(generatedSignature)) {
            payment.setPaymentDateTime(LocalDateTime.now());
            return ResponseEntity.ok(paymentRepository.save(payment));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                             .body("Invalid Transaction, Signature not verified");
    }
}