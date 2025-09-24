package com.mountblue.Youtube_Clone.services;

import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.repositories.UserRepository;
import com.mountblue.Youtube_Clone.repositories.VideoRepository;
import com.mountblue.Youtube_Clone.repositories.VideoViewRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Service
public class VideoService {
    private final VideoRepository videoRepository;
    private final UserRepository userRepository;
    private final VideoViewRepository videoViewRepository;
    private final UserService userService;

    @Autowired
    public VideoService(VideoRepository videoRepository, UserRepository userRepository,
                        VideoViewRepository videoViewRepository,UserService userService) {
        this.videoRepository = videoRepository;
        this.userRepository = userRepository;
        this.videoViewRepository=videoViewRepository;
        this.userService =  userService;
    }

    public void saveVideo(MultipartFile videoFile, MultipartFile thumbnailFile, String title, String description, String username,String category) {
        try {
            // Fetch the user who uploaded the video
            Users user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Save video as byte[]
            byte[] videoBytes = videoFile.getBytes();
            byte[] thumbnailBytes = thumbnailFile.getBytes();

            // Save video metadata to the database
            Video video = new Video(
                    title,
                    description,
                    category,
                    videoBytes,
                    thumbnailBytes,
                    user,
                    null
            );

            videoRepository.save(video);
        } catch (IOException e) {
            throw new RuntimeException("Failed to store files", e);
        }
    }

    public Optional<Video> getVideoById(Long id) {
        return videoRepository.findById(id); // returns an Optional<Video>
    }

    public List<Video> getAllVideos() {
        return videoRepository.findAll();
    }

    @Transactional
    public void deleteVideoById(Long id, String username) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found with id: " + id));

        // Ensure only the uploader or an admin can delete the video
        if (!video.getUploadedBy().getUsername().equals(username)) {
            throw new RuntimeException("You are not authorized to delete this video.");
        }

        // Optional: Delete video and thumbnail files from the server
        try {
            Path videoPath = Paths.get("src/main/resources/static/" + video.getVideoData());
            Path thumbnailPath = Paths.get("src/main/resources/static/" + video.getThumbnailData());
            Files.deleteIfExists(videoPath);
            Files.deleteIfExists(thumbnailPath);
        } catch (IOException e) {
            throw new RuntimeException("Failed to delete video or thumbnail files", e);
        }

        // First, delete the associated VideoView records
        videoViewRepository.deleteByVideoId(id);
        videoRepository.deleteById(id);
    }



    @Transactional
    public void likeVideo(Long videoId, String username) {
        Users user = userService.findByUsername(username);

        if (!user.getLikedVideoIds().contains(videoId)) {
            if(user.getDislikedVideoIds().contains(videoId)){
                user.getDislikedVideoIds().remove(videoId);
                videoRepository.decrementDisLikeCount(videoId);
            }
            user.getLikedVideoIds().add(videoId);
            videoRepository.incrementLikeCount(videoId);}
        else{
            user.getLikedVideoIds().remove(videoId);
            videoRepository.decrementLikeCount(videoId);}
    }

    @Transactional
    public void dislikeVideo(Long videoId, String username) {
        Users user = userService.findByUsername(username);

        if (!user.getDislikedVideoIds().contains(videoId)) {
            if(user.getLikedVideoIds().contains(videoId)){
                user.getLikedVideoIds().remove(videoId);
                videoRepository.decrementLikeCount(videoId);
            }
            user.getDislikedVideoIds().add(videoId);
            videoRepository.incrementDisLikeCount(videoId);
        }
        else{
            user.getDislikedVideoIds().remove(videoId);
            videoRepository.decrementDisLikeCount(videoId);
        }
    }

    @Transactional
    public void subscribeVideo(Long videoId, String username) {
        Users user = userService.findByUsername(username);
        Users videoUploadedBy = videoRepository.findUploadedByByVideoId(videoId);

        if(!user.getSubscribedChannels().contains(videoUploadedBy)){
            user.getSubscribedChannels().add(videoUploadedBy);
        }
    }

        @Transactional
    public void unsubscribeVideo(Long videoId, String username) {
        Users user = userService.findByUsername(username);
            Users videoUploadedBy = videoRepository.findUploadedByByVideoId(videoId);

        if(user.getSubscribedChannels().contains(videoUploadedBy)){
            user.getSubscribedChannels().remove(videoUploadedBy);
        }
    }

}
