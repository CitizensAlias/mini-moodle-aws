package com.example.mini.moodle.aws.materials.access;

import com.example.mini.moodle.aws.user.UserService;
import com.example.mini.moodle.aws.user.models.User;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

/** Provides operations for saving, deleting, and finding user-material-access. */
@Service
public class UserMaterialAccessService {

  private final UserMaterialAccessRepository userMaterialAccessRepository;
  private final UserService userService;

  public UserMaterialAccessService(
      UserMaterialAccessRepository userMaterialAccessRepository, UserService userService) {
    this.userMaterialAccessRepository = userMaterialAccessRepository;
    this.userService = userService;
  }

  /**
   * Saves the specified user material access record.
   *
   * @param userMaterialAccess the user material access record to save
   */
  public void save(UserMaterialAccess userMaterialAccess) {
    Objects.requireNonNull(userMaterialAccess, "User-Material-Access object must not be null");
    Objects.requireNonNull(userMaterialAccess.getMaterialId(), "Material Id must not be null");
    Objects.requireNonNull(userMaterialAccess.getUserId(), "User Id must not be null");
    userMaterialAccessRepository.save(userMaterialAccess);
  }

  /**
   * Finds all user material access records associated with the specified user.
   *
   * @param userId the ID of the user
   * @return the user's material access records
   */
  public List<UserMaterialAccess> findByUserId(UUID userId) {
    if (ObjectUtils.isEmpty(userId)) {
      return new ArrayList<>();
    }
    return userMaterialAccessRepository.findByUserId(userId);
  }

  /**
   * Finds all user material access records associated with the specified material.
   *
   * @param materialId the ID of the material
   * @return the user's material access records
   */
  public List<UserMaterialAccess> findByMaterialId(UUID materialId) {
    if (ObjectUtils.isEmpty(materialId)) {
      return new ArrayList<>();
    }
    return userMaterialAccessRepository.findByMaterialId(materialId);
  }

  /**
   * Retrieves all user material access records.
   *
   * @return all user material access records
   */
  public List<UserMaterialAccess> findAll() {
    return userMaterialAccessRepository.findAll();
  }

  /**
   * Deletes the specified user material access record.
   *
   * @param userMaterialAccess the record to delete
   * @return {@code true} if the record was deleted; {@code false} otherwise
   */
  public boolean delete(UserMaterialAccess userMaterialAccess) {
    Objects.requireNonNull(userMaterialAccess, "User-Material-Access object must not be null");
    Objects.requireNonNull(userMaterialAccess.getMaterialId(), "Material Id must not be null");
    Objects.requireNonNull(userMaterialAccess.getUserId(), "User Id must not be null");

    if (findByUserId(userMaterialAccess.getUserId()).isEmpty()) {
      return false;
    }

    userMaterialAccessRepository.delete(userMaterialAccess);
    return true;
  }

  /**
   * Checks whether the specified user has access to the specified material.
   *
   * @param userId the UUID of the user
   * @param materialId the UUID of the material
   * @return {@code true} if the user has access to the material; {@code false} otherwise
   */
  public boolean hasAccess(UUID userId, UUID materialId) {
    Objects.requireNonNull(userId, "User-Id must not be null");
    Objects.requireNonNull(materialId, "Material Id must not be null");

    boolean isAdmin =
        userService
            .findByUserId(userId)
            .map(User::getAdmin)
            .map(Boolean.TRUE::equals)
            .orElse(false);
    if (isAdmin) {
      return true;
    }

    return userMaterialAccessRepository.hasAccess(userId, materialId);
  }

  /** Deletes all user material access records. */
  public void deleteAll() {
    userMaterialAccessRepository.deleteAll();
  }
}
