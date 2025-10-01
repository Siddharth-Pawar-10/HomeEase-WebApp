package com.homeease.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homeease.entity.ServiceDetails;

public interface ServiceDetailsRepository extends JpaRepository<ServiceDetails, Integer> {
	public List<ServiceDetails> findByProviderOriginalId(int id);
	public List<ServiceDetails> findByCity(String city);
  
}
