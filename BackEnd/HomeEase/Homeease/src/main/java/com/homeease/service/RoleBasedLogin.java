package com.homeease.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.homeease.repository.PropertyOwnerRepository;
import com.homeease.repository.UserRepository;

@Service
public class RoleBasedLogin {

	@Autowired
	private UserRepository userRepository;
	@Autowired
	private PropertyOwnerRepository propertyOwnerRepository;
	
	public int roleBaseLogin(String email) {
		
		return 0;
	}
}
