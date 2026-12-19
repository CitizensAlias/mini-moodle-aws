package com.example.mini.moodle.aws.materials.material;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.materials.MaterialType;
import com.example.mini.moodle.aws.materials.material.dto.request.MaterialCreateRequest;
import com.example.mini.moodle.aws.materials.material.dto.response.MaterialListResponse;
import com.example.mini.moodle.aws.materials.material.dto.response.MaterialResponse;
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

  @Mock private MaterialService materialService;
  @InjectMocks private MaterialController materialController;

  private Material testMaterial;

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
  }

  @Test
  void successGetAll() {
    when(materialService.findAll()).thenReturn(List.of(testMaterial));
    ResponseEntity<MaterialListResponse> responseEntity = materialController.all();
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertNotNull(responseEntity);
    assertNotNull(responseEntity.getBody());
    assertNotNull(responseEntity.getBody().materials());
    assertFalse(responseEntity.getBody().materials().isEmpty());
  }

  @Test
  void failMaterialNullMaterialId() {
    ResponseEntity<ApiResponse> responseEntity = materialController.getMaterial(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failMaterialNotFound() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = materialController.getMaterial(materialId);
    assertEquals(HttpStatus.NOT_FOUND, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Material not found"), responseEntity.getBody());
  }

  @Test
  void successMaterialFound() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    ResponseEntity<ApiResponse> responseEntity = materialController.getMaterial(materialId);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        new MaterialResponse(
            testMaterial.getMaterialId(),
            testMaterial.getType().name(),
            testMaterial.getDisplayName(),
            testMaterial.getDescription(),
            testMaterial.getCreatedAt()),
        responseEntity.getBody());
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
        new MaterialCreateRequest(null, displayName, description);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialInvalidType() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest("failCreateMaterialInvalidType", displayName, description);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialEmptyDisplayName() {
    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(materialType.name(), null, description);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
  }

  @Test
  void failCreateMaterialFailSaveMaterial() {
    Material material =
        Material.builder()
            .type(materialType)
            .displayName(displayName)
            .description(description)
            .build();

    when(materialService.save(material)).thenReturn(null);
    when(materialService.findByMaterialId(null)).thenReturn(Optional.empty());

    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(materialType.name(), displayName, description);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid values"), responseEntity.getBody());
    verify(materialService).save(material);
  }

  @Test
  void successCreateMaterial() {
    Material material =
        (Material)
            Material.builder()
                .type(materialType)
                .displayName(displayName)
                .description(description)
                .build();

    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    when(materialService.save(material)).thenReturn(testMaterial.getMaterialId());

    MaterialCreateRequest materialCreateRequest =
        new MaterialCreateRequest(materialType.name(), displayName, description);
    ResponseEntity<ApiResponse> responseEntity =
        materialController.createMaterial(materialCreateRequest);
    assertEquals(HttpStatus.OK, responseEntity.getStatusCode());
    assertEquals(
        new MaterialResponse(
            testMaterial.getMaterialId(),
            testMaterial.getType().name(),
            testMaterial.getDisplayName(),
            testMaterial.getDescription(),
            testMaterial.getCreatedAt()),
        responseEntity.getBody());

    Material saveMaterial =
        Material.builder()
            .type(MaterialType.TEXT)
            .displayName(displayName)
            .description(description)
            .build();
    verify(materialService).save(saveMaterial);
  }

  @Test
  void failDeleteMaterialNoMaterialId() {
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(null);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void failDeleteMaterialNoMaterialFound() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.empty());
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(materialId);
    assertEquals(HttpStatus.BAD_REQUEST, responseEntity.getStatusCode());
    assertEquals(new ErrorResponse("Malformed body or invalid UUID"), responseEntity.getBody());
  }

  @Test
  void successDeleteMaterial() {
    when(materialService.findByMaterialId(materialId)).thenReturn(Optional.of(testMaterial));
    ResponseEntity<ApiResponse> responseEntity = materialController.deleteMaterial(materialId);
    assertEquals(HttpStatus.NO_CONTENT, responseEntity.getStatusCode());
    verify(materialService).delete(testMaterial);
  }
}
