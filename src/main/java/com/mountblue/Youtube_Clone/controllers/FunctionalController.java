package com.mountblue.Youtube_Clone.controllers;

import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.services.FunctionalService;
import com.mountblue.Youtube_Clone.services.UserService;
import com.mountblue.Youtube_Clone.services.VideoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
//@RequestMapping("/search")
public class FunctionalController
{
    private final FunctionalService functionalService;
    private final UserService userService;
    private final VideoService videoService;

    public FunctionalController(FunctionalService functionalService,UserService userService
                 ,VideoService videoService) {

        this.functionalService = functionalService;
        this.videoService  = videoService;
        this.userService = userService;
    }

//    @GetMapping("/search")
//    public String search(@RequestParam("q") String query, Model model) {
//        List<Video> videos = functionalService.searchVideos(query);
//
//        if (videos.isEmpty()) {
//            model.addAttribute("message", "No videos found for \"" + query + "\"");
//        }
//
//        model.addAttribute("videos", videos);
//        model.addAttribute("query", query);
//        return "user-home";
//    }

//    @GetMapping("/category/{categoryName}")
//    public String getVideosByCategory(@PathVariable String categoryName, Model model) {
//
//        // Fetch videos by category
//        List<Video> videos = functionalService.getVideosByCategory(categoryName);
//
//        // Add the videos and category name to the model
//        model.addAttribute("videos", videos);
//        model.addAttribute("selectedCategory", categoryName);
//
//        // Return the view to display videos
//        return "user-home";
//    }

    @GetMapping("/videos")
    public String listVideos(@RequestParam(value = "q", required =false) String query,
                             @RequestParam(value = "liked", required = false) Boolean liked,
                             @RequestParam(value = "id", required = false) Long userId,
                             @RequestParam(value = "category", required= false) String category,
                             Model model) {
        List<Video> videos;
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        Users user = userService.findByUsername(userName);


        if(query!=null){
           videos = functionalService.searchVideos(query);
        }
        else if(category!=null){
            videos = functionalService.getVideosByCategory(category);
        }
        else if (userId != null) {
            videos = functionalService.getAllVideosByUserId(userId);
        }
        else if (liked != null && liked) {
            videos = functionalService.getLikedVideos(user);
        } else {
            videos = videoService.getAllVideos();
        }

        model.addAttribute("user",user);
        model.addAttribute("videos", videos);
        model.addAttribute("query", query);
        return "user-home";
    }


}
