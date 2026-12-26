package com.example.mini.moodle.aws.materials.material;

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
import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.dto.response.UserListResponse;
import com.example.mini.moodle.aws.user.dto.response.UserResponse;
import com.example.mini.moodle.aws.user.models.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST controller for handling material requests. */
@RestController
@RequestMapping("/api/materials")
public class MaterialController {

  private final MaterialService materialService;
  private final UserMaterialAccessService userMaterialAccessService;
  private final UserService userService;

  /**
   * Constructs a {@code MaterialController} with the required services.
   *
   * @param materialService service for managing materials
   * @param userMaterialAccessService service for managing user access to materials
   * @param userService service for managing user-related operations
   */
  public MaterialController(
      MaterialService materialService,
      UserMaterialAccessService userMaterialAccessService,
      UserService userService) {
    this.materialService = materialService;
    this.userMaterialAccessService = userMaterialAccessService;
    this.userService = userService;
  }

  /**
   * Retrieves the list of materials.
   *
   * @return a response containing the materials
   */
  @GetMapping()
  public ResponseEntity<MaterialListResponse> all() {
    List<Material> materials = materialService.findAll();
    return ResponseEntity.ok().body(createMaterialResponse(materials));
  }

  /**
   * Retrieves a material by their ID.
   *
   * @param materialId the ID of the material to retrieve
   * @return a response containing the material details
   */
  @GetMapping("/{materialId}")
  public ResponseEntity<ApiResponse> getMaterial(
      @RequestHeader("Authorization") String authorization, @PathVariable UUID materialId) {
    Optional<User> userOptional = userService.findUserByAuthorization(authorization);
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("Missing or invalid token"));
    }

    User user = userOptional.get();
    boolean hasAccess = userMaterialAccessService.hasAccess(user.getUserId(), materialId);
    if (!hasAccess) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("No permission to access material"));
    }

    return findMaterial(materialId);
  }

  /**
   * Creates a material.
   *
   * @param materialCreateRequest the details of the material to create
   * @return a response containing the result of the operation
   */
  @PostMapping()
  public ResponseEntity<ApiResponse> createMaterial(
      @RequestBody MaterialCreateRequest materialCreateRequest) {
    if (ObjectUtils.isEmpty(materialCreateRequest)
        || ObjectUtils.isEmpty(materialCreateRequest.materialType())
        || ObjectUtils.isEmpty(materialCreateRequest.content())
        || ObjectUtils.isEmpty(materialCreateRequest.displayName())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    MaterialType parsedMaterialType;
    try {
      parsedMaterialType =
          MaterialType.valueOf(
              materialCreateRequest.materialType().trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException unused) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    if (parsedMaterialType == MaterialType.TEXT) {
      TextMaterial textMaterial =
          TextMaterial.builder()
              .type(parsedMaterialType)
              .displayName(materialCreateRequest.displayName())
              .description(materialCreateRequest.description())
              .content(materialCreateRequest.content())
              .build();
      UUID id = materialService.saveText(textMaterial);
      return findMaterial(id);
    } else {
      ImageMaterial imageMaterial =
          ImageMaterial.builder()
              .type(parsedMaterialType)
              .displayName(materialCreateRequest.displayName())
              .description(materialCreateRequest.description())
              .s3ObjectKey(materialCreateRequest.content())
              .build();
      UUID id = materialService.saveImage(imageMaterial);
      return findMaterial(id);
    }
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
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Material not found"));
    }

    materialService.delete(materialOptional.get());
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Updates a material with the supplied details.
   *
   * @param materialUpdateRequest the updated material details
   * @param materialId the identifier of the material to update
   * @return an HTTP response describing the result of the update
   */
  @PutMapping("/{materialId}")
  public ResponseEntity<ApiResponse> updateMaterial(
      @RequestBody MaterialUpdateRequest materialUpdateRequest, @PathVariable UUID materialId) {
    if (ObjectUtils.isEmpty(materialUpdateRequest)
        || ObjectUtils.isEmpty(materialUpdateRequest.displayName())
        || ObjectUtils.isEmpty(materialUpdateRequest.content())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    Optional<Material> materialOptional = materialService.findByMaterialId(materialId);
    if (materialOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Material not found"));
    }

    Material material = materialOptional.get();
    if (material.getType().equals(MaterialType.TEXT)) {
      TextMaterial textMaterial =
          materialService.findTextMaterialsByMaterials(List.of(material)).getFirst();
      textMaterial.setDisplayName(materialUpdateRequest.displayName());
      textMaterial.setDescription(materialUpdateRequest.description());
      textMaterial.setContent(materialUpdateRequest.content());
      materialService.saveText(textMaterial);
    } else {
      ImageMaterial imageMaterial =
          materialService.findImageMaterialsByMaterials(List.of(material)).getFirst();
      imageMaterial.setDisplayName(materialUpdateRequest.displayName());
      imageMaterial.setDescription(materialUpdateRequest.description());
      imageMaterial.setS3ObjectKey(materialUpdateRequest.content());
      materialService.saveImage(imageMaterial);
    }

    return findMaterial(materialId);
  }

  /**
   * Retrieves the materials available to the authenticated user.
   *
   * @param authorization the authorization header containing the user's credentials
   * @return an HTTP response containing the user's materials
   */
  @GetMapping("/me")
  public ResponseEntity<ApiResponse> findMyMaterials(
      @RequestHeader("Authorization") String authorization) {
    Optional<User> userOptional = userService.findUserByAuthorization(authorization);
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(new ErrorResponse("Missing or invalid token"));
    }

    User user = userOptional.get();
    List<UserMaterialAccess> userMaterialAccesses =
        userMaterialAccessService.findByUserId(user.getUserId());
    List<Material> materials =
        userMaterialAccesses.stream()
            .map(UserMaterialAccess::getMaterialId)
            .map(materialService::findByMaterialId)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
    return ResponseEntity.ok().body(createMaterialResponse(materials));
  }

  /**
   * Handles a request to access a material.
   *
   * @param materialId the identifier of the material to access
   * @return an HTTP response containing the result of the access request
   */
  @GetMapping("/{materialId}/access")
  public ResponseEntity<ApiResponse> access(@PathVariable UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    List<UserMaterialAccess> userMaterialAccesses =
        userMaterialAccessService.findByMaterialId(materialId);
    return ResponseEntity.ok()
        .body(
            new UserListResponse(
                userMaterialAccesses.stream()
                    .map(UserMaterialAccess::getUserId)
                    .map(userService::findByUserId)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .map(user ->
                        new UserResponse(
                            user.getUserId(),
                            user.getUsername(),
                            user.getAdmin(),
                            user.getCreatedAt()))
                    .toList()));
  }

  /**
   * Grants a user access to a material.
   *
   * @param userMaterialAccessCreateRequest the request containing the user and material access
   *     details
   * @return an HTTP response describing the result of the access creation
   */
  @PostMapping("/access")
  public ResponseEntity<ApiResponse> createUserMaterialAccess(
      @RequestBody UserMaterialAccessRequest userMaterialAccessCreateRequest) {
    if (ObjectUtils.isEmpty(userMaterialAccessCreateRequest)
        || ObjectUtils.isEmpty(userMaterialAccessCreateRequest.userId())
        || ObjectUtils.isEmpty(userMaterialAccessCreateRequest.materialId())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    Optional<User> userOptional =
        userService.findByUserId(userMaterialAccessCreateRequest.userId());
    if (userOptional.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse("User not found"));
    }

    Optional<Material> materialOptions =
        materialService.findByMaterialId(userMaterialAccessCreateRequest.materialId());
    if (materialOptions.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Material not found"));
    }

    UserMaterialAccess userMaterialAccess =
        UserMaterialAccess.builder()
            .userId(userMaterialAccessCreateRequest.userId())
            .materialId(userMaterialAccessCreateRequest.materialId())
            .build();
    userMaterialAccessService.save(userMaterialAccess);

    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Deletes a user's access to a material.
   *
   * @param userMaterialAccessCreateRequest the request containing the user and material access
   *     details
   * @return an HTTP response describing the result of the deletion
   */
  @DeleteMapping("/access")
  public ResponseEntity<ApiResponse> deleteUserMaterialAccess(
      @RequestBody UserMaterialAccessRequest userMaterialAccessCreateRequest) {
    if (ObjectUtils.isEmpty(userMaterialAccessCreateRequest)
        || ObjectUtils.isEmpty(userMaterialAccessCreateRequest.userId())
        || ObjectUtils.isEmpty(userMaterialAccessCreateRequest.materialId())) {
      return ResponseEntity.badRequest()
          .body(new ErrorResponse("Malformed body or invalid values"));
    }

    boolean hasAccess =
        userMaterialAccessService.hasAccess(
            userMaterialAccessCreateRequest.userId(), userMaterialAccessCreateRequest.materialId());
    if (!hasAccess) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Access not found"));
    }

    UserMaterialAccess userMaterialAccess =
        UserMaterialAccess.builder()
            .userId(userMaterialAccessCreateRequest.userId())
            .materialId(userMaterialAccessCreateRequest.materialId())
            .build();

    userMaterialAccessService.delete(userMaterialAccess);
    return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
  }

  /**
   * Finds a material by its identifier and creates an HTTP response for it.
   *
   * @param materialId the identifier of the material to find
   * @return an HTTP response containing the API response for the material
   */
  public ResponseEntity<ApiResponse> findMaterial(UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return ResponseEntity.badRequest().body(new ErrorResponse("Malformed body or invalid UUID"));
    }

    Optional<Material> materialOptions = materialService.findByMaterialId(materialId);
    if (materialOptions.isEmpty()) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(new ErrorResponse("Material not found"));
    }

    Material material = materialOptions.get();
    MaterialResponse response;
    if (material.getType().equals(MaterialType.TEXT)) {
      response =
          TextMaterialResponseTransformer.transform(
              materialService.findTextMaterialsByMaterials(List.of(material)).getFirst());
    } else {
      response =
          ImageMaterialResponseTransformer.transform(
              materialService.findImageMaterialsByMaterials(List.of(material)).getFirst());
    }

    return ResponseEntity.ok().body(response);
  }

  /**
   * Creates an API response containing the supplied materials.
   *
   * @param materials the materials to include in the response
   * @return an HTTP response containing an {@link MaterialListResponse} with the materials
   */
  private MaterialListResponse createMaterialResponse(List<Material> materials) {
    Map<MaterialType, List<Material>> materialMap =
        materials.stream().collect(Collectors.groupingBy(Material::getType));

    List<MaterialResponse> responseMaterials = new ArrayList<>();
    responseMaterials.addAll(
        materialService
            .findTextMaterialsByMaterials(
                materialMap.getOrDefault(MaterialType.TEXT, new ArrayList<>()))
            .stream()
            .map(TextMaterialResponseTransformer::transform)
            .toList());

    responseMaterials.addAll(
        materialService
            .findImageMaterialsByMaterials(
                materialMap.getOrDefault(MaterialType.IMAGE, new ArrayList<>()))
            .stream()
            .map(ImageMaterialResponseTransformer::transform)
            .toList());

    return new MaterialListResponse(responseMaterials);
  }
}
