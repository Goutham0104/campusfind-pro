package com.campusfind;

import com.campusfind.service.SupabaseStorageService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockMultipartFile;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "RUN_SUPABASE_TEST", matches = "true")
public class SupabaseStorageIntegrationTest {

    @Test
    void publicAndPrivateUploadsAndAccessControlWorkOnSupabase() throws Exception {
        String url = System.getenv("SUPABASE_URL");
        String key = System.getenv("SUPABASE_SERVICE_ROLE_KEY");
        String pubBucket = System.getenv("SUPABASE_PUBLIC_BUCKET");
        String privBucket = System.getenv("SUPABASE_PRIVATE_BUCKET");

        assertNotNull(url, "SUPABASE_URL must be set");
        assertNotNull(key, "SUPABASE_SERVICE_ROLE_KEY must be set");

        SupabaseStorageService storage = new SupabaseStorageService(
                url,
                key,
                (pubBucket != null && !pubBucket.isBlank()) ? pubBucket : "campusfind-items",
                (privBucket != null && !privBucket.isBlank()) ? privBucket : "campusfind-evidence"
        );

        byte[] validPng = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile pubFile = new MockMultipartFile("image", "test-item.png", "image/png", validPng);
        MockMultipartFile privFile = new MockMultipartFile("evidenceImage", "test-evidence.png", "image/png", validPng);

        String pubUrl = null;
        String privRef = null;
        HttpClient http = HttpClient.newHttpClient();

        try {
            // 1. Public item image upload & public GET
            pubUrl = storage.storeFile(pubFile, false);
            assertTrue(pubUrl.contains("/storage/v1/object/public/"));
            HttpResponse<Void> pubResp = http.send(
                    HttpRequest.newBuilder().uri(URI.create(pubUrl)).GET().build(),
                    HttpResponse.BodyHandlers.discarding()
            );
            assertEquals(200, pubResp.statusCode(), "Public item image must be publicly readable");

            // 2. Private evidence upload & unauthenticated public GET must fail
            privRef = storage.storeFile(privFile, true);
            assertTrue(privRef.startsWith("supabase://"));
            String privKey = privRef.substring(("supabase://" + ((privBucket != null && !privBucket.isBlank()) ? privBucket : "campusfind-evidence") + "/").length());
            String unauthPrivUrl = url.replaceAll("/+$", "") + "/storage/v1/object/public/" +
                    ((privBucket != null && !privBucket.isBlank()) ? privBucket : "campusfind-evidence") + "/" + privKey;
            HttpResponse<Void> unauthResp = http.send(
                    HttpRequest.newBuilder().uri(URI.create(unauthPrivUrl)).GET().build(),
                    HttpResponse.BodyHandlers.discarding()
            );
            assertTrue(unauthResp.statusCode() >= 400, "Private evidence must not be publicly accessible");

            // 3. Authenticated backend retrieval via service key
            Resource loaded = storage.loadFileAsResource(privRef);
            assertNotNull(loaded);
            assertTrue(loaded.getInputStream().readAllBytes().length > 0);
        } finally {
            if (pubUrl != null) storage.deleteFile(pubUrl);
            if (privRef != null) storage.deleteFile(privRef);
        }
    }
}
