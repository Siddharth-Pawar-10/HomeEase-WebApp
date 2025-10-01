package com.homeease.controller;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.mindrot.jbcrypt.BCrypt;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.FileCopyUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.homeease.dto.LoginStatus;
import com.homeease.dto.PropertyDetailsDto;
import com.homeease.dto.PropertySpecificDto;
import com.homeease.dto.RegistrationStatus;
import com.homeease.dto.Status;
import com.homeease.dto.UserInfo;
import com.homeease.entity.PropertyDetails;
import com.homeease.entity.PropertyOwner;
import com.homeease.exception.ServiceException;
import com.homeease.service.PropertyDetailsService;
import com.homeease.service.PropertyOwnerService;

@RestController
@CrossOrigin
public class PropertyOwnerController {

    @Autowired
    private PropertyOwnerService propertyOwnerService;

    @Autowired
    private PropertyDetailsService propertyDetailsService;

    @Autowired
    private ModelMapper modelMapper;

    // -------------------- OWNER REGISTRATION --------------------
    @PostMapping("/ownerregister")
    public RegistrationStatus register(@RequestBody PropertyOwner propertyOwner, Map map) {
        System.out.println("PassOwner: " + propertyOwner.getPassword());
        try {
            String hashedPassword = BCrypt.hashpw(propertyOwner.getPassword(), BCrypt.gensalt());
            propertyOwner.setPassword(hashedPassword);

            int id = propertyOwnerService.register(propertyOwner);

            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(true);
            status.setStatusMessage("Owner registered successfully");
            status.setId(id);

            return status;

        } catch (ServiceException e) {
            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }

    // -------------------- OWNER LOGIN --------------------
    @PostMapping("/owner-login")
    public LoginStatus login(@RequestBody Map<String, String> loginData) {
        try {
            String email = loginData.get("email");
            String password = loginData.get("password");

            PropertyOwner propertyOwner = propertyOwnerService.login(email, password);
            System.out.println(propertyOwner.getApprovalStatus());

            LoginStatus status = new LoginStatus();
            status.setId(propertyOwner.getId());
            status.setStatus(true);
            status.setStatusMessage("" + propertyOwner.getApprovalStatus() + "");

            return status;

        } catch (ServiceException e) {
            LoginStatus status = new LoginStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }

    // -------------------- PROPERTY DETAILS --------------------
    @GetMapping("/getdetailsbyid/{id}")
    public ResponseEntity<List<PropertyDetails>> getPropertyById(@PathVariable int id) {
        List<PropertyDetails> list = propertyDetailsService.findByOwnerId(id);
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @GetMapping("/getdetailsspecificbyid/{id}")
    public PropertySpecificDto getPropertySpecificById(@PathVariable int id) {
        PropertyDetails property = propertyDetailsService.findPropertyId(id);
        PropertyOwner owner = propertyDetailsService.findOwnerById(property.getOwnerOriginalId());

        PropertySpecificDto propertySpecificDto = modelMapper.map(property, PropertySpecificDto.class);
        propertySpecificDto.setEmail(owner.getEmail());
        propertySpecificDto.setName(owner.getName());
        propertySpecificDto.setPhoneNo(owner.getPhoneNo());

        return propertySpecificDto;
    }

    @GetMapping("/fetchImageById/{id}")
    public ResponseEntity<byte[]> getImageById(@PathVariable int id) {
        try {
            PropertyDetails propertyDetails = propertyDetailsService.getImageById(id);
            if (propertyDetails == null) {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }

            Path imagePath = Paths.get("c:/uploads/" + propertyDetails.getImage1());
            byte[] imageBytes = Files.readAllBytes(imagePath);

            return new ResponseEntity<>(imageBytes, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // -------------------- OWNER DATA --------------------
    @GetMapping("/ownerdata/{id}")
    public UserInfo getById(@PathVariable int id) {
        PropertyOwner owner = propertyOwnerService.getOwner(id);

        UserInfo realOwner = new UserInfo();
        realOwner.setId(owner.getId());
        realOwner.setEmail(owner.getEmail());
        realOwner.setName(owner.getName());
        realOwner.setCity(owner.getAddress());
        realOwner.setPhoneNo(owner.getPhoneNo());

        return realOwner;
    }

    // -------------------- ADD PROPERTY --------------------
    @PostMapping("/addProperty/{id}")
    public ResponseEntity<Status> addDetails(
        @PathVariable int id,
        @RequestParam("rentalType") String rentalType,
        @RequestParam("furnished") String furnished,
        @RequestParam("address") String address,
        @RequestParam("rent") long rent,
        @RequestParam(value = "image1", required = false) MultipartFile image1) {
        
        // Create DTO manually
        PropertyDetailsDto propertyDto = new PropertyDetailsDto();
        propertyDto.setRentalType(rentalType);
        propertyDto.setFurnished(furnished);
        propertyDto.setAddress(address);
        propertyDto.setRent(rent);
        propertyDto.setImage1(image1);
        
        try {
            propertyDetailsService.PropertyDetails(id, propertyDto);
            
            Status status = new Status();
            status.setStatus(true);
            status.setMessageIfAny("Property details added successfully");
            
            return new ResponseEntity<>(status, HttpStatus.OK);
            
        } catch (ServiceException e) {
            Status status = new Status();
            status.setStatus(false);
            status.setMessageIfAny(e.getMessage());
            
            return new ResponseEntity<>(status, HttpStatus.BAD_REQUEST);
        }
    }
    private void saveFile(MultipartFile file, String fileName) throws IOException {
        InputStream is = file.getInputStream();
        FileOutputStream os = new FileOutputStream("c:/uploads/" + fileName);
        FileCopyUtils.copy(is, os);
    }

    // -------------------- DELETE PROPERTY --------------------
    @DeleteMapping("/propertyDetails/{propertyDetailsId}/{ownerId}")
    public ResponseEntity<Status> deletePropertyDetails(@PathVariable int propertyDetailsId,
                                                        @PathVariable int ownerId) {
        try {
            propertyOwnerService.deletePropertyDetails(propertyDetailsId, ownerId);

            Status status = new Status();
            status.setStatus(true);
            status.setMessageIfAny("Details deleted successfully");

            return new ResponseEntity<>(status, HttpStatus.OK);

        } catch (ServiceException e) {
            Status status = new Status();
            status.setStatus(false);
            status.setMessageIfAny("Details do not exist!!!");

            return new ResponseEntity<>(status, HttpStatus.BAD_REQUEST);
        }
    }

    // -------------------- APPROVE OWNER --------------------
    @PostMapping("/{ownerId}/approve")
    public ResponseEntity<Status> approveOwner(@PathVariable int ownerId) {
        try {
            propertyOwnerService.approveOwner(ownerId);

            Status status = new Status();
            status.setStatus(true);
            status.setMessageIfAny("Owner approved successfully");

            return new ResponseEntity<>(status, HttpStatus.OK);

        } catch (ServiceException e) {
            Status status = new Status();
            status.setStatus(false);
            status.setMessageIfAny(e.getMessage());

            return new ResponseEntity<>(status, HttpStatus.BAD_REQUEST);
        }
    }
}