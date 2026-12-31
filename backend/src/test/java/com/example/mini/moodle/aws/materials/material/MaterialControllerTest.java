package com.example.mini.moodle.aws.materials.material;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.materials.access.UserMaterialAccess;
import com.example.mini.moodle.aws.materials.access.UserMaterialAccessService;
import com.example.mini.moodle.aws.materials.dto.request.MaterialCreateRequest;
import com.example.mini.moodle.aws.materials.dto.request.MaterialUpdateRequest;
import com.example.mini.moodle.aws.materials.dto.request.UserMaterialAccessRequest;
import com.example.mini.moodle.aws.materials.dto.response.MaterialListResponse;
import com.example.mini.moodle.aws.materials.dto.response.MaterialResponse;
import com.example.mini.moodle.aws.materials.dto.transformer.ImageMaterialResponseTransformer;
import com.example.mini.moodle.aws.materials.dto.transformer.TextMaterialResponseTransformer;
import com.example.mini.moodle.aws.materials.models.ImageMaterial;
import com.example.mini.moodle.aws.materials.models.Material;
import com.example.mini.moodle.aws.materials.models.MaterialType;
import com.example.mini.moodle.aws.materials.models.TextMaterial;
import com.example.mini.moodle.aws.s3.S3Service;
import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.dto.response.UserListResponse;
import com.example.mini.moodle.aws.user.models.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class MaterialControllerTest {

  private final UUID materialId = UUID.randomUUID();
  private final MaterialType materialType = MaterialType.TEXT;
  private final String displayName = UUID.randomUUID().toString();
  private final String description = UUID.randomUUID().toString();
  private final Instant createdAt = Instant.now();
  private final String content = UUID.randomUUID().toString();
  private final String s3ObjectKey = UUID.randomUUID().toString();
  private final String authorization = UUID.randomUUID().toString();
  private final boolean activeBucket = Boolean.FALSE;

  @Mock private MaterialService materialService;
  @Mock private UserService userService;
  @Mock private UserMaterialAccessService userMaterialAccessService;
  @Mock private S3Service s3Service;
  @InjectMocks private MaterialController materialController;

  private User testUser;
  private Material testMaterial;
  private TextMaterial testTextMaterial;
  private ImageMaterial testImageMaterial;
  private UserMaterialAccess userMaterialAccess;

  @BeforeEach
  void setup() {
    testMaterial =
        Material.builder()
            .materialId(materialId)
            .type(materialType)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .build();

    testTextMaterial =
        TextMaterial.builder()
            .materialId(materialId)
            .type(MaterialType.TEXT)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .content(content)
            .build();

    testImageMaterial =
        ImageMaterial.builder()
            .materialId(materialId)
            .type(MaterialType.IMAGE)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .s3ObjectKey(s3ObjectKey)
            .build();

    testUser =
        User.builder()
            .userId(UUID.randomUUID())
            .username("")
            .password(UUID.randomUUID().toString())
            .admin(Boolean.TRUE)
            .createdAt(Instant.now())
            .build();

    userMaterialAccess =
        UserMaterialAccess.builder()
            .userId(testUser.getUserId())
            .materialId(testMaterial.getMaterialId())
            .build();
  }

  @Test
  void successGetAll() {
    when(materialService.findAll()).thenReturn(List.of(testMaterial));
    when(materialService.findTextMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testTextMaterial));
    ResponseEntity<MaterialListResponse> responseEntity = materialController.all();
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity);
    assertNotNull(responseEntity.getBody());
    assertNotNull(responseEntity.getBody().materials());
    assertFalse(responseEntity.getBody().materials().isEmpty());
  }

  @Test
  void successGetAllImageMaterialFromS3AI() {
    testMaterial.setType(MaterialType.IMAGE);
    MaterialController controller =
        new MaterialController(
            materialService,
            userMaterialAccessService,
            userService,
            s3Service,
            String.valueOf(Boolean.TRUE));
    when(materialService.findAll()).thenReturn(List.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    when(s3Service.presignDownload(s3ObjectKey)).thenReturn(content);

    ResponseEntity<MaterialListResponse> responseEntity = controller.all();
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity.getBody());
    assertEquals(1, responseEntity.getBody().materials().size());
    assertEquals(content, responseEntity.getBody().materials().getFirst().content());
    verify(s3Service).presignDownload(s3ObjectKey);
  }

  @Test
  void failGetMaterialNoUser() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, null);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Missing or invalid token"), responseEntity.getBody());
  }

  @Test
  void failGetMaterialNoAccess() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId))
        .thenReturn(Boolean.FALSE);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, materialId);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("No permission to access material"), responseEntity.getBody());
  }

  @Test
  void failGetMaterialNullMaterialId() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), null)).thenReturn(Boolean.TRUE);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failGetMaterialNotFound() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId))
        .thenReturn(Boolean.TRUE);
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, materialId);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Material not found"), responseEntity.getBody());
  }

  @Test
  void successTextMaterialFound() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId))
        .thenReturn(Boolean.TRUE);
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findTextMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testTextMaterial));
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, materialId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        TextMaterialResponseTransformer.transform(testTextMaterial), responseEntity.getBody());
  }

  @Test
  void successImageMaterialFound() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId))
        .thenReturn(Boolean.TRUE);
    testMaterial.setType(MaterialType.IMAGE);
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    ResponseEntity<ApiResponse> responseEntity =
        materialController.getMaterial(authorization, materialId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        ImageMaterialResponseTransformer.transform(testImageMaterial), responseEntity.getBody());
  }

  @Test
  void successImageMaterialFoundFromS3AI() {
    testMaterial.setType(MaterialType.IMAGE);
    MaterialController controller =
        new MaterialController(
            materialService,
            userMaterialAccessService,
            userService,
            s3Service,
            String.valueOf(Boolean.TRUE));
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId))
        .thenReturn(Boolean.TRUE);
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    when(s3Service.presignDownload(s3ObjectKey)).thenReturn(content);

    ResponseEntity<ApiResponse> responseEntity = controller.getMaterial(authorization, materialId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    MaterialResponse materialResponse =
        assertInstanceOf(MaterialResponse.class, responseEntity.getBody());
    assertEquals(content, materialResponse.content());
    verify(s3Service).presignDownload(s3ObjectKey);
  }

  @Test
  void failDeleteMaterialNoMaterialId() {
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialEmptyBody() {
    ResponseEntity<ApiResponse> responseEntity = materialController.createMaterial(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialEmptyType() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(null, displayName, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialInvalidType() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            "failCreateMaterialInvalidType", displayName, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialEmptyDisplayName() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(materialType.name(), null, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialEmptyContent() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(materialType.name(), displayName, description, null);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void successCreateTextMaterial() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(TextMaterialResponseTransformer.transform(testTextMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    testTextMaterial.setMaterialId(null);
    testTextMaterial.setCreatedAt(null);
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            testTextMaterial.getType().name(),
            testTextMaterial.getDisplayName(),
            testTextMaterial.getDescription(),
            testTextMaterial.getContent());
    when(materialService.saveText(testTextMaterial)).thenReturn(materialId);

    ResponseEntity<ApiResponse> responseEntity = controller.createMaterial(materialCreateRequest);
    assertEquals(response, responseEntity);
  }

  @Test
  void successCreateImageMaterial() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(ImageMaterialResponseTransformer.transform(testImageMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    testImageMaterial.setMaterialId(null);
    testImageMaterial.setCreatedAt(null);
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            testImageMaterial.getType().name(),
            testImageMaterial.getDisplayName(),
            testImageMaterial.getDescription(),
            testImageMaterial.getS3ObjectKey());
    when(materialService.saveImage(testImageMaterial)).thenReturn(materialId);

    ResponseEntity<ApiResponse> responseEntity = controller.createMaterial(materialCreateRequest);
    assertEquals(response, responseEntity);
  }

  @Test
  void successCreateImageMaterialToS3AI() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(ImageMaterialResponseTransformer.transform(testImageMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(Boolean.TRUE)));
    doReturn(response).when(controller).findMaterial(materialId);

    testImageMaterial.setMaterialId(null);
    testImageMaterial.setCreatedAt(null);
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            testImageMaterial.getType().name(),
            testImageMaterial.getDisplayName(),
            testImageMaterial.getDescription(),
            testImageMaterial.getS3ObjectKey());
    when(s3Service.upload(null, materialCreateRequest.content()))
        .thenReturn(testImageMaterial.getS3ObjectKey());
    when(materialService.saveImage(testImageMaterial)).thenReturn(materialId);

    ResponseEntity<ApiResponse> responseEntity = controller.createMaterial(materialCreateRequest);
    assertEquals(response, responseEntity);
    verify(s3Service).upload(null, materialCreateRequest.content());
  }

  @Test
  void successCreateTextMaterialCaseInsensitiveAI() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(TextMaterialResponseTransformer.transform(testTextMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    testTextMaterial.setMaterialId(null);
    testTextMaterial.setCreatedAt(null);
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            "Text",
            testTextMaterial.getDisplayName(),
            testTextMaterial.getDescription(),
            testTextMaterial.getContent());
    when(materialService.saveText(testTextMaterial)).thenReturn(materialId);

    ResponseEntity<ApiResponse> responseEntity = controller.createMaterial(materialCreateRequest);
    assertEquals(response, responseEntity);
  }

  @Test
  void successCreateImageMaterialCaseInsensitiveAI() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(ImageMaterialResponseTransformer.transform(testImageMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    testImageMaterial.setMaterialId(null);
    testImageMaterial.setCreatedAt(null);
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(
            "Image",
            testImageMaterial.getDisplayName(),
            testImageMaterial.getDescription(),
            testImageMaterial.getS3ObjectKey());
    when(materialService.saveImage(testImageMaterial)).thenReturn(materialId);

    ResponseEntity<ApiResponse> responseEntity = controller.createMaterial(materialCreateRequest);
    assertEquals(response, responseEntity);
  }

  @Test
  void failUpdateMaterialEmptyBody() {
    ResponseEntity<ApiResponse> responseEntity =
        materialController.updateMaterial(null, materialId);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failUpdateMaterialEmptyDisplayName() {
    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(null, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.updateMaterial(materialUpdateRequest, materialId);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failUpdateMaterialEmptyContent() {
    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(displayName, description, null);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.updateMaterial(materialUpdateRequest, materialId);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failUpdateMaterialNoMaterialId() {
    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(displayName, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.updateMaterial(materialUpdateRequest, null);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Material not found"), responseEntity.getBody());
  }

  @Test
  void successUpdateTextMaterial() {
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(TextMaterialResponseTransformer.transform(testTextMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findTextMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testTextMaterial));

    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(displayName, description, content);
    ResponseEntity<ApiResponse> responseEntity =
        controller.updateMaterial(materialUpdateRequest, materialId);
    assertEquals(response, responseEntity);
  }

  @Test
  void successUpdateImageMaterial() {
    testMaterial.setType(MaterialType.IMAGE);
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(ImageMaterialResponseTransformer.transform(testImageMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(activeBucket)));
    doReturn(response).when(controller).findMaterial(materialId);

    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));

    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(displayName, description, s3ObjectKey);
    ResponseEntity<ApiResponse> responseEntity =
        controller.updateMaterial(materialUpdateRequest, materialId);
    assertEquals(response, responseEntity);
  }

  @Test
  void successUpdateImageMaterialToS3AI() {
    testMaterial.setType(MaterialType.IMAGE);
    ResponseEntity<ApiResponse> response =
        ResponseEntity.ok().body(ImageMaterialResponseTransformer.transform(testImageMaterial));
    MaterialController controller =
        spy(
            new MaterialController(
                materialService,
                userMaterialAccessService,
                userService,
                s3Service,
                String.valueOf(Boolean.TRUE)));
    doReturn(response).when(controller).findMaterial(materialId);

    String newS3ObjectKey = "files/" + UUID.randomUUID();
    MaterialUpdateRequest materialUpdateRequest =
        new MaterialUpdateRequest(displayName, description, content);
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    when(s3Service.upload(null, materialUpdateRequest.content())).thenReturn(newS3ObjectKey);

    ResponseEntity<ApiResponse> responseEntity =
        controller.updateMaterial(materialUpdateRequest, materialId);
    assertEquals(response, responseEntity);
    assertEquals(newS3ObjectKey, testImageMaterial.getS3ObjectKey());
    verify(s3Service).upload(null, materialUpdateRequest.content());
    var inOrder = inOrder(materialService, s3Service);
    inOrder.verify(materialService).saveImage(testImageMaterial);
    inOrder.verify(s3Service).delete(s3ObjectKey);
  }

  @Test
  void successUpdateImageMaterialKeepsS3ObjectAI() {
    testMaterial.setType(MaterialType.IMAGE);
    String presignedUrl = "https://bucket.s3.amazonaws.com/" + s3ObjectKey + "?X-Amz-Signature=abc";
    String newDisplayName = UUID.randomUUID().toString();
    MaterialController controller =
        new MaterialController(
            materialService,
            userMaterialAccessService,
            userService,
            s3Service,
            String.valueOf(Boolean.TRUE));
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    when(materialService.saveImage(testImageMaterial))
        .thenAnswer(invocation -> {
          ImageMaterial saved = invocation.getArgument(0);
          assertEquals(s3ObjectKey, saved.getS3ObjectKey());
          assertEquals(newDisplayName, saved.getDisplayName());
          return materialId;
        });
    when(s3Service.presignDownload(s3ObjectKey)).thenReturn(presignedUrl);

    ResponseEntity<ApiResponse> responseEntity =
        controller.updateMaterial(
            new MaterialUpdateRequest(newDisplayName, description, presignedUrl), materialId);

    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    verify(s3Service, never()).upload(any(), any());
    verify(s3Service, never()).delete(any());
  }

  @Test
  void failDeleteMaterialNoMaterialFound() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(materialId);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Material not found"), responseEntity.getBody());
  }

  @Test
  void successDeleteMaterial() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(materialId);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(materialService).delete(testMaterial);
  }

  @Test
  void successDeleteImageMaterialFromS3AI() {
    testMaterial.setType(MaterialType.IMAGE);
    MaterialController controller =
        new MaterialController(
            materialService,
            userMaterialAccessService,
            userService,
            s3Service,
            String.valueOf(Boolean.TRUE));
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));

    ResponseEntity<ApiResponse> responseEntity = controller.deleteMaterial(materialId);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    var inOrder = inOrder(materialService, s3Service);
    inOrder.verify(materialService).delete(testMaterial);
    inOrder.verify(s3Service).delete(s3ObjectKey);
  }

  @Test
  void successDeleteImageMaterialS3DeleteFailsAI() {
    testMaterial.setType(MaterialType.IMAGE);
    MaterialController controller =
        new MaterialController(
            materialService,
            userMaterialAccessService,
            userService,
            s3Service,
            String.valueOf(Boolean.TRUE));
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.findImageMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testImageMaterial));
    doThrow(new RuntimeException("S3 unavailable")).when(s3Service).delete(s3ObjectKey);

    ResponseEntity<ApiResponse> responseEntity = controller.deleteMaterial(materialId);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(materialService).delete(testMaterial);
  }

  @Test
  void failFindMyMaterials() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = materialController.findMyMaterials(authorization);
    assertEquals(HttpStatus.UNAUTHORIZED, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Missing or invalid token"), responseEntity.getBody());
  }

  @Test
  void successFindMyMaterials() {
    when(userService.findUserByAuthorization(authorization)).thenReturn(Optional.of(testUser));
    when(userMaterialAccessService.findByUserId(testUser.getUserId()))
        .thenReturn(List.of(userMaterialAccess));
    when(materialService.findByMaterialId(testMaterial.getMaterialId()))
        .thenReturn(Optional.of(testMaterial));
    when(materialService.findTextMaterialsByMaterials(List.of(testMaterial)))
        .thenReturn(List.of(testTextMaterial));

    ResponseEntity<ApiResponse> responseEntity = materialController.findMyMaterials(authorization);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity);
    assertNotNull(responseEntity.getBody());
    assertThat(responseEntity.getBody()).isInstanceOf(MaterialListResponse.class);
    MaterialListResponse materialListResponse = (MaterialListResponse) responseEntity.getBody();
    assertNotNull(materialListResponse.materials());
    assertFalse(materialListResponse.materials().isEmpty());
  }

  @Test
  void failUserByMaterialAccessNullMaterialId() {
    ResponseEntity<ApiResponse> responseEntity = materialController.access(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void successUserByMaterialAccess() {
    when(userMaterialAccessService.findByMaterialId(materialId))
        .thenReturn(List.of(userMaterialAccess));
    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.of(testUser));

    ResponseEntity<ApiResponse> responseEntity = materialController.access(materialId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity);
    assertNotNull(responseEntity.getBody());
    assertThat(responseEntity.getBody()).isInstanceOf(UserListResponse.class);
    UserListResponse userListResponse = (UserListResponse) responseEntity.getBody();
    assertNotNull(userListResponse.users());
    assertFalse(userListResponse.users().isEmpty());
  }

  @Test
  void failCreateAccessNoBody() {
    ResponseEntity<ApiResponse> responseEntity = materialController.createUserMaterialAccess(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateAccessNoUserId() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(null, materialId);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateAccessNoMaterialId() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), null);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateAccessNoUserFound() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), materialId);
    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("User not found"), responseEntity.getBody());
  }

  @Test
  void failCreateAccessNoMaterialFound() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), materialId);

    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.of(testUser));
    when(materialService.findByMaterialId(testMaterial.getMaterialId()))
        .thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Material not found"), responseEntity.getBody());
  }

  @Test
  void successCreateAccess() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), materialId);
    when(userService.findByUserId(testUser.getUserId())).thenReturn(Optional.of(testUser));
    when(materialService.findByMaterialId(testMaterial.getMaterialId()))
        .thenReturn(Optional.of(testMaterial));
    UserMaterialAccess userMaterialAccess =
        UserMaterialAccess.builder().userId(testUser.getUserId()).materialId(materialId).build();

    ResponseEntity<ApiResponse> responseEntity =
        materialController.createUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(userMaterialAccessService).save(userMaterialAccess);
  }

  @Test
  void failDeleteAccessNoBody() {
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteUserMaterialAccess(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failDeleteAccessNoUserId() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(null, materialId);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.deleteUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failDeleteAccessNoMaterialId() {
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), null);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.deleteUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failDeleteAccessNoAccessFound() {
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId)).thenReturn(false);
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), materialId);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.deleteUserMaterialAccess(userMaterialAccessCreateRequest);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Access not found"), responseEntity.getBody());
  }

  @Test
  void successDeleteAccess() {
    when(userMaterialAccessService.hasAccess(testUser.getUserId(), materialId)).thenReturn(true);
    UserMaterialAccessRequest userMaterialAccessCreateRequest =
        new UserMaterialAccessRequest(testUser.getUserId(), materialId);

    UserMaterialAccess userMaterialAccess =
        UserMaterialAccess.builder().userId(testUser.getUserId()).materialId(materialId).build();

    ResponseEntity<ApiResponse> responseEntity =
        materialController.deleteUserMaterialAccess(userMaterialAccessCreateRequest);

    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(userMaterialAccessService).delete(userMaterialAccess);
  }
}
