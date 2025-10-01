package com.homeease.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import com.homeease.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}