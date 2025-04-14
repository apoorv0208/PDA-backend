package com.example.demo;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
class AuthController {

    @Autowired
    private AuthService authService;
    
    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody OtpRequest request) {
        try {
            boolean otpSent = authService.sendOtpIfAdminExists(request.getEmail());
            if (otpSent) {
                return ResponseEntity.ok(new MessageResponse("OTP sent to your email"));
            } else {
                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(new ErrorResponse("Email not authorized"));
            }
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("Error sending OTP: " + e.getMessage()));
        }
    }
    
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequest request) {
        try {
            LoginResponse response = authService.verifyOtp(request.getEmail(), request.getOtp());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Invalid OTP or OTP expired"));
        }
    }
    
    @PostMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            String token = authHeader.substring(7);
            boolean isValid = authService.validateToken(token);
            
            if (isValid) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

class MessageResponse {
    private String message;

    public MessageResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}

class ErrorResponse {
    private String message;

    public ErrorResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}

class OtpRequest {
    private String email;
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
}

class OtpVerificationRequest {
    private String email;
    private String otp;
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getOtp() {
        return otp;
    }
    
    public void setOtp(String otp) {
        this.otp = otp;
    }
}

class LoginResponse {
    private String token;
    private String username;
    
    public LoginResponse(String token, String username) {
        this.token = token;
        this.username = username;
    }
    
    // Getters and setters
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
}

@Entity
@Table(name = "admin_emails")
class AdminEmail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "emailid", unique = true, nullable = false)
    private String emailId;
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEmailId() {
        return emailId;
    }
    
    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }
}

@Repository
interface AdminEmailRepository extends JpaRepository<AdminEmail, Long> {
    boolean existsByEmailId(String emailId);
}

// We'll also need to store OTPs temporarily
@Entity
@Table(name = "otp_records")
class OtpRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false)
    private String otp;
    
    @Column(nullable = false)
    private LocalDateTime expiryTime;
    
    @Column(nullable = false)
    private boolean used;
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getOtp() {
        return otp;
    }
    
    public void setOtp(String otp) {
        this.otp = otp;
    }
    
    public LocalDateTime getExpiryTime() {
        return expiryTime;
    }
    
    public void setExpiryTime(LocalDateTime expiryTime) {
        this.expiryTime = expiryTime;
    }
    
    public boolean isUsed() {
        return used;
    }
    
    public void setUsed(boolean used) {
        this.used = used;
    }
}

@Repository
interface OtpRepository extends JpaRepository<OtpRecord, Long> {
    Optional<OtpRecord> findByEmailAndOtpAndUsedFalseAndExpiryTimeGreaterThan(
        String email, String otp, LocalDateTime now);
}

@Service
class AuthService {

    @Autowired
    private AdminEmailRepository adminEmailRepository;
    
    @Autowired
    private OtpRepository otpRepository;
    
    // Store active sessions
    @Autowired
    private SessionRepository sessionRepository;
    
    // Method to send OTP if email exists in admin_emails table
    public boolean sendOtpIfAdminExists(String email) throws Exception {
        // Check if email exists in admin_emails table
        if (!adminEmailRepository.existsByEmailId(email)) {
            return false;
        }
        
        // Generate 6-digit OTP
        String otp = generateOtp();
        
        // Save OTP to database with 5-minute expiry
        OtpRecord otpRecord = new OtpRecord();
        otpRecord.setEmail(email);
        otpRecord.setOtp(otp);
        otpRecord.setExpiryTime(LocalDateTime.now().plusMinutes(5));
        otpRecord.setUsed(false);
        otpRepository.save(otpRecord);
        
        // Send OTP email
        sendOtpEmail(email, otp);
        
        return true;
    }
    
    // Method to verify OTP
    public LoginResponse verifyOtp(String email, String otp) throws Exception {
        // Find valid OTP record
        Optional<OtpRecord> otpRecordOpt = otpRepository
            .findByEmailAndOtpAndUsedFalseAndExpiryTimeGreaterThan(
                email, otp, LocalDateTime.now());
        
        if (otpRecordOpt.isEmpty()) {
            throw new Exception("Invalid OTP or OTP expired");
        }
        
        // Mark OTP as used
        OtpRecord otpRecord = otpRecordOpt.get();
        otpRecord.setUsed(true);
        otpRepository.save(otpRecord);
        
        // Create new session
        String token = UUID.randomUUID().toString();
        
        AdminSession session = new AdminSession();
        session.setEmail(email);
        session.setToken(token);
        session.setCreatedAt(LocalDateTime.now());
        sessionRepository.save(session);
        
        return new LoginResponse(token, email);
    }
    
    // Method to validate token
    public boolean validateToken(String token) throws Exception {
        if (token == null || token.isEmpty()) {
            throw new Exception("Missing token");
        }
        
        Optional<AdminSession> sessionOptional = sessionRepository.findByToken(token);
        return sessionOptional.isPresent();
    }
    
    // Helper method to generate OTP
    private String generateOtp() {
        Random random = new Random();
        // Generate a number between 100000 and 999999
        int otpNumber = 100000 + random.nextInt(900000);
        return String.valueOf(otpNumber);
    }
    
    // Helper method to send OTP email
    private void sendOtpEmail(String toEmail, String otp) {
        String from = "techtitan705@gmail.com";
        String subject = "Your PDA Website Login OTP";
        String message = "Your One-Time Password (OTP) for Personnality Development Activities website login is: " + otp + 
                        "\n\nThis OTP is valid for 5 minutes. Do not share it with anyone.";
        
        // Reusing your existing email sending method
        Email emailService = new Email();
        emailService.sendEmail(message, subject, toEmail, from);
    }
}

@Entity
@Table(name = "admin_sessions")
class AdminSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String email;
    
    @Column(nullable = false, unique = true)
    private String token;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    // Getters and setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

@Repository
interface SessionRepository extends JpaRepository<AdminSession, Long> {
    Optional<AdminSession> findByToken(String token);
    Optional<AdminSession> findByEmail(String email);
}