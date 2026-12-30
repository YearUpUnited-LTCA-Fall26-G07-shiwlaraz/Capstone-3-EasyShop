package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;
import java.util.NoSuchElementException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringJUnitConfig(ProfileService.class)
class ProfileServiceTest {

    @MockitoBean
    private ProfileRepository profileRepository;

    @Autowired
    private ProfileService profileService;

    @Test
    void getProfileById() {
        int userId = 1;
        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFirstName("Test");
        profile.setLastName("User");
        profile.setEmail("test@example.com");

        when(profileRepository.findById(userId)).thenReturn(Optional.of(profile));
        Profile actual = profileService.getByUserId(userId);

        assertNotNull(actual);
        assertEquals(profile, actual);
        assertEquals(userId, actual.getUserId());
        assertEquals("Test", actual.getFirstName());
        assertEquals("User", actual.getLastName());
        assertEquals("test@example.com", actual.getEmail());

        verify(profileRepository).findById(userId);
    }

    @Test
    void getProfileById_notFound() {
        int userId = 999;
        when(profileRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> profileService.getByUserId(userId));
        verify(profileRepository).findById(userId);
    }

    @Test
    void updateProfile() {
        int userId = 1;

        Profile profile = new Profile();
        profile.setUserId(userId);
        profile.setFirstName("Test");
        profile.setLastName("User");
        profile.setEmail("test@example.com");

        Profile updatedProfile = new Profile();
        updatedProfile.setFirstName("FirstUpdated");
        updatedProfile.setLastName("LastUpdated");
        updatedProfile.setEmail("updated@example.com");
        updatedProfile.setPhone("555-123-4567");
        updatedProfile.setAddress("123 Test Street");
        updatedProfile.setCity("Upper Darby");
        updatedProfile.setState("PA");
        updatedProfile.setZip("19082");

        when(profileRepository.findById(userId)).thenReturn(Optional.of(profile));
        when(profileRepository.save(profile)).thenReturn(profile);

        Profile actual = profileService.update(userId, updatedProfile);

        assertNotNull(actual);
        assertEquals(userId, actual.getUserId());
        assertEquals("FirstUpdated", actual.getFirstName());
        assertEquals("LastUpdated", actual.getLastName());
        assertEquals("updated@example.com", actual.getEmail());
        assertEquals("555-123-4567", actual.getPhone());
        assertEquals("123 Test Street", actual.getAddress());
        assertEquals("Upper Darby", actual.getCity());
        assertEquals("PA", actual.getState());
        assertEquals("19082", actual.getZip());

        verify(profileRepository).findById(userId);
        verify(profileRepository).save(profile);
    }

    @Test
    void updateProfile_notFound() {
        int userId = 999;

        Profile updatedProfile = new Profile();
        updatedProfile.setFirstName("FirstUpdated");

        when(profileRepository.findById(userId)).thenReturn(Optional.empty());
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> profileService.update(userId, updatedProfile));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(profileRepository).findById(userId);
        verify(profileRepository, never()).save(any(Profile.class));
    }
}