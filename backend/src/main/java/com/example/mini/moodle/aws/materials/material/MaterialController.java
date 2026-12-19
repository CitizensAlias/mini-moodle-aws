package com.example.mini.moodle.aws.materials.material;

import com.example.mini.moodle.aws.dto.ApiResponse;
import com.example.mini.moodle.aws.dto.ErrorResponse;
import com.example.mini.moodle.aws.materials.MaterialType;
import com.example.mini.moodle.aws.materials.material.dto.request.MaterialCreateRequest;
import com.example.mini.moodle.aws.materials.material.dto.response.MaterialListResponse;
import com.example.mini.moodle.aws.materials.material.dto.response.MaterialResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for handling material requests. */
@RestController
@RequestMapping("/api/materials")
public class MaterialController {

  private final MaterialService materialService;

  public MaterialController(MaterialService materialService) {
    this.materialService = materialService;
  }

  /**
   * Retrieves the list of materials.
   *
   * @return a response containing the materials
   */
  @GetMapping("/all")
  public ResponseEntity<MaterialListResponse> all() {
    List<Material> materials = materialService.findAll();
    List<MaterialResponse> materialResponses =
        materials.stream()
            .map(material ->
                new MaterialResponse(
                    material.getMaterialId(),
                    material.getType().name(),
                    material.getDisplayName(),
                    material.getDescription(),
                    material.getCreatedAt()))
            .toList();
    return ResponseEntity.ok().body(new MaterialListResponse(materialResponses));
  }

  /**
   * Retrieves a material by their ID.
   *
   * @param materialId the ID of the material to retrieve
   * @return a response containing the material details
   */
  @GetMapping("/{materialId}")
  public ResponseEntity<ApiResponse> getMaterial(@PathVariable UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    Optional<Material> materialOptions = materialService.findByMaterialId(materialId);
    if (materialOptions.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Material not found"));
    }

    Material material = materialOptions.get();
    return ResponseEntity.ok()
        .body(
            new MaterialResponse(
                material.getMaterialId(),
                material.getType().name(),
                material.getDisplayName(),
                material.getDescription(),
                material.getCreatedAt()));
  }

  /**
   * Creates a material.
   *
   * @param materialCreateRequest the details of the material to create
   * @return a response containing the result of the operation
   */
  @PostMapping("/")
  public ResponseEntity<ApiResponse> createMaterial(
      @RequestBody MaterialCreateRequest materialCreateRequest) {
    if (ObjectUtils.isEmpty(materialCreateRequest)
        || ObjectUtils.isEmpty(materialCreateRequest.type())
        || ObjectUtils.isEmpty(materialCreateRequest.displayName())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    try {
      MaterialType.valueOf(materialCreateRequest.type());
    } catch (IllegalArgumentException unused) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    Material material =
        Material.builder()
            .type(MaterialType.valueOf(materialCreateRequest.type()))
            .displayName(materialCreateRequest.displayName())
            .description(materialCreateRequest.description())
            .build();

    UUID id = materialService.save(material);
    Optional<Material> savedMaterial = materialService.findByMaterialId(id);

    if (savedMaterial.isEmpty()) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    material = savedMaterial.get();
    return ResponseEntity.ok()
        .body(
            new MaterialResponse(
                material.getMaterialId(),
                material.getType().name(),
                material.getDisplayName(),
                material.getDescription(),
                material.getCreatedAt()));
  }

  /**
   * Deletes a material by their ID.
   *
   * @param materialId the ID of the material to delete
   * @return a response containing the result of the deletion
   */
  @DeleteMapping("/{materialId}")
  public ResponseEntity<ApiResponse> deleteMaterial(@PathVariable UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    Optional<Material> materialOptional = materialService.findByMaterialId(materialId);
    if (materialOptional.isEmpty()) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    materialService.delete(materialOptional.get());
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }
}
