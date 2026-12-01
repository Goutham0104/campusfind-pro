package com.campusfind.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageProvider {
    String storeFile(MultipartFile file);
    String storeFile(MultipartFile file, boolean isEvidence);
    void deleteFile(String fileUrl);
    Resource loadFileAsResource(String fileUrl);
}
