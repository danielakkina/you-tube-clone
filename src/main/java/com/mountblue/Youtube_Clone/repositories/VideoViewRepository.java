package com.mountblue.Youtube_Clone.repositories;

import com.mountblue.Youtube_Clone.dto.VideoHistoryDTO;
import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.entities.VideoView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VideoViewRepository extends JpaRepository<VideoView, Long>
{
    Optional<VideoView> findByUserAndVideo(Users user, Video video);

    List<VideoView> findByUser(Users user);

    void deleteByVideoId(Long videoId);

    @Query("SELECT new com.mountblue.Youtube_Clone.dto.VideoHistoryDTO(v.id, v.title) " +
            "FROM VideoView vv JOIN vv.video v WHERE vv.user = :user")
    List<VideoHistoryDTO> findHistoryByUser(@Param("user") Users user);

}
