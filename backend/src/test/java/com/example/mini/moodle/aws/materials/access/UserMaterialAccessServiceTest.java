package com.example.mini.moodle.aws.materials.access;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doReturn;

import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.models.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class UserMaterialAccessServiceTest {

  private final UUID userId = UUID.randomUUID();
  private final UUID materialId = UUID.randomUUID();

  @Mock private UserMaterialAccessRepository userMaterialAccessRepository;
  @Mock private UserService userService;
  @InjectMocks private UserMaterialAccessService userMaterialAccessService;

  private UserMaterialAccess userMaterialAccess;

  @BeforeEach
  void setup() {
    userMaterialAccess = UserMaterialAccess.builder().userId(userId).materialId(materialId).build();
  }

  @Test
  void successSave() {
    userMaterialAccessService.save(userMaterialAccess);
    verify(userMaterialAccessRepository).save(userMaterialAccess);
  }

  @Test
  void failSaveNullObject() {
    assertThatThrownBy(() -> userMaterialAccessService.save(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failSaveNullUserId() {
    userMaterialAccess.setUserId(null);
    assertThatThrownBy(() -> userMaterialAccessService.save(userMaterialAccess))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failSaveNullMaterialId() {
    userMaterialAccess.setMaterialId(null);
    assertThatThrownBy(() -> userMaterialAccessService.save(userMaterialAccess))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void emptyListForMissingUserid() {
    assertEquals(new ArrayList<>(), userMaterialAccessService.findByUserId(null));
  }

  @Test
  void successFindByUserId() {
    userMaterialAccessService.findByUserId(userId);
    verify(userMaterialAccessRepository).findByUserId(userId);
  }

  @Test
  void emptyListForMissingMaterialId() {
    assertEquals(new ArrayList<>(), userMaterialAccessService.findByMaterialId(null));
  }

  @Test
  void successFindByMaterialId() {
    userMaterialAccessService.findByMaterialId(userId);
    verify(userMaterialAccessRepository).findByMaterialId(userId);
  }

  @Test
  void failDeleteNullObject() {
    assertThatThrownBy(() -> userMaterialAccessService.delete(null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failDeleteNullUserId() {
    userMaterialAccess.setUserId(null);
    assertThatThrownBy(() -> userMaterialAccessService.delete(userMaterialAccess))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failDeleteNullMaterialId() {
    userMaterialAccess.setMaterialId(null);
    assertThatThrownBy(() -> userMaterialAccessService.delete(userMaterialAccess))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failDeleteForUnknownUserId() {
    UserMaterialAccessService service =
        spy(new UserMaterialAccessService(userMaterialAccessRepository, userService));
    doReturn(new ArrayList<>()).when(service).findByUserId(userId);
    assertThat(service.delete(userMaterialAccess)).isFalse();
  }

  @Test
  void successDelete() {
    UserMaterialAccessService service =
        spy(new UserMaterialAccessService(userMaterialAccessRepository, userService));
    doReturn(List.of(userMaterialAccess)).when(service).findByUserId(userId);
    assertThat(service.delete(userMaterialAccess)).isTrue();
    verify(userMaterialAccessRepository).delete(userMaterialAccess);
  }

  @Test
  void failHasAccessNullUserId() {
    assertThatThrownBy(() -> userMaterialAccessService.hasAccess(null, materialId))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void failHasAccessNullMaterialId() {
    assertThatThrownBy(() -> userMaterialAccessService.hasAccess(userId, null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void successHasAccess() {
    userMaterialAccessService.hasAccess(userId, materialId);
    verify(userMaterialAccessRepository).hasAccess(userId, materialId);
  }

  @Test
  void successHasAccessAsAdminAI() {
    User adminUser = User.builder().userId(userId).admin(Boolean.TRUE).build();
    when(userService.findByUserId(userId)).thenReturn(Optional.of(adminUser));

    assertThat(userMaterialAccessService.hasAccess(userId, materialId)).isTrue();
    verify(userMaterialAccessRepository, never()).hasAccess(userId, materialId);
  }

  @Test
  void successHasAccessAsNonAdminAI() {
    User regularUser = User.builder().userId(userId).admin(Boolean.FALSE).build();
    when(userService.findByUserId(userId)).thenReturn(Optional.of(regularUser));
    when(userMaterialAccessRepository.hasAccess(userId, materialId)).thenReturn(true);

    assertThat(userMaterialAccessService.hasAccess(userId, materialId)).isTrue();
    verify(userMaterialAccessRepository).hasAccess(userId, materialId);
  }

  @Test
  void findAll() {
    userMaterialAccessService.findAll();
    verify(userMaterialAccessRepository).findAll();
  }

  @Test
  void deleteAll() {
    userMaterialAccessService.deleteAll();
    verify(userMaterialAccessRepository).deleteAll();
  }
}
