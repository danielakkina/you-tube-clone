package com.mountblue.Youtube_Clone.services;

import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.entities.comment;
import com.mountblue.Youtube_Clone.repositories.CommentRepository;
import com.mountblue.Youtube_Clone.repositories.VideoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService
{
    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private VideoRepository videoRepository;

    // Get comments by video ID
    public List<comment> getCommentsByVideoId(Long videoId) {
        return commentRepository.findByVideoId(videoId);
    }

    // Create a new comment
    public void createComment(Long videoId, String name, String email, String commentText) {
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        comment comment = new comment();
        comment.setName(name);
        comment.setEmail(email);
        comment.setComment(commentText);
        comment.setVideo(video); // Associate comment with video

        commentRepository.save(comment);
    }

    // Update an existing comment
    public void updateComment(Long commentId, String commentText, String name, String email) {
        comment existingComment = commentRepository.findById(commentId).orElseThrow(() -> new RuntimeException("Comment not found"));
        existingComment.setComment(commentText);
        existingComment.setName(name);
        existingComment.setEmail(email);
        commentRepository.save(existingComment);
    }

    // Delete a comment
    public void deleteComment(Long commentId) {
        commentRepository.deleteById(commentId);
    }

    // Get a specific comment by ID (for editing)
    public comment getCommentById(Long commentId) {
        return commentRepository.findById(commentId).orElseThrow(() -> new RuntimeException("Comment not found"));
    }
}
