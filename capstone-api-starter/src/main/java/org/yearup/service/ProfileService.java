package org.yearup.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }
    public Profile getByUserId(int id)
    {
        return profileRepository.findById(id).orElseThrow();
    }
    public Profile update(int id, Profile profile) {
        Profile profileUpdate = profileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Profile not found"));

        profileUpdate.setFirstName(profile.getFirstName());
        profileUpdate.setLastName(profile.getLastName());
        profileUpdate.setPhone(profile.getPhone());
        profileUpdate.setEmail(profile.getEmail());
        profileUpdate.setAddress(profile.getAddress());
        profileUpdate.setCity(profile.getCity());
        profileUpdate.setState(profile.getState());
        profileUpdate.setZip(profile.getZip());
        return profileRepository.save(profileUpdate);
    }
}
