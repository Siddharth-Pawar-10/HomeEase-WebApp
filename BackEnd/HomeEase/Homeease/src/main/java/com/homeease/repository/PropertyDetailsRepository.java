package com.homeease.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.homeease.entity.PropertyDetails;
import com.homeease.entity.PropertyOwner;

public interface PropertyDetailsRepository extends JpaRepository<PropertyDetails, Integer> {
     public List<PropertyDetails> findByOwnerOriginalId(int id);
     public List<PropertyDetails> findByAddress(String address);
     
//     public List<PropertyDetails> findByOwnefindrObject(PropertyOwner property);
}
