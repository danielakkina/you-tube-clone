package com.mountblue.Youtube_Clone.controllers;

import com.mountblue.Youtube_Clone.entities.comment;
import com.mountblue.Youtube_Clone.services.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/video/{videoId}/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // Display comments for a video
    @GetMapping
    public String getComments(@PathVariable Long videoId, Model model) {
        model.addAttribute("videoId", videoId);
        model.addAttribute("comments", commentService.getCommentsByVideoId(videoId));
        return "video-detail"; // Ensure this template matches your design
    }

    // Handle comment creation
    @PostMapping
    public String addComment(@PathVariable Long videoId, @RequestParam String name,
                             @RequestParam String email, @RequestParam String commentText) {

        commentService.createComment(videoId, name, email, commentText);
        return "redirect:/video/" + videoId; // Redirect to the video details page with the new comment
    }

    // Display edit comment form
    @GetMapping("/{commentId}/edit")
    public String editComment(@PathVariable Long videoId, @PathVariable Long commentId, Model model) {
        // Fetch the comment to edit
        comment commentToEdit = commentService.getCommentById(commentId);
        model.addAttribute("comment", commentToEdit);
        model.addAttribute("videoId", videoId);
        return "edit-comment";  // Render the edit-comment.html template
    }

    // Handle the actual comment update
    @PostMapping("/{commentId}/update")
    public String updateComment(@PathVariable Long videoId, @PathVariable Long commentId,
                                @RequestParam String commentText, @RequestParam String name, @RequestParam String email) {
        commentService.updateComment(commentId, commentText, name, email);
        return "redirect:/video/" + videoId;  // Redirect back to the video detail page
    }

    // Handle comment deletion
    @GetMapping("/{commentId}/delete")
    public String deleteComment(@PathVariable Long videoId, @PathVariable Long commentId) {
        commentService.deleteComment(commentId);
        return "redirect:/video/" + videoId;  // Redirect back to video detail page
    }
}
