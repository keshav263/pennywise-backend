package com.expense.expense_tracker.user;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final Storage storage;
    private final String bucketName = "pennywise-tracker"; // replace with your actual bucket name

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.storage = StorageOptions.getDefaultInstance().getService();
        System.out.println("Successfully authenticated.");

    }

    public String uploadDisplayPicture(MultipartFile file) throws IOException {
        // Generate a unique file name
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

        // Upload file to Google Cloud Storage
        try (InputStream inputStream = file.getInputStream()) {

            Blob blob = storage.create(
                    Blob.newBuilder(bucketName, fileName).build(),
                    inputStream
            );

            Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            User user=userRepository.findByEmail(userDetails.getUsername()).orElseThrow(()->new RuntimeException("User not found"));
            user.setDisplayPicture(blob.getMediaLink());
            userRepository.save(user);

            return blob.getMediaLink(); // URL of the uploaded file
        }
    }
}
