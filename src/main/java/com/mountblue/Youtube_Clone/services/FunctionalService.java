package com.mountblue.Youtube_Clone.services;

import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.repositories.VideoRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class FunctionalService
{
    private final VideoRepository videoRepository;

    public FunctionalService(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public List<Video> searchVideos(String query) {
        List<Object[]> results = videoRepository.searchVideos(query);
        List<Video> videos = new ArrayList<>();
        for (Object[] row : results) {
            Video video = new Video();
            video.setId((Long) row[0]);
            video.setTitle((String) row[1]);
            video.setDescription((String) row[2]);
            // Assuming uploadedBy.username is fetched as a String
            Users user = new Users();
            user.setUsername((String) row[3]); // Adjust username field if named differently
            video.setUploadedBy(user);
            videos.add(video);
        }
        return videos;
    }

    public List<Video> getVideosByCategory(String categoryName) {
        List<Object[]> results = videoRepository.findVideosByCategory(categoryName);
        List<Video> videos = new ArrayList<>();
        for (Object[] row : results) {
            Video video = new Video();
            video.setId((Long) row[0]);
            video.setTitle((String) row[1]);
            video.setDescription((String) row[2]);
            // Assuming uploadedBy.username is fetched as a String
            Users user = new Users();
            user.setUsername((String) row[3]); // Adjust username field if named differently
            video.setUploadedBy(user);
            videos.add(video);
        }
        return videos;
    }

    public List<Video> getAllVideosByUserId(Long userId) {
        List<Object[]> results = videoRepository.findAllByUserId(userId);
        List<Video> videos = new ArrayList<>();
        for (Object[] row : results) {
            Video video = new Video();
            video.setId((Long) row[0]);
            video.setTitle((String) row[1]);
            video.setDescription((String) row[2]);
            // Assuming uploadedBy.username is fetched as a String
            Users user = new Users();
            user.setUsername((String) row[3]); // Adjust username field if named differently
            video.setUploadedBy(user);
            videos.add(video);
        }
        return videos;
    }

    public List<Video> getLikedVideos(Users user) {

        List<Long> likedVideoIds = user.getLikedVideoIds();

        // Fetch videos by their IDs
        List<Object[]> results = videoRepository.findVideosByIds(likedVideoIds);

        // Map results to Video objects
        List<Video> videos = new ArrayList<>();
        for (Object[] row : results) {
            Video video = new Video();
            video.setId((Long) row[0]);
            video.setTitle((String) row[1]);
            video.setDescription((String) row[2]);

            Users uploadedBy = new Users();
            uploadedBy.setUsername((String) row[3]); // Set uploadedBy username
            video.setUploadedBy(uploadedBy);

            videos.add(video);
        }

        return videos;
    }



}
