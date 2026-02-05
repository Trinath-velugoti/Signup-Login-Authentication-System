     package com.example.project.Controller;

     import org.springframework.beans.factory.annotation.Autowired;
     import org.springframework.http.ResponseEntity;
     import org.springframework.security.crypto.password.PasswordEncoder;
     import org.springframework.transaction.annotation.Transactional;  
     import org.springframework.validation.annotation.Validated;  
     import org.springframework.web.bind.annotation.PostMapping;
     import org.springframework.web.bind.annotation.RequestBody;
     import org.springframework.web.bind.annotation.RestController;
     import jakarta.validation.Valid;  

     import com.example.project.Model.MyAppUser;
     import com.example.project.Model.MyAppUserRepository;
     import org.slf4j.Logger;
     import org.slf4j.LoggerFactory; 

     @RestController
     @Validated  
     public class RegisterController {

         private static final Logger logger = LoggerFactory.getLogger(RegisterController.class);  

         @Autowired
         private MyAppUserRepository myAppUserRepository;
         
         @Autowired
         private PasswordEncoder passwordEncoder;
         
         @PostMapping(value = "/signup", consumes = "application/json")
         @Transactional 
         public ResponseEntity<String> createUser(@Valid @RequestBody MyAppUser user) {  
             try {
                 
                 if (user.getUsername() == null || user.getEmail() == null || user.getPassword() == null) {
                     logger.error("Null fields in signup: {}", user);
                     return ResponseEntity.badRequest().body("Invalid data: Fields cannot be empty.");
                 }
                 
      
                 if (myAppUserRepository.findByUsername(user.getUsername()).isPresent() ||
                     myAppUserRepository.findByEmail(user.getEmail()).isPresent()) {  
                     logger.warn("Duplicate signup attempt: username={}, email={}", user.getUsername(), user.getEmail());
                     return ResponseEntity.badRequest().body("User already exists.");
                 }
                 
                 
                 user.setPassword(passwordEncoder.encode(user.getPassword()));
                 logger.info("Encrypting password for user: {}", user.getUsername());  
                
                 MyAppUser savedUser = myAppUserRepository.save(user);
                 logger.info("User saved successfully: ID={}, username={}", savedUser.getId(), savedUser.getUsername());  
                 
                 MyAppUser verified = myAppUserRepository.findById(savedUser.getId()).orElse(null);
                 if (verified != null) {
                     logger.info("Verified in DB: username={}, password_hash_length={}", verified.getUsername(), verified.getPassword().length());
                 } 
                 
                 return ResponseEntity.ok("Signup successful! User ID: " + savedUser.getId());
             } catch (Exception e) {
                 logger.error("Signup failed: {}", e.getMessage(), e);
                 return ResponseEntity.internalServerError().body("Signup failed: " + e.getMessage());
             }
         }
     }
     