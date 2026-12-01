package com.campusfind.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Profile("prod")
public class SupabaseStorageService implements StorageProvider {

    private static final List<String> ALLOWED_IMAGE_TYPES = Arrays.asList(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );
    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".jpg", ".jpeg", ".png", ".webp", ".gif"
    );

    private final HttpClient httpClient;
    private final String supabaseUrl;
    private final String serviceRoleKey;
    private final String publicBucket;
    private final String privateBucket;

    public SupabaseStorageService(
            @Value("${campusfind.supabase.url}") String supabaseUrl,
            @Value("${campusfind.supabase.service-role-key}") String serviceRoleKey,
            @Value("${campusfind.supabase.public-bucket:campusfind-items}") String publicBucket,
            @Value("${campusfind.supabase.private-bucket:campusfind-evidence}") String privateBucket
    ) {
        if (supabaseUrl == null || supabaseUrl.isBlank()
                || serviceRoleKey == null || serviceRoleKey.isBlank()
                || publicBucket == null || publicBucket.isBlank()
                || privateBucket == null || privateBucket.isBlank()) {
            throw new IllegalStateException("Supabase Storage configuration is incomplete.");
        }
        this.supabaseUrl = supabaseUrl.replaceAll("/+$", "").replaceAll("/rest/v1$", "");
        this.serviceRoleKey = serviceRoleKey;
        this.publicBucket = publicBucket.trim();
        this.privateBucket = privateBucket.trim();
        this.httpClient = HttpClient.newHttpClient();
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
            String bucket = isEvidence ? privateBucket : publicBucket;
            String key = UUID.randomUUID() + extension;
            String uploadEndpoint = supabaseUrl + "/storage/v1/object/" + bucket + "/" + key;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(uploadEndpoint))
                    .header("apikey", serviceRoleKey)
                    .header("Content-Type", contentType)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(bytes))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new RuntimeException("Supabase Storage upload failed with status " + response.statusCode());
            }

            return isEvidence
                    ? "supabase://" + bucket + "/" + key
                    : supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + key;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Supabase Storage upload interrupted.", ex);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to upload file to Supabase Storage.", ex);
        }
    }

    @Override
    public void deleteFile(String fileUrl) {
        String[] bucketAndKey = extractBucketAndKey(fileUrl);
        if (bucketAndKey == null) return;
        try {
            String deleteEndpoint = supabaseUrl + "/storage/v1/object/" + bucketAndKey[0] + "/" + bucketAndKey[1];
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(deleteEndpoint))
                    .header("apikey", serviceRoleKey)
                    .DELETE()
                    .build();
            httpClient.send(request, HttpResponse.BodyHandlers.discarding());
        } catch (Exception ignored) {
        }
    }

    @Override
    public Resource loadFileAsResource(String fileUrl) {
        String[] bucketAndKey = extractBucketAndKey(fileUrl);
        if (bucketAndKey == null) {
            throw new IllegalArgumentException("Invalid Supabase file reference.");
        }
        try {
            String downloadEndpoint = supabaseUrl + "/storage/v1/object/" + bucketAndKey[0] + "/" + bucketAndKey[1];
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(downloadEndpoint))
                    .header("apikey", serviceRoleKey)
                    .GET()
                    .build();
            HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalArgumentException("Evidence file not found in Supabase Storage.");
            }
            return new InputStreamResource(response.body());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Supabase Storage download interrupted.", ex);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to download file from Supabase Storage.", ex);
        }
    }

    private String[] extractBucketAndKey(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) return null;
        if (fileUrl.startsWith("supabase://")) {
            String rest = fileUrl.substring("supabase://".length());
            int slash = rest.indexOf('/');
            if (slash > 0 && slash < rest.length() - 1) {
                return new String[]{rest.substring(0, slash), rest.substring(slash + 1)};
            }
        }
        String publicPrefix = supabaseUrl + "/storage/v1/object/public/";
        if (fileUrl.startsWith(publicPrefix)) {
            String rest = fileUrl.substring(publicPrefix.length());
            int slash = rest.indexOf('/');
            if (slash > 0 && slash < rest.length() - 1) {
                return new String[]{rest.substring(0, slash), rest.substring(slash + 1)};
            }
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
