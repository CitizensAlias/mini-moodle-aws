package com.example.mini.moodle.aws.s3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.InputStream;
import java.net.URI;
import java.util.Base64;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.localstack.LocalStackContainer;
import org.testcontainers.utility.DockerImageName;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Testcontainers
@SpringBootTest(classes = {S3Config.class, S3Service.class})
@Import(S3ServiceIT.LocalStackClientConfig.class)
@TestPropertySource(properties = "s3.bucket.region=us-east-1")
@TestPropertySource(properties = "s3.bucket.name=test-bucket")
public class S3ServiceIT {

  @Container
  static final LocalStackContainer localstack =
      new LocalStackContainer(DockerImageName.parse("localstack/localstack:3.8"))
          .withServices("s3");

  private static final String BUCKET_NAME = "test-bucket";
  private final String base64 = "data:image/gif;base64,R0lGODlhAQABAAD/ACwAAAAAAQABAAACADs=";
  private final String key = UUID.randomUUID().toString();

  @Autowired private S3Service s3Service;
  @Autowired private S3Client localstackClient;

  @BeforeAll
  static void setUp() {
    try (S3Client client =
        S3Client.builder()
            .endpointOverride(localstack.getEndpoint())
            .region(Region.of(localstack.getRegion()))
            .credentialsProvider(
                StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(
                        localstack.getAccessKey(), localstack.getSecretKey())))
            .forcePathStyle(true)
            .build()) {
      client.createBucket(CreateBucketRequest.builder().bucket(BUCKET_NAME).build());
    }
  }

  @Test
  void failUploadNullBase64() {
    assertThatThrownBy(() -> s3Service.upload(key, null))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void failUploadEmptyBase64() {
    assertThatThrownBy(() -> s3Service.upload(key, ""))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void failUploadMissingCommaBase64() {
    String noCommaBase64 = base64.replace(",", "");
    assertThatThrownBy(() -> s3Service.upload(key, noCommaBase64))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void failUploadNotEndingWithBase64() {
    String noBase64Ending = base64.replace(";base64", "");
    assertThatThrownBy(() -> s3Service.upload(key, noBase64Ending))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void failUploadNotStartingWithData() {
    String noBase64Ending = base64.replace("data:", "");
    assertThatThrownBy(() -> s3Service.upload(key, noBase64Ending))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void successUpload() {
    String resultKey = s3Service.upload(null, base64);

    ResponseBytes<GetObjectResponse> object =
        localstackClient.getObjectAsBytes(
            GetObjectRequest.builder().bucket(BUCKET_NAME).key(resultKey).build());
    byte[] expectedBytes = Base64.getDecoder().decode(base64.substring(base64.indexOf(',') + 1));

    assertThat(resultKey).startsWith("files/");
    assertThat(object.response().contentType()).isEqualTo("image/gif");
    assertThat(object.asByteArray()).isEqualTo(expectedBytes);
  }

  @Test
  void successUploadWithKeyAI() {
    String resultKey = s3Service.upload(key, base64);

    ResponseBytes<GetObjectResponse> object =
        localstackClient.getObjectAsBytes(
            GetObjectRequest.builder().bucket(BUCKET_NAME).key(resultKey).build());
    byte[] expectedBytes = Base64.getDecoder().decode(base64.substring(base64.indexOf(',') + 1));

    assertThat(resultKey).startsWith("files/");
    assertThat(object.response().contentType()).isEqualTo("image/gif");
    assertThat(object.asByteArray()).isEqualTo(expectedBytes);
    assertThat(resultKey).isEqualTo("files/" + key);
  }

  @Test
  void failPresignDownloadEmptyKeyAI() {
    assertThatThrownBy(() -> s3Service.presignDownload(null))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> s3Service.presignDownload(""))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void successPresignDownloadAI() throws Exception {
    String url = s3Service.presignDownload(s3Service.upload(null, base64));
    byte[] expectedBytes = Base64.getDecoder().decode(base64.substring(base64.indexOf(',') + 1));

    assertThat(url).contains("X-Amz-Expires=300");
    try (InputStream inputStream = URI.create(url).toURL().openStream()) {
      assertThat(inputStream.readAllBytes()).isEqualTo(expectedBytes);
    }
  }

  @Test
  void failDeleteEmptyKeyAI() {
    assertThatThrownBy(() -> s3Service.delete(null)).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> s3Service.delete("")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void successDeleteAI() {
    String resultKey = s3Service.upload(null, base64);
    s3Service.delete(resultKey);
    assertThatThrownBy(
            () ->
                localstackClient.getObjectAsBytes(
                    GetObjectRequest.builder().bucket(BUCKET_NAME).key(resultKey).build()))
        .isInstanceOf(NoSuchKeyException.class);
  }

  @TestConfiguration
  static class LocalStackClientConfig {

    @Bean
    @Primary
    S3Client localStackS3Client() {
      return S3Client.builder()
          .endpointOverride(localstack.getEndpoint())
          .region(Region.of(localstack.getRegion()))
          .credentialsProvider(
              StaticCredentialsProvider.create(
                  AwsBasicCredentials.create(localstack.getAccessKey(), localstack.getSecretKey())))
          .forcePathStyle(true)
          .build();
    }

    @Bean
    @Primary
    S3Presigner localStackS3Presigner() {
      return S3Presigner.builder()
          .endpointOverride(localstack.getEndpoint())
          .region(Region.of(localstack.getRegion()))
          .credentialsProvider(
              StaticCredentialsProvider.create(
                  AwsBasicCredentials.create(localstack.getAccessKey(), localstack.getSecretKey())))
          .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
          .build();
    }
  }
}
