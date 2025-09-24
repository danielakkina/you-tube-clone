package com.mountblue.Youtube_Clone.controllers;

import com.mountblue.Youtube_Clone.dto.VideoHistoryDTO;
import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.entities.VideoView;
import com.mountblue.Youtube_Clone.entities.comment;
import com.mountblue.Youtube_Clone.repositories.CommentRepository;
import com.mountblue.Youtube_Clone.repositories.UserRepository;
import com.mountblue.Youtube_Clone.repositories.VideoRepository;
import com.mountblue.Youtube_Clone.repositories.VideoViewRepository;
import com.mountblue.Youtube_Clone.services.VideoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
public class VideoController {

    @Autowired
    private VideoService videoService;
    private CommentRepository commentRepository;
    private VideoRepository videoRepository;
    private UserRepository userRepository;
    private VideoViewRepository videoViewRepository;

    @Autowired
    public VideoController(VideoService videoService,CommentRepository commentRepository,VideoRepository videoRepository,UserRepository userRepository,VideoViewRepository videoViewRepository)
    {
        this.videoService = videoService;
        this.commentRepository=commentRepository;
        this.videoRepository=videoRepository;
        this.userRepository=userRepository;
        this.videoViewRepository=videoViewRepository;
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/uploads")
    public String uploadVideo(@RequestParam("video") MultipartFile videoFile,
                              @RequestParam("thumbnail") MultipartFile thumbnailFile,
                              @RequestParam("title") String title,
                              @RequestParam("description") String description,
                              @RequestParam("category") String category,
                              Principal principal) {
        videoService.saveVideo(videoFile, thumbnailFile, title, description, principal.getName(),category);
        return "redirect:/videos";
    }

//    @GetMapping("/videos")
//    public String listVideos(Model model) {
//        model.addAttribute("videos", videoService.getAllVideos());
//        return "user-home";
//    }

    @GetMapping("/videos/view/{id}")
    public ResponseEntity<byte[]> viewThumbnail(@PathVariable Long id) {
        return videoService.getVideoById(id)
                .map(video -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + video.getTitle() + "\"")
                        .contentType(MediaType.IMAGE_JPEG)  // Assuming the thumbnail is an image
                        .body(video.getThumbnailData()))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/view/{id}")
    public ResponseEntity<byte[]> getVideoStream(@PathVariable Long id) {
        return videoService.getVideoById(id)
                .map(video -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + video.getTitle() + "\"")
                        .contentType(MediaType.APPLICATION_OCTET_STREAM)  // Change to match your video type
                        .body(video.getVideoData()))
                .orElse(ResponseEntity.notFound().build());
    }



    @GetMapping("/video/{id}")
    public String getVideoDetail(@PathVariable Long id, Model model, Principal principal, HttpSession session) {
        // Fetch video details by ID
        Optional<Video> videoOptional = videoService.getVideoById(id);

        if (videoOptional.isPresent()) {
            Video video = videoOptional.get(); // Extract video from Optional
            Users user = null;

            // Only increment the view count if the user is logged in
            if (principal != null) {
                String username = principal.getName();

                Optional<Users> optionalUser = userRepository.findByUsername(username);
                if (optionalUser.isPresent()) {
                    user = optionalUser.get();
                }

                // Check if the user has already viewed the video
                Optional<VideoView> existingView = videoViewRepository.findByUserAndVideo(user, video);
                if (existingView.isEmpty()) {
                    // Increment the view count if the user hasn't viewed this video yet
                    video.setViews(video.getViews() + 1);
                    videoRepository.save(video); // Save the updated video

                    // Record the view in the VideoView table
                    VideoView videoView = new VideoView();
                    videoView.setUser(user);
                    videoView.setVideo(video);
                    videoView.setViewedAt(LocalDateTime.now());
                    videoViewRepository.save(videoView);
                }
            } else {
                // If the user is not logged in, increment the view count
                video.setViews(video.getViews() + 1);
                videoRepository.save(video); // Save the updated video
            }

            Users videoUploadedBy = video.getUploadedBy();
            boolean subscribedByUser = user.getSubscribedChannels().contains(videoUploadedBy);


            // Fetch comments and add to the model
            List<comment> comments = commentRepository.findByVideoId(id);
            model.addAttribute("video", video);
            model.addAttribute("comments", comments);
            model.addAttribute("newComment", new comment());
            model.addAttribute("subscribedByUser",subscribedByUser);
            model.addAttribute("user",user);
            model.addAttribute("videoUploadedBy",videoUploadedBy);
            return "video-detail";
        } else {
            // Video not found, return to home page
            return "home";
        }
    }

    @GetMapping("/user/history")
    public String getUserHistory(Model model, Principal principal) {
        if (principal != null) {
            String username = principal.getName();
            Optional<Users> optionalUser = userRepository.findByUsername(username);
            if (optionalUser.isPresent()) {
                Users user = optionalUser.get();
                List<VideoHistoryDTO> historyVideos = videoViewRepository.findHistoryByUser(user);
                model.addAttribute("historyVideos", historyVideos);
                return "user-history";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/video/stream/{id}")
    public ResponseEntity<byte[]> streamVideo(@PathVariable Long id) {
        // Fetch video by ID
        Optional<Video> videoOptional = videoService.getVideoById(id);

        if (videoOptional.isPresent()) {
            Video video = videoOptional.get();

            // Return video data as a byte array
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentLength(video.getVideoData().length);

            return new ResponseEntity<>(video.getVideoData(), headers, HttpStatus.OK);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/video/thumbnail/{id}")
    @ResponseBody
    public ResponseEntity<byte[]> getVideoThumbnail(@PathVariable Long id) {
        Optional<Video> videoOptional = videoRepository.findById(id);
        if (videoOptional.isPresent()) {
            Video video = videoOptional.get();
            byte[] thumbnailData = video.getThumbnailData();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG); // or MediaType.IMAGE_PNG based on your image format

            return new ResponseEntity<>(thumbnailData, headers, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PostMapping("/video/{id}/delete")
    public String deleteVideo(@PathVariable Long id, Principal principal) {
        videoService.deleteVideoById(id, principal.getName());
        return "redirect:/videos"; // Redirect to the video list after deletion
    }

    @PostMapping("videos/{videoId}/like")
    public String likeVideo(@PathVariable Long videoId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        videoService.likeVideo(videoId, userName);
        return "redirect:/video/" + videoId;
    }

    @PostMapping("/videos/{videoId}/dislike")
    public String dislikeVideo(@PathVariable Long videoId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        videoService.dislikeVideo(videoId, userName);
        return "redirect:/video/" + videoId;
    }

    @PostMapping("/videos/{videoId}/subscribe")
    public String subscribeToVideo(@PathVariable Long videoId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        videoService.subscribeVideo(videoId,userName);
        return "redirect:/video/" + videoId;
    }

    @PostMapping("/videos/{videoId}/unsubscribe")
    public String unsubscribeToVideo(@PathVariable Long videoId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        videoService.unsubscribeVideo(videoId,userName);
        return "redirect:/video/" + videoId;
    }

}


