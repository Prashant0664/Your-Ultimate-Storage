package com.project.coordinator_service.Repository.MYSQL;

import com.project.coordinator_service.Entity.FileLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileLikeRepository extends JpaRepository<FileLike, Long> {

  /**
   * Find a like by fileId and userEmail.
   */
  Optional<FileLike> findByFileIdAndUserEmail(String fileId, String userEmail);

  /**
   * Check if a user has liked a file.
   */
  boolean existsByFileIdAndUserEmail(String fileId, String userEmail);

  /**
   * Count total likes for a file.
   */
  long countByFileId(String fileId);

  /**
   * Get all likes for a file.
   */
  List<FileLike> findByFileId(String fileId);

  /**
   * Get all files liked by a user.
   */
  List<FileLike> findByUserEmail(String userEmail);

  /**
   * Delete a like by fileId and userEmail.
   */
  void deleteByFileIdAndUserEmail(String fileId, String userEmail);
}
