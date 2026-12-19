package com.example.mini.moodle.aws.materials.material;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.mini.moodle.aws.materials.MaterialType;
import jakarta.validation.ValidationException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class MaterialServiceTest {

  private final UUID materialId = UUID.randomUUID();
  private final MaterialType materialType = MaterialType.TEXT;
  private final String displayName = UUID.randomUUID().toString();
  private final String description = UUID.randomUUID().toString();
  private final Instant createdAt = Instant.now();

  @Mock private MaterialRepository materialRepository;
  @InjectMocks private MaterialService materialService;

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
  void saveMaterial() {
    testMaterial.setMaterialId(null);
    materialService.save(testMaterial);
    verify(materialRepository).save(testMaterial);
  }

  @Test
  void updateMaterial() {
    materialService.save(testMaterial);
    verify(materialRepository).update(testMaterial);
  }

  @Test
  void saveNullMaterial() {
    assertThatThrownBy(() -> materialService.save(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void saveMaterialWithoutType() {
    testMaterial.setType(null);
    assertThatThrownBy(() -> materialService.save(testMaterial))
        .isInstanceOf(ValidationException.class);
  }

  @Test
  void saveMaterialWithoutDisplayName() {
    testMaterial.setDisplayName(null);
    assertThatThrownBy(() -> materialService.save(testMaterial))
        .isInstanceOf(ValidationException.class);
  }

  @Test
  void saveMaterialWithNullCreateAt() {
    testMaterial.setMaterialId(null);
    testMaterial.setCreatedAt(null);
    materialService.save(testMaterial);
    ArgumentCaptor<Material> captor = ArgumentCaptor.forClass(Material.class);
    verify(materialRepository).save(captor.capture());
    assertNotNull(captor.getValue().getCreatedAt());
  }

  @Test
  void findMaterialByMaterialId() {
    when(materialService.findByMaterialId(testMaterial.getMaterialId()))
        .thenReturn(Optional.ofNullable(testMaterial));
    assertThat(materialService.findByMaterialId(testMaterial.getMaterialId())).isPresent();
    verify(materialRepository).findByMaterialId(testMaterial.getMaterialId());
  }

  @Test
  void findsEmptyForUnknownMaterial() {
    assertThat(materialService.findByMaterialId(UUID.randomUUID())).isEmpty();
  }

  @Test
  void findsEmptyByNullMaterialId() {
    assertEquals(Optional.empty(), materialService.findByMaterialId(null));
  }

  @Test
  void findAll() {
    materialService.findAll();
    verify(materialRepository).findAll();
  }

  @Test
  void deleteMaterialById() {
    when(materialService.findByMaterialId(testMaterial.getMaterialId()))
        .thenReturn(Optional.ofNullable(testMaterial));
    assertThat(materialService.delete(testMaterial)).isTrue();
    verify(materialRepository).delete(testMaterial);
  }

  @Test
  void deleteNullMaterial() {
    assertThatThrownBy(() -> materialService.delete(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void deleteMaterialWithNoExistingMaterial() {
    assertThat(materialService.delete(testMaterial)).isFalse();
  }

  @Test
  void deleteAll() {
    materialService.deleteAll();
    verify(materialRepository).deleteAll();
  }
}
