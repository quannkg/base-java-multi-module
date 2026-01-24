# base-minio

Auto-configured MinIO client + helper services for uploading/downloading files and issuing presigned URLs.

## Highlights
- `MinioAutoConfiguration` exposes `MinioClient`, `MinioTemplate`, and `MinioPresignedUrlService`.
- `MinioTemplate` covers bucket creation, object upload/download/delete, and simple existence checks.
- `MinioPresignedUrlService` generates GET/PUT presigned URLs with configurable TTL.

## Properties
```properties
app.minio.endpoint=http://localhost:9000
app.minio.access-key=minioadmin
app.minio.secret-key=minioadmin
app.minio.bucket=app-bucket
app.minio.region=ap-southeast-1
app.minio.create-bucket=true
app.minio.presigned-url-ttl-seconds=600
```

## Example
```java
@Service
public class AssetStorageService {
    private final MinioTemplate minioTemplate;
    private final MinioPresignedUrlService presignedUrlService;

    public AssetStorageService(MinioTemplate minioTemplate, MinioPresignedUrlService presignedUrlService) {
        this.minioTemplate = minioTemplate;
        this.presignedUrlService = presignedUrlService;
    }

    public void upload(byte[] bytes, String objectName, MediaType mediaType) {
        minioTemplate.upload(null, objectName, bytes, mediaType);
    }

    public URI presignDownload(String objectName) {
        return presignedUrlService.createDownloadUrl(null, objectName, Duration.ofMinutes(5));
    }
}
```
