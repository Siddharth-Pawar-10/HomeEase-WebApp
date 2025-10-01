package com.homeease.controller;

import java.util.List;
import java.util.Map;

import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.homeease.dto.LoginStatus;
import com.homeease.dto.PropertyDetailsDto;
import com.homeease.dto.RegistrationStatus;
import com.homeease.dto.UserInfo;
import com.homeease.entity.Feedback;
import com.homeease.entity.PropertyDetails;
import com.homeease.entity.User;
import com.homeease.exception.ServiceException;
import com.homeease.service.PropertyDetailsService;
import com.homeease.service.UserService;

@RestController
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PropertyDetailsService propertyDetailsService;

    // -------------------- USER REGISTRATION --------------------
    @PostMapping("/register")
    public RegistrationStatus register(@RequestBody User user) {
        try {
            String hashedPassword = BCrypt.hashpw(user.getPassword(), BCrypt.gensalt());
            user.setPassword(hashedPassword);

            int id = userService.register(user);

            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(true);
            status.setStatusMessage("User registered successfully");
            status.setId(id);

            return status;

        } catch (ServiceException e) {
            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }

    // -------------------- USER LOGIN --------------------
    @PostMapping("/login")
    public LoginStatus login(@RequestBody Map<String, String> loginData) {
        try {
            String email = loginData.get("email");
            String password = loginData.get("password");

            User user = userService.login(email, password);

            LoginStatus status = new LoginStatus();
            status.setId(user.getId());
            status.setStatus(true);
            status.setStatusMessage("Login successful");

            return status;

        } catch (ServiceException e) {
            LoginStatus status = new LoginStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }

    // -------------------- USER PROFILE --------------------
    @GetMapping("/userdetails/{id}")
    public UserInfo userinfo(@PathVariable int id) {
        User user = userService.userInfo(id);
        UserInfo userinf = new UserInfo();
        BeanUtils.copyProperties(user, userinf);
        return userinf;
    }

    @PutMapping("/update")
    public String updateUser(@RequestParam int userId, @RequestBody User updatedUser) {
        try {
            userService.editProfile(userId, updatedUser);
            return "User updated successfully";
        } catch (ServiceException e) {
            return e.getMessage();
        }
    }

    @DeleteMapping("/delete")
    public String deleteUser(@RequestParam int userId) {
        try {
            userService.deleteProfile(userId);
            return "User deleted successfully";
        } catch (ServiceException e) {
            return e.getMessage();
        }
    }

    // -------------------- PROPERTY MANAGEMENT --------------------
    @GetMapping("/allProperties")
    public List<PropertyDetails> getAllProperties() {
        return propertyDetailsService.findAll();
    }

    @GetMapping("/getSearchProperty/{search}")
    public List<PropertyDetails> getSearchProperties(@PathVariable String search) {
        return propertyDetailsService.findSearchProperties(search);
    }

    // -------------------- FEEDBACK --------------------
    @PostMapping("/sendFeedbackData")
    public RegistrationStatus sendFeedbackData(@RequestBody Feedback feedback) {
        try {
            userService.sendFeedback(feedback);

            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(true);
            status.setStatusMessage("Feedback registered successfully");
            return status;

        } catch (ServiceException e) {
            RegistrationStatus status = new RegistrationStatus();
            status.setStatus(false);
            status.setStatusMessage(e.getMessage());
            return status;
        }
    }
}