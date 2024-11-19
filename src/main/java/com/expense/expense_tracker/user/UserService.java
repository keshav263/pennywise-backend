package com.expense.expense_tracker.user;

import com.expense.expense_tracker.config.JwtService;
import com.expense.expense_tracker.email.EmailService;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.*;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;


import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final Storage storage;
    private final JwtService jwtService;
    private final EmailService emailService;
    private final String credentialsPath = "/users/keshav/Documents/springboot/pennywise-service-account.json";// replace with your actual bucket name


    @Value("${aws.s3.bucketName}")
    private String bucketName;

    @Value("${aws.s3.region}")
    private String region;

    @Value("${aws.credentials.accessKeyId}")
    private String accessKeyId;

    @Value("${aws.credentials.secretAccessKey}")
    private String secretAccessKey;

    public UserService(UserRepository userRepository, JwtService jwtService,EmailService emailService) throws IOException {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.emailService = emailService;
        this.storage = StorageOptions.getDefaultInstance().getService();
    }


    public UserResponse sendVerifyEmail(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByEmail(userDetails.getUsername());

        var jwtToken = jwtService.generateToken(user.get());


        String verificationUrl = "https://www.arctiqlabs.in/pennywise/verify-email?qa=" + jwtToken;
        emailService.sendVerificationEmail(user.get().getEmail(),user.get().getFirstName(),verificationUrl);
        return UserResponse.builder()
                .message("Email sent successfully")
                .success(false)
                .build();
    }

    public UserResponse getUserDetails(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Optional<User> user = userRepository.findByEmail(userDetails.getUsername());

        if (user.isEmpty()) {
            return UserResponse.builder()
                    .message("User not found")
                    .success(false)
                    .build();
        }

        User user1 = user.get();

        return UserResponse.builder().success(true).message("User details fetched successfully").firstName(user1.getFirstName()).lastName(user1.getLastName()).email(user1.getEmail()).emailVerified(user1.isEmailVerified()).displayPicture(user1.getDisplayPicture()).build();
    }

    public UserResponse updateUserDetails(UserRequest userRequest) {
        // Get authenticated user
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // Find user in the repository by email
        Optional<User> optionalUser = userRepository.findByEmail(userDetails.getUsername());

        if (optionalUser.isEmpty()) {
            return UserResponse.builder()
                    .success(false)
                    .message("User not found")
                    .build();
        }

        User user = optionalUser.get();

        // Update user details (first name, last name, and email)
        user.setFirstName(userRequest.getFirstName());
        user.setLastName(userRequest.getLastName());
        user.setEmail(userRequest.getEmail());

        // Save updated user to repository
        userRepository.save(user);

        return UserResponse.builder()
                .success(true)
                .message("User details updated successfully")
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .build();
    }



    public String uploadDisplayPicture(MultipartFile file) throws IOException {
        // Initialize the S3 client
        S3Client s3Client = S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKeyId, secretAccessKey)
                ))
                .build();

        // Specify the folder name (e.g., "user-profile-pictures/")
        String folderName = "display-pictures/";
        String fileName = folderName + UUID.randomUUID() + "_" + file.getOriginalFilename();



        try {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();

            // Find user in the repository by email
            Optional<User> optionalUser = userRepository.findByEmail(userDetails.getUsername());

            if (optionalUser.isEmpty()) {
                throw new RuntimeException("User not found");
            }
            // Verify file is received
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            // Log file details
            System.out.println("Uploading file: " + file.getOriginalFilename());
            System.out.println("File Size: " + file.getSize());
            System.out.println("Content Type: " + file.getContentType());

            // Create PutObjectRequest
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(fileName)
                    .acl("public-read") // Make it publicly accessible
                    .contentType(file.getContentType())
                    .build();

            // Upload file content
            s3Client.putObject(putObjectRequest, software.amazon.awssdk.core.sync.RequestBody.fromBytes(file.getBytes()));

            // Generate public URL
            String publicUrl = String.format("https://%s.s3.%s.amazonaws.com/%s", bucketName, region, fileName);

            optionalUser.get().setDisplayPicture(publicUrl);
            userRepository.save(optionalUser.get());

            return publicUrl;

        } catch (S3Exception e) {
            throw new RuntimeException("Error occurred while uploading to S3: " + e.awsErrorDetails().errorMessage(), e);
        } finally {
            s3Client.close();
        }
    }
}
