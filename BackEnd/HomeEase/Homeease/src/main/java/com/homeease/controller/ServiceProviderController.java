package com.homeease.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homeease.dto.LoginStatus;
import com.homeease.dto.ServiceDetailsDto;
import com.homeease.dto.ServiceProviderDTO;
import com.homeease.dto.Status;
import com.homeease.entity.ServiceProvider;
import com.homeease.entity.ServiceDetails;
import com.homeease.exception.ServiceException;
import com.homeease.repository.ServiceProviderRepository;
import com.homeease.service.ServiceDetailsService;
import com.homeease.service.ServiceProviderService;

@RestController
@CrossOrigin
public class ServiceProviderController {

    private static final Logger logger = LogManager.getLogger(ServiceProviderController.class);

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private ServiceProviderRepository serviceProviderRepository;

    @Autowired
    private ServiceDetailsService serviceDetailsService;

    @Autowired
    private ModelMapper modelMapper;

    // -------------------- REGISTER PROVIDER --------------------
    @PostMapping("/registerprovider")
    public ResponseEntity<String> registerServiceProvider(@RequestBody ServiceProviderDTO serviceProviderDTO) {
        try {
            System.out.println("phonenumber: " + serviceProviderDTO.getPhoneNumber());

            // Log registration attempt
            logger.info("Registration attempt for email: {}", serviceProviderDTO.getEmail());

            // Map DTO to entity
            ServiceProvider serviceProvider = modelMapper.map(serviceProviderDTO, ServiceProvider.class);

            // Register service provider
            int providerId = serviceProviderService.registerServiceProvider(serviceProvider);

            // Log success
            logger.info("Service provider registered with ID: {}", providerId);

            return ResponseEntity.status(HttpStatus.OK)
                                 .body("Service provider registered with ID: " + providerId);

        } catch (ServiceException e) {
            // Log failure
            logger.error("Registration failed for email: {}", serviceProviderDTO.getEmail(), e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    // -------------------- LOGIN PROVIDER --------------------
    @PostMapping("/loginprovider")
    public LoginStatus loginServiceProvider(@RequestBody ServiceProviderDTO serviceProviderDTO) {
        try {
            ServiceProvider serviceProvider = serviceProviderService.login(
                    serviceProviderDTO.getEmail(),
                    serviceProviderDTO.getPassword()
            );

            LoginStatus status = new LoginStatus();
            status.setId(serviceProvider.getId());
            status.setStatus(true);
            status.setStatusMessage("" + serviceProvider.getApprovalStatus() + "");

            return status;

        } catch (ServiceException e) {
            LoginStatus status = new LoginStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }

    // -------------------- DELETE SERVICE --------------------
    @DeleteMapping("/deleteservicebyid/{id}")
    public void deleteService(@PathVariable int id) {
        serviceDetailsService.deleteById(id);
    }

    // -------------------- GET PROVIDER DATA --------------------
    @GetMapping("/serviceproviderdata/{id}")
    public ServiceProviderDTO getServiceProvider(@PathVariable int id) {
        return modelMapper.map(
                serviceProviderService.findByServiceProviderId(id),
                ServiceProviderDTO.class
        );
    }

    // -------------------- ADD SERVICE DETAILS --------------------
    @PostMapping("/addServiceDetails/{id}")
    public ResponseEntity<Status> addDetails(@PathVariable int id,
                                             @RequestBody ServiceDetailsDto serviceDetailsDto) {
        try {
            serviceDetailsService.ServiceDetails(id, serviceDetailsDto);

            Status status = new Status();
            status.setStatus(true);
            status.setMessageIfAny("Service details added successfully");

            return new ResponseEntity<>(status, HttpStatus.OK);

        } catch (ServiceException e) {
            Status status = new Status();
            status.setStatus(false);
            status.setMessageIfAny(e.getMessage());

            return new ResponseEntity<>(status, HttpStatus.BAD_REQUEST);
        }
    }

    // -------------------- GET SERVICE DETAILS --------------------
    @GetMapping("/getservicedetailsbyid/{id}")
    public ResponseEntity<List<ServiceDetails>> getServiceById(@PathVariable int id) {
        List<ServiceDetails> list = serviceDetailsService.findByProviderId(id);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/getservicedetailsbycity/{city}")
    public List<ServiceDetailsDto> getServiceByCity(@PathVariable String city) {
        List<ServiceDetails> list = serviceDetailsService.findByCity(city);

        return list.stream().map(serviceDetails -> {
            ServiceDetailsDto dto = modelMapper.map(serviceDetails, ServiceDetailsDto.class);

            ServiceProvider serviceProvider =
                    serviceProviderRepository.findById(serviceDetails.getProviderOriginalId()).orElse(null);

            if (serviceProvider != null) {
                dto.setName(serviceProvider.getName());
                dto.setEmail(serviceProvider.getEmail());
                dto.setPhoneNumber(serviceProvider.getPhoneNumber());
            }

            return dto;
        }).collect(Collectors.toList());
    }
}