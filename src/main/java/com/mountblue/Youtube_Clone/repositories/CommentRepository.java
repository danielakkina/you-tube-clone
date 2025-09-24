package com.mountblue.Youtube_Clone.repositories;

import com.mountblue.Youtube_Clone.entities.comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<comment, Long>
{
    List<comment> findByVideoId(Long videoId);
}
