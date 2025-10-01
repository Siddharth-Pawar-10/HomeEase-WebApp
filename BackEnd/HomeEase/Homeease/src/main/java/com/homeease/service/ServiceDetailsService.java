package com.homeease.service;

import java.util.List;

import org.apache.catalina.mapper.Mapper;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.homeease.dto.ServiceDetailsDto;
import com.homeease.entity.ServiceProvider;
import com.homeease.entity.ServiceDetails;
import com.homeease.exception.ServiceException;
import com.homeease.repository.ServiceDetailsRepository;

@Service
public class ServiceDetailsService {
	@Autowired
	private ServiceDetailsRepository serviceDetailsRepository;
	
	@Autowired
	private ServiceProviderService serviceProviderService;
	 @Autowired
	    private ModelMapper modelMapper;
	 
	public void addServiceDetails(ServiceDetails serviceDetails) {
		serviceDetailsRepository.save(serviceDetails);
	}
	
	//chatgpt
	/*
	 * public void addServiceDetails(int providerId, ServicesDetails serviceDetails)
	 * { ServiceProvider serviceProvider =
	 * serviceProviderService.getProvider(providerId); if (serviceProvider == null)
	 * { throw new ServiceException("Service Provider not found"); }
	 * serviceDetails.setProvider(serviceProvider);
	 * serviceDetailsRepository.save(serviceDetails); }
	 */
	public void  ServiceDetails(int id , ServiceDetailsDto serviceDetailsDto) {
		serviceDetailsDto.setProviderOriginalId(id);
		
		ServiceDetails serviceDetails = modelMapper.map(serviceDetailsDto, ServiceDetails.class);
		serviceDetailsRepository.save(serviceDetails);
	}
	public ServiceDetails findById(int id) {
		return serviceDetailsRepository.findById(id).get();
	}
	
	public List<ServiceDetails> findByCity(String city) {
		return serviceDetailsRepository.findByCity(city);
	}
	public List<ServiceDetails> findByProviderId(int id){
		return serviceDetailsRepository.findByProviderOriginalId(id);
	}

	public void deleteById(int id) {
		serviceDetailsRepository.deleteById(id);
		
	}
	
}
