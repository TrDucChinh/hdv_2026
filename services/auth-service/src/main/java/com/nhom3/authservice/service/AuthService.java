package com.nhom3.authservice.service;

import com.nhom3.authservice.client.StudentClient;
import com.nhom3.authservice.dto.auth.request.LoginRequest;
import com.nhom3.notification.NotificationEvent;
import com.nhom3.authservice.dto.student.StudentResponse;
import com.nhom3.authservice.exception.AppException;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.nhom3.authservice.dto.auth.request.RegisterRequest;
import com.nhom3.authservice.dto.auth.response.LoginResponse;
import com.nhom3.authservice.dto.auth.response.RegisterResponse;
import com.nhom3.authservice.dto.student.StudentCreateRequest;
import com.nhom3.authservice.entity.User;
import com.nhom3.authservice.repository.UserRepository;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AuthService {

    @Value("${jwt.signerKey}")
    @NonFinal
    protected String SIGNER_KEY;

    UserRepository userRepository;
    PasswordEncoder passwordEncoder;
    StudentClient studentClient;

    KafkaTemplate<String, NotificationEvent> kafkaTemplate;


    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, StudentClient studentClient, KafkaTemplate<String, NotificationEvent> kafkaTemplate) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.studentClient = studentClient;
        this.kafkaTemplate = kafkaTemplate;
    }

    public LoginResponse login(LoginRequest request) {
        if(!userRepository.existsByUsername(request.getUsername())){
            throw new AppException("User not found");
        }
        User user = userRepository.findByUsername((request.getUsername()));
        if(!passwordEncoder.matches(request.getPassword(), user.getPassword())){
            throw new AppException("Password or username is incorrect");
        }
        return LoginResponse.builder()
            .id(user.getId())
            .accessToken(generateToken(user.getUsername(), 1000))
            .refreshToken(generateToken(user.getUsername(), 10000))
            .build();

    }

    public String findEmail(String username) {
        if(!userRepository.existsByUsername(username)){
            throw new AppException("User not found");
        }
        StudentResponse studentResponse = studentClient.getStudentByUserId(userRepository.findByUsername(username).getId());
        if(studentResponse == null){
            throw new AppException("Student not found");
        }
        return studentResponse.getEmail();
    }

    public RegisterResponse register(RegisterRequest request) {
        if(userRepository.existsByUsername(request.getUsername())){
            throw new AppException("User already exists");
        }
        User user = User.builder()
            .username(request.getUsername())
            .password(passwordEncoder.encode(request.getPassword()))
            .build();
        user = userRepository.save(user);
        StudentResponse studentResponse = studentClient.createStudent(StudentCreateRequest.builder()
                .userId(user.getId())
                .fullName(request.getFullName())
                .username(request.getUsername())
                .email(request.getEmail())
                .build());
        log.info("Student created: {}", studentResponse);

        // Send message to Kafka
        NotificationEvent notificationEvent = NotificationEvent.builder()
                .recipient(request.getEmail())
                .subject("Welcome to HDV")
                .message("Hello " + request.getFullName() + ", welcome to HDV!")
                .build();
        kafkaTemplate.send("notification-kafka-topic", notificationEvent);

        return RegisterResponse.builder()
            .success(true)
            .build();
    }

    public String generateToken(String username, long duration) {
         JWSHeader jwsHeader = new JWSHeader(JWSAlgorithm.HS512);
         JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                 .subject(username)
                 .issuer("nhom3.com")
                 .issueTime(new Date())
                 .expirationTime(new Date(
                         Instant.now().plus(duration, ChronoUnit.HOURS).toEpochMilli()
                 ))
                 .jwtID(UUID.randomUUID().toString())
                 .build();
         Payload payload = new Payload(jwtClaimsSet.toJSONObject());
         JWSObject jwsObject = new JWSObject(jwsHeader, payload);
         try {
             jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
         } catch (JOSEException e) {
             log.error("Cannot create token", e);
             throw new RuntimeException(e);
         }
         return jwsObject.serialize();
    }

    public boolean introspectToken(String token) {
        log.info("Token: {}", token);
        try {
            return verifyToken(token);
        } catch (ParseException | JOSEException e) {
            log.error("Cannot verify token", e);
            return false;
        }
    }


    private boolean verifyToken(String token) throws ParseException, JOSEException {
        JWSVerifier jwsVerifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);
        boolean verified = signedJWT.verify(jwsVerifier);
        Date expireTime = signedJWT.getJWTClaimsSet().getExpirationTime();
        boolean validToken = verified && expireTime.after(new Date());
        return validToken;
    }




}
