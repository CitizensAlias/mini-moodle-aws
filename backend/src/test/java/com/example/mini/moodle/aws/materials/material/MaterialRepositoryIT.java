package com.example.mini.moodle.aws.materials.material;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.example.mini.moodle.aws.materials.models.ImageMaterial;
import com.example.mini.moodle.aws.materials.models.Material;
import com.example.mini.moodle.aws.materials.models.MaterialType;
import com.example.mini.moodle.aws.materials.models.TextMaterial;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;

@Testcontainers
@SpringBootTest
public class MaterialRepositoryIT {

  @Container @ServiceConnection
  static PostgreSQLContainer postgreSQLContainer =
      new PostgreSQLContainer("postgres:18-alpine")
          .withCopyFileToContainer(
              MountableFile.forHostPath("../docker/database/init/01-init.sql"),
              "/docker-entrypoint-initdb.d/01-init.sql");

  private final MaterialType materialType = MaterialType.TEXT;
  private final String displayName = UUID.randomUUID().toString();
  private final String description = UUID.randomUUID().toString();
  private final Instant createdAt = Instant.now();
  private final String content = UUID.randomUUID().toString();
  private final String s3ObjectKey = UUID.randomUUID().toString();
  @Autowired JdbcTemplate jdbcTemplate;

  private MaterialRepository materialRepository;
  private Material testMaterial;
  private TextMaterial testTextMaterial;
  private ImageMaterial testImageMaterial;

  @BeforeEach
  void setup() {
    materialRepository = new MaterialRepository(jdbcTemplate);
    testMaterial =
        Material.builder()
            .type(materialType)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .build();

    testTextMaterial =
        TextMaterial.builder()
            .type(MaterialType.TEXT)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .content(content)
            .build();

    testImageMaterial =
        ImageMaterial.builder()
            .type(MaterialType.IMAGE)
            .displayName(displayName)
            .description(description)
            .createdAt(createdAt)
            .s3ObjectKey(s3ObjectKey)
            .build();
  }

  @Test
  void saveMaterialAndFindById() {
    UUID id = materialRepository.save(testMaterial);
    assertThat(materialRepository.findByMaterialId(id)).isPresent();
  }

  @Test
  void updateMaterialAndFind() {
    UUID id = materialRepository.save(testMaterial);
    Optional<Material> savedMaterial = materialRepository.findByMaterialId(id);
    Assertions.assertThat(savedMaterial).isPresent();
    savedMaterial.get().setDisplayName("updateMaterial");
    materialRepository.update(savedMaterial.get());
    Optional<Material> updateMaterial = materialRepository.findByMaterialId(id);
    Assertions.assertThat(updateMaterial).isPresent();
    assertEquals("updateMaterial", updateMaterial.get().getDisplayName());
  }

  @Test
  void rejectsToSaveMaterialWithNoData() {
    Material emptyMaterial = Material.builder().build();
    assertThatThrownBy(() -> materialRepository.save(emptyMaterial))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void rejectsToSaveMaterialWithNoType() {
    testMaterial.setType(null);
    assertThatThrownBy(() -> materialRepository.save(testMaterial))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void rejectsToSaveMaterialWithNoDisplayName() {
    testMaterial.setDisplayName(null);
    assertThatThrownBy(() -> materialRepository.save(testMaterial))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  void saveTextAndFind() {
    UUID id = materialRepository.saveText(testTextMaterial);
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isPresent();
    Assertions.assertThat(materialRepository.findTextMaterialsByMaterials(List.of(material.get())))
        .isNotEmpty();
  }

  @Test
  void updateTextAndFind() {
    UUID id = materialRepository.saveText(testTextMaterial);
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isPresent();

    List<TextMaterial> textMaterials =
        materialRepository.findTextMaterialsByMaterials(List.of(material.get()));
    Assertions.assertThat(textMaterials).isNotEmpty();
    TextMaterial textMaterial = textMaterials.getFirst();
    String newContent = UUID.randomUUID().toString();
    textMaterial.setContent(newContent);
    materialRepository.updateText(textMaterial);

    textMaterials = materialRepository.findTextMaterialsByMaterials(List.of(material.get()));
    Assertions.assertThat(textMaterials).isNotEmpty();
    textMaterial = textMaterials.getFirst();
    assertEquals(newContent, textMaterial.getContent());
  }

  @Test
  void saveImageAndFind() {
    UUID id = materialRepository.saveImage(testImageMaterial);
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isPresent();
    Assertions.assertThat(materialRepository.findImageMaterialsByMaterials(List.of(material.get())))
        .isNotEmpty();
  }

  @Test
  void updateImageAndFind() {
    UUID id = materialRepository.saveImage(testImageMaterial);
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isPresent();

    List<ImageMaterial> imageMaterials =
        materialRepository.findImageMaterialsByMaterials(List.of(material.get()));
    Assertions.assertThat(imageMaterials).isNotEmpty();
    ImageMaterial imageMaterial = imageMaterials.getFirst();
    String newS3ObjectKey = UUID.randomUUID().toString();
    imageMaterial.setS3ObjectKey(newS3ObjectKey);
    materialRepository.updateImage(imageMaterial);

    imageMaterials = materialRepository.findImageMaterialsByMaterials(List.of(material.get()));
    Assertions.assertThat(imageMaterials).isNotEmpty();
    imageMaterial = imageMaterials.getFirst();
    assertEquals(newS3ObjectKey, imageMaterial.getS3ObjectKey());
  }

  @Test
  void findsEmptyByNullMaterialId() {
    assertEquals(Optional.empty(), materialRepository.findByMaterialId(null));
  }

  @Test
  void findsEmptyForUnknownMaterialId() {
    Assertions.assertThat(materialRepository.findByMaterialId(UUID.randomUUID())).isEmpty();
  }

  @Test
  void findAllMaterials() {
    materialRepository.deleteAll();
    materialRepository.save(testMaterial);
    materialRepository.save(testMaterial);
    materialRepository.save(testMaterial);
    Assertions.assertThat(materialRepository.findAll()).hasSize(3);
  }

  @Test
  void deleteTextMaterialById() {
    UUID id = materialRepository.saveText(testTextMaterial);
    Optional<Material> foundByMaterialId = materialRepository.findByMaterialId(id);
    Assertions.assertThat(foundByMaterialId).isPresent();
    materialRepository.delete(foundByMaterialId.get());
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isEmpty();
  }

  @Test
  void deleteImageMaterialById() {
    UUID id = materialRepository.saveImage(testImageMaterial);
    Optional<Material> foundByMaterialId = materialRepository.findByMaterialId(id);
    Assertions.assertThat(foundByMaterialId).isPresent();
    materialRepository.delete(foundByMaterialId.get());
    Optional<Material> material = materialRepository.findByMaterialId(id);
    Assertions.assertThat(material).isEmpty();
  }

  @Test
  void deleteNotExistingMaterial() {
    assertThatThrownBy(() -> materialRepository.delete(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteAllMaterialsEmptyResult() {
    materialRepository.save(testMaterial);
    Assertions.assertThat(materialRepository.findAll()).isNotEmpty();
    materialRepository.deleteAll();
    Assertions.assertThat(materialRepository.findAll()).isEmpty();
  }
}
