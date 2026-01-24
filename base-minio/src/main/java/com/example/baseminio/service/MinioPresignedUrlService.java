package com.example.baseminio.service;

import com.example.baseminio.config.MinioProperties;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.HttpMethod;
import io.minio.MinioClient;
import java.net.URI;
import java.time.Duration;

public class MinioPresignedUrlService {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public MinioPresignedUrlService(MinioClient minioClient, MinioProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
    }

    public URI createDownloadUrl(String bucket, String objectName, Duration ttl) {
        return buildUrl(bucket, objectName, ttl, HttpMethod.GET);
    }

    public URI createUploadUrl(String bucket, String objectName, Duration ttl) {
        return buildUrl(bucket, objectName, ttl, HttpMethod.PUT);
    }

    private URI buildUrl(String bucket, String objectName, Duration ttl, HttpMethod method) {
        try {
            long expiry = ttl != null ? ttl.toSeconds() : properties.getPresignedUrlTtlSeconds();
            return URI.create(minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .bucket(bucket == null || bucket.isBlank() ? properties.getBucket() : bucket)
                    .method(method)
                    .object(objectName)
                    .expiry((int) expiry)
                    .build()));
        } catch (Exception e) {
            throw new MinioOperationException("Failed to build presigned URL for " + objectName, e);
        }
    }
}
