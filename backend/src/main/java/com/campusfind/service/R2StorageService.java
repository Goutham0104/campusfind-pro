package com.campusfind.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Profile("prod")
public class R2StorageService implements StorageProvider {

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".webp", ".gif"
    );

    private final S3Client s3Client;
    private final String bucket;
    private final String publicUrl;

    public R2StorageService(
            @Value("${campusfind.r2.endpoint}") String endpoint,
            @Value("${campusfind.r2.bucket}") String bucket,
            @Value("${campusfind.r2.access-key}") String accessKey,
            @Value("${campusfind.r2.secret-key}") String secretKey,
            @Value("${campusfind.r2.public-url}") String publicUrl
    ) {
        if (endpoint == null || endpoint.isBlank() || bucket == null || bucket.isBlank()
                || accessKey == null || accessKey.isBlank() || secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("Cloudflare R2 storage configuration is incomplete.");
        }
        this.bucket = bucket;
        this.publicUrl = publicUrl != null ? publicUrl.replaceAll("/+$", "") : "";
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.of("auto"))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }

    @Override
    public String storeFile(MultipartFile file) {
        return storeFile(file, false);
    }

    @Override
    public String storeFile(MultipartFile file, boolean isEvidence) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty file.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_IMAGE_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Only JPEG, PNG, WEBP, and GIF images are allowed.");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new IllegalArgumentException("File size exceeds 10MB limit.");
        }
        String originalFilename = file.getOriginalFilename();
        String extension = (originalFilename != null && originalFilename.contains("."))
                ? originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase()
                : "";
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException("Unsupported file extension.");
        }

        try {
            byte[] bytes = file.getBytes();
            if (!isValidImageMagicBytes(bytes, bytes.length)) {
                throw new IllegalArgumentException("Invalid or corrupted image file content.");
            }
            String key = (isEvidence ? "evidence/" : "items/") + UUID.randomUUID() + extension;
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(key)
                            .contentType(contentType)
                            .build(),
                    RequestBody.fromBytes(bytes)
            );
            return isEvidence ? "r2://" + key : publicUrl + "/" + key;
        } catch (IOException ex) {
            throw new RuntimeException("Failed to upload file to R2.", ex);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) return;
        String key = extractKey(fileUrl);
        if (key == null) return;
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (Exception ignored) {
        }
    }

    @Override
    public Resource loadFileAsResource(String fileUrl) {
        String key = extractKey(fileUrl);
        if (key == null) {
            throw new IllegalArgumentException("Invalid R2 file reference.");
        }
        ResponseInputStream<GetObjectResponse> stream = s3Client.getObject(
                GetObjectRequest.builder().bucket(bucket).key(key).build()
        );
        return new InputStreamResource(stream);
    }

    private String extractKey(String fileUrl) {
        if (fileUrl.startsWith("r2://")) {
            return fileUrl.substring("r2://".length());
        }
        if (!publicUrl.isBlank() && fileUrl.startsWith(publicUrl + "/")) {
            return fileUrl.substring(publicUrl.length() + 1);
        }
        return null;
    }

    private boolean isValidImageMagicBytes(byte[] header, int len) {
        if (len < 4) return false;
        if ((header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF) return true;
        if ((header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47) return true;
        if (header[0] == 0x47 && header[1] == 0x49 && header[2] == 0x46 && header[3] == 0x38) return true;
        return len >= 12 && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
    }
}
