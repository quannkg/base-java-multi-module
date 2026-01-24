package com.example.baseminio.service;

import com.example.baseminio.config.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.MinioException;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;

public class MinioTemplate {

    private final MinioClient minioClient;
    private final MinioProperties properties;

    public MinioTemplate(MinioClient minioClient, MinioProperties properties) {
        this.minioClient = minioClient;
        this.properties = properties;
    }

    public void ensureBucket(String bucket) {
        try {
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder()
                    .bucket(bucket)
                    .region(properties.getRegion())
                    .build());
            }
        } catch (Exception e) {
            throw new MinioOperationException("Unable to ensure bucket " + bucket, e);
        }
    }

    public void upload(String bucket, String objectName, byte[] data, MediaType mediaType) {
        upload(bucket, objectName, new ByteArrayInputStream(data), data.length, mediaType);
    }

    public void upload(String bucket, String objectName, InputStream stream, long size, MediaType mediaType) {
        try {
            PutObjectArgs.Builder builder = PutObjectArgs.builder()
                .bucket(resolveBucket(bucket))
                .object(objectName)
                .stream(stream, size, -1);
            if (mediaType != null && StringUtils.hasText(mediaType.toString())) {
                builder.contentType(mediaType.toString());
            }
            minioClient.putObject(builder.build());
        } catch (Exception e) {
            throw new MinioOperationException("Failed to upload object %s/%s".formatted(bucket, objectName), e);
        } finally {
            try {
                stream.close();
            } catch (IOException ignored) {
            }
        }
    }

    public byte[] download(String bucket, String objectName) {
        try (InputStream inputStream = minioClient.getObject(GetObjectArgs.builder()
            .bucket(resolveBucket(bucket))
            .object(objectName)
            .build())) {
            return inputStream.readAllBytes();
        } catch (Exception e) {
            throw new MinioOperationException("Failed to download object %s/%s".formatted(bucket, objectName), e);
        }
    }

    public void delete(String bucket, String objectName) {
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                .bucket(resolveBucket(bucket))
                .object(objectName)
                .build());
        } catch (Exception e) {
            throw new MinioOperationException("Failed to remove object %s/%s".formatted(bucket, objectName), e);
        }
    }

    public boolean exists(String bucket, String objectName) {
        try {
            minioClient.statObject(StatObjectArgs.builder()
                .bucket(resolveBucket(bucket))
                .object(objectName)
                .build());
            return true;
        } catch (MinioException e) {
            return false;
        } catch (Exception e) {
            throw new MinioOperationException("Failed to check object %s/%s".formatted(bucket, objectName), e);
        }
    }

    public String defaultBucket() {
        return properties.getBucket();
    }

    private String resolveBucket(String bucket) {
        return (bucket == null || bucket.isBlank()) ? properties.getBucket() : bucket;
    }
}
