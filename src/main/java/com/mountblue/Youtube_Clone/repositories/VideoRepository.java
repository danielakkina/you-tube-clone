package com.mountblue.Youtube_Clone.repositories;

import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long>
{
    Optional<Video> findById(Long id);

    @Query("SELECT v.id, v.title, v.description, v.uploadedBy.username FROM Video v WHERE v.category = :category ORDER BY v.uploadedAt DESC")
    List<Object[]> findVideosByCategory(@Param("category") String category);


    @Query("SELECT v.id, v.title, v.description, v.uploadedBy.username " +
            "FROM Video v " +
            "WHERE LOWER(v.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(v.description) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            "LOWER(v.uploadedBy.username) LIKE LOWER(CONCAT('%', :query, '%')) " +
            "ORDER BY v.uploadedAt DESC")
    List<Object[]> searchVideos(@Param("query") String query);

    @Transactional
    @Modifying
    @Query("UPDATE Video v SET v.likeCount = v.likeCount + 1 WHERE v.id = :videoId")
    void incrementLikeCount(@Param("videoId") Long videoId);

    @Transactional
    @Modifying
    @Query("UPDATE Video v SET v.likeCount = v.likeCount - 1 WHERE v.id = :videoId")
    void decrementLikeCount(@Param("videoId") Long videoId);

    @Transactional
    @Modifying
    @Query("UPDATE Video v SET v.dislikeCount = v.dislikeCount + 1 WHERE v.id = :videoId")
    void incrementDisLikeCount(@Param("videoId") Long videoId);

    @Transactional
    @Modifying
    @Query("UPDATE Video v SET v.dislikeCount = v.dislikeCount - 1 WHERE v.id = :videoId")
    void decrementDisLikeCount(@Param("videoId") Long videoId);

    @Query("SELECT v.uploadedBy FROM Video v WHERE v.id = :videoId")
    Users findUploadedByByVideoId(@Param("videoId") Long videoId);

    @Query("SELECT v.id, v.title, v.description, v.uploadedBy.username FROM Video v WHERE v.uploadedBy.id = :userId")
    List<Object[]> findAllByUserId(@Param("userId") Long userId);

    @Query("SELECT v.id, v.title, v.description, v.uploadedBy.username " +
            "FROM Video v WHERE v.id IN :videoIds")
    List<Object[]> findVideosByIds(@Param("videoIds") List<Long> videoIds);


}
