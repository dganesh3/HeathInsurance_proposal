package com.businessoptions.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.businessoptions.service.MemberDetailsService;
@RestController
@RequestMapping("/upload")
public class FileUploadController {

	 private static final String BASE_DIR = "C:/Quotation/";
	 private static final long MAX_FILE_SIZE = 20 * 1024 * 1024; // 20 MB

	    private final Map<String, String> previousFiles = new ConcurrentHashMap<>();

	    @Autowired
	    private MemberDetailsService memberService;

	    // Upload a single file and save path in member object
	    @PostMapping("/file")
	    public ResponseEntity<Map<String, String>> uploadFile(
	            @RequestParam("file") MultipartFile file,
	            @RequestParam("memberId") String memberId,
	            @RequestParam("fullName") String fullName,
	            @RequestParam("email") String email) {

	        // 1. Validate file size
	        if (file.getSize() > MAX_FILE_SIZE) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                    .body(Map.of("error", "File size exceeds 5 MB limit."));
	        }

	        // 2. Validate file type
	        List<String> allowedTypes = List.of("image/jpeg", "image/png", "image/webp");
	        if (!allowedTypes.contains(file.getContentType())) {
	            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
	                    .body(Map.of("error", "Only JPG, PNG, or WEBP files are allowed."));
	        }

	        // 3. Ensure email folder exists
	        Path emailDir = Paths.get(BASE_DIR, email);
	        File uploadDir = emailDir.toFile();
	        if (!uploadDir.exists() && !uploadDir.mkdirs()) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of("error", "Could not create upload directory."));
	        }

	        // 4. Delete previous file if exists
	        String prev = previousFiles.get(memberId);
	        if (prev != null) {
	            File old = new File(prev);
	            if (old.exists() && !old.delete()) {
	                System.out.println("Failed to delete old file: " + prev);
	            }
	        }

	        // 5. Generate safe file name: memberId + fullName + timestamp + extension
	        String safeFullName = fullName.replaceAll("\\s+", "_");
	        String extension = "";
	        String originalName = file.getOriginalFilename();
	        int dotIndex = originalName.lastIndexOf(".");
	        if (dotIndex > 0) {
	            extension = originalName.substring(dotIndex);
	        }

	        String fileName = memberId + "_" + safeFullName + "_" + System.currentTimeMillis() + extension;
	        Path filePath = emailDir.resolve(fileName);

	        try {
	            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
	        } catch (IOException e) {
	            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
	                    .body(Map.of("error", "File upload failed. Try again later."));
	        }

	        previousFiles.put(memberId, filePath.toString());

	        // Return relative path (can be saved in DB)
	        return ResponseEntity.ok(Map.of(
	                "path", "/quotation/" + email + "/" + fileName,
	                "absolutePath", filePath.toString()
	        ));
	    }
}
