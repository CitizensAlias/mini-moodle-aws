package com.example.mini.moodle.aws.s3;

import java.util.Base64;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

/** Provides operations for uploading and managing objects in an Amazon S3 bucket. */
@Service
public class S3Service {

  private final S3Client s3Client;
  private final String bucketName;

  public S3Service(S3Client s3Client, @Value("${s3.bucket.name}") String bucketName) {
    this.s3Client = s3Client;
    this.bucketName = bucketName;
  }

  /**
   * Uploads the content encoded in {@code base64} to an Amazon S3 bucket.
   *
   * @param key Key for ressource or {@code null} if new generated.
   * @param base64 Base64-encoded content to upload; must not be {@code null}.
   * @return the identifier or location of the uploaded S3 object
   * @throws IllegalArgumentException if {@code base64} is invalid
   */
  public String upload(String key, String base64) {
    if (ObjectUtils.isEmpty(base64)) {
      throw new IllegalArgumentException("Base64 is required");
    }

    int comma = base64.indexOf(',');
    if (!base64.startsWith("data:")
        || comma < 0
        || !base64.substring(0, comma).endsWith(";base64")) {
      throw new IllegalArgumentException("Expected a base64 data URI");
    }

    String contentType = base64.substring("data:".length(), comma - ";base64".length());
    final byte[] fileBytes;
    try {
      fileBytes = Base64.getDecoder().decode(base64.substring(comma + 1));
    } catch (IllegalArgumentException illegalArgumentException) {
      throw new IllegalArgumentException("Invalid base64 file data", illegalArgumentException);
    }

    key = key == null ? "files/" + UUID.randomUUID() : "files/" + key;
    s3Client.putObject(
        PutObjectRequest.builder().bucket(bucketName).key(key).contentType(contentType).build(),
        RequestBody.fromBytes(fileBytes));
    return key;
  }

  /**
   * Downloads an object from the configured Amazon S3 bucket.
   *
   * @param key the key of the object to download
   * @return the downloaded object content as a base64 data URI, as accepted by {@link #upload}
   * @throws IllegalArgumentException if {@code key} is {@code null} or blank
   */
  public String download(String key) {
    if (ObjectUtils.isEmpty(key)) {
      throw new IllegalArgumentException("Key is required");
    }

    ResponseBytes<GetObjectResponse> object =
        s3Client.getObjectAsBytes(GetObjectRequest.builder().bucket(bucketName).key(key).build());

    return "data:"
        + object.response().contentType()
        + ";base64,"
        + Base64.getEncoder().encodeToString(object.asByteArray());
  }

  /**
   * Deletes an object from the configured Amazon S3 bucket.
   *
   * @param key the key of the object to delete
   * @throws IllegalArgumentException if {@code key} is {@code null} or empty
   */
  public void delete(String key) {
    if (ObjectUtils.isEmpty(key)) {
      throw new IllegalArgumentException("Key is required");
    }

    s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucketName).key(key).build());
  }
}
