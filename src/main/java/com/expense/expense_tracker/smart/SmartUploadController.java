package com.expense.expense_tracker.smart;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/smart-upload")
public class SmartUploadController {

    @Autowired
    private SmartUploadService smartUploadService;

    @PostMapping("")
    public ResponseEntity<SmartUploadResponse> upload(@RequestParam("file") MultipartFile file, @RequestParam("accountId") Long accountId) throws IOException {
            SmartUploadResponse response = smartUploadService.extractTransactions(file,accountId);
            return ResponseEntity.ok(response);

    }
}
