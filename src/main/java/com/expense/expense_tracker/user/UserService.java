package com.expense.expense_tracker.user;

import com.expense.expense_tracker.config.JwtService;
import com.google.auth.oauth2.ServiceAccountCredentials;
import com.google.cloud.storage.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final Storage storage;
    private final JwtService jwtService;
    private final String bucketName = "pennywise-tracker";
    private final String credentialsPath = "/users/keshav/Documents/springboot/pennywise-service-account.json";// replace with your actual bucket name

    public UserService(UserRepository userRepository, JwtService jwtService) throws IOException {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.storage = StorageOptions.getDefaultInstance().getService();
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

        return UserResponse.builder().success(true).message("User details fetched successfully").firstName(user1.getFirstName()).lastName(user1.getLastName()).email(user1.getEmail()).displayPicture(user1.getDisplayPicture()).build();
    }

    public String uploadDisplayPicture(MultipartFile file) throws IOException {
        // Generate a unique file name
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // Upload file to Google Cloud Storage
        try (InputStream inputStream = file.getInputStream()) {
            BlobInfo blobInfo = BlobInfo.newBuilder(
                    bucketName,fileName
            ).setContentType(file.getContentType()).build();

            Blob blob=storage.create(blobInfo,inputStream);

            String publicUrl = String.format("https://storage.googleapis.com/%s/%s", bucketName, blob.getName());


            Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
            user.setDisplayPicture(publicUrl);
            userRepository.save(user);

            return publicUrl; // URL of the uploaded file
        }
    }
}
