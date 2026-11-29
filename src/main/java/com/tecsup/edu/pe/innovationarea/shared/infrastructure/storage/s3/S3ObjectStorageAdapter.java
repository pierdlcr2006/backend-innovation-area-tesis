package com.tecsup.edu.pe.innovationarea.shared.infrastructure.storage.s3;

import com.tecsup.edu.pe.innovationarea.shared.exception.BusinessException;
import com.tecsup.edu.pe.innovationarea.shared.storage.DeleteObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.ObjectStoragePort;
import com.tecsup.edu.pe.innovationarea.shared.storage.PresignReadObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.PresignedObjectUrl;
import com.tecsup.edu.pe.innovationarea.shared.storage.ReadObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoreObjectRequest;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoredObject;
import com.tecsup.edu.pe.innovationarea.shared.storage.StoredObjectContent;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.time.Duration;

@Component
public class S3ObjectStorageAdapter implements ObjectStoragePort {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final S3StorageProperties properties;

    public S3ObjectStorageAdapter(S3Client s3Client, S3Presigner s3Presigner, S3StorageProperties properties) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.properties = properties;
    }

    @Override
    public StoredObject store(StoreObjectRequest request) {
        String bucket = bucket(request.bucket());
        String objectKey = normalizeObjectKey(request.objectKey());
        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .contentType(request.contentType())
                    .contentLength(request.contentLength())
                    .build();
            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(request.content(), request.contentLength()));
            return new StoredObject(bucket, objectKey, publicUrl(bucket, objectKey), request.contentType(), request.contentLength());
        } catch (S3Exception exception) {
            throw new BusinessException("OBJECT_STORAGE_UPLOAD_ERROR", "Object could not be uploaded to S3");
        } catch (RuntimeException exception) {
            throw new BusinessException("OBJECT_STORAGE_UPLOAD_ERROR", "Object could not be uploaded to S3");
        }
    }

    @Override
    public StoredObjectContent read(ReadObjectRequest request) {
        String bucket = bucket(request.bucket());
        String objectKey = normalizeObjectKey(request.objectKey());
        try {
            var getObjectRequest = software.amazon.awssdk.services.s3.model.GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();
            ResponseBytes<GetObjectResponse> response = s3Client.getObjectAsBytes(getObjectRequest);
            return new StoredObjectContent(
                    bucket,
                    objectKey,
                    response.response().contentType(),
                    response.response().contentLength(),
                    response.asByteArray()
            );
        } catch (S3Exception exception) {
            throw new BusinessException("OBJECT_STORAGE_READ_ERROR", "Object could not be read from S3");
        } catch (RuntimeException exception) {
            throw new BusinessException("OBJECT_STORAGE_READ_ERROR", "Object could not be read from S3");
        }
    }

    @Override
    public PresignedObjectUrl presignRead(PresignReadObjectRequest request) {
        String bucket = bucket(request.bucket());
        String objectKey = normalizeObjectKey(request.objectKey());
        try {
            var getObjectRequest = software.amazon.awssdk.services.s3.model.GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();
            var presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(ttl(request.ttl()))
                    .getObjectRequest(getObjectRequest)
                    .build();
            var presigned = s3Presigner.presignGetObject(presignRequest);
            return new PresignedObjectUrl(bucket, objectKey, presigned.url().toString(), presigned.expiration());
        } catch (S3Exception exception) {
            throw new BusinessException("OBJECT_STORAGE_PRESIGN_ERROR", "Object URL could not be signed");
        } catch (RuntimeException exception) {
            throw new BusinessException("OBJECT_STORAGE_PRESIGN_ERROR", "Object URL could not be signed");
        }
    }

    @Override
    public void delete(DeleteObjectRequest request) {
        String bucket = bucket(request.bucket());
        String objectKey = normalizeObjectKey(request.objectKey());
        try {
            var deleteObjectRequest = software.amazon.awssdk.services.s3.model.DeleteObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectKey)
                    .build();
            s3Client.deleteObject(deleteObjectRequest);
        } catch (S3Exception exception) {
            throw new BusinessException("OBJECT_STORAGE_DELETE_ERROR", "Object could not be deleted from S3");
        } catch (RuntimeException exception) {
            throw new BusinessException("OBJECT_STORAGE_DELETE_ERROR", "Object could not be deleted from S3");
        }
    }

    private String bucket(String requestedBucket) {
        if (requestedBucket != null && !requestedBucket.isBlank()) {
            return requestedBucket.trim();
        }
        if (properties.bucket() == null || properties.bucket().isBlank()) {
            throw new BusinessException("OBJECT_STORAGE_BUCKET_REQUIRED", "S3 bucket is required");
        }
        return properties.bucket();
    }

    private String publicUrl(String bucket, String objectKey) {
        if (properties.publicBaseUrl() != null && !properties.publicBaseUrl().isBlank()) {
            return trimTrailingSlash(properties.publicBaseUrl()) + "/" + objectKey;
        }
        return "s3://" + bucket + "/" + objectKey;
    }

    private static String normalizeObjectKey(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            throw new BusinessException("OBJECT_STORAGE_KEY_REQUIRED", "Object key is required");
        }
        return objectKey.replace("\\", "/").replaceAll("^/+", "");
    }

    private static String trimTrailingSlash(String value) {
        String trimmed = value.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static Duration ttl(Duration value) {
        if (value == null || value.isZero() || value.isNegative()) {
            return Duration.ofMinutes(10);
        }
        return value;
    }
}
