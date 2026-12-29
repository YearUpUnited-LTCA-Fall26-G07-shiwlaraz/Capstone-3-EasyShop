package org.yearup.controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.repository.ProfileRepository;
import org.yearup.repository.UserRepository;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("/profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController {
    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileRepository profileRepository, UserRepository userRepository, ProfileService profileService, UserService userService) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.profileService = profileService;
        this.userService = userService;
    }
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Profile getProfile(Principal principal) {
        String username = principal.getName();
        User user = userService.getByUserName(username);
        int userId = user.getId();
        return profileService.getByUserId(userId);
    }
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public Profile updateProfile(@RequestBody Profile profile, Principal principal) {
        String username = principal.getName();
        User user = userService.getByUserName(username);
        int userId = user.getId();
        return profileService.update(userId, profile);
    }
}
