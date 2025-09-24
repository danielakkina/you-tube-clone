package com.mountblue.Youtube_Clone.controllers;

import com.mountblue.Youtube_Clone.entities.Users;
import com.mountblue.Youtube_Clone.entities.Video;
import com.mountblue.Youtube_Clone.repositories.UserRepository;
import com.mountblue.Youtube_Clone.repositories.VideoRepository;
import com.mountblue.Youtube_Clone.services.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import java.util.List;
import java.util.Optional;

@Controller
public class HomeController {

    private VideoService videoService;
    private UserRepository userRepository;

    public HomeController(VideoService videoService,UserRepository userRepository)
    {
        this.videoService=videoService;
        this.userRepository = userRepository;

    }

    @GetMapping("/user-home")
    public String userHome() {
        return "user-home";
    }

    @GetMapping("/user-details")
    public String getUserDetails(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails != null) {
            String username = userDetails.getUsername();
            Optional<Users> optionalUser = userRepository.findByUsername(username);

            if (optionalUser.isPresent()) {
                Users user = optionalUser.get();
                model.addAttribute("user", user);
            }
        }
        return "user-details";
    }

}
