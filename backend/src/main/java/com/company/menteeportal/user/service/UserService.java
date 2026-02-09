package com.company.menteeportal.user.service;

import com.company.menteeportal.common.dto.PagedResponse;
import com.company.menteeportal.common.enums.MenteeStatus;
import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.common.exception.DuplicateResourceException;
import com.company.menteeportal.common.exception.ResourceNotFoundException;
import com.company.menteeportal.user.dto.*;
import com.company.menteeportal.user.entity.MenteeProfile;
import com.company.menteeportal.user.entity.MentorProfile;
import com.company.menteeportal.user.entity.User;
import com.company.menteeportal.user.repository.MenteeProfileRepository;
import com.company.menteeportal.user.repository.MentorProfileRepository;
import com.company.menteeportal.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final MentorProfileRepository mentorProfileRepository;
    private final MenteeProfileRepository menteeProfileRepository;
    private final PasswordEncoder passwordEncoder;

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    @Transactional(readOnly = true)
    public UserDto getUserById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToUserDto(user);
    }

    @Transactional(readOnly = true)
    public MentorDto getMentorById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mentor", "id", id));
        
        if (user.getRole() != UserRole.MENTOR) {
            throw new ResourceNotFoundException("Mentor", "id", id);
        }
        
        return mapToMentorDto(user);
    }

    @Transactional(readOnly = true)
    public MenteeDto getMenteeById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mentee", "id", id));
        
        if (user.getRole() != UserRole.MENTEE) {
            throw new ResourceNotFoundException("Mentee", "id", id);
        }
        
        return mapToMenteeDto(user, null);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserDto> getAllUsers(Pageable pageable) {
        Page<User> usersPage = userRepository.findAll(pageable);
        List<UserDto> userDtos = usersPage.getContent().stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
        return PagedResponse.from(usersPage, userDtos);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserDto> getUsersByRole(UserRole role, Pageable pageable) {
        Page<User> usersPage = userRepository.findByRole(role, pageable);
        List<UserDto> userDtos = usersPage.getContent().stream()
                .map(this::mapToUserDto)
                .collect(Collectors.toList());
        return PagedResponse.from(usersPage, userDtos);
    }

    @Transactional(readOnly = true)
    public List<MentorDto> getAllMentors() {
        return userRepository.findAllActiveMentorsWithProfile().stream()
                .map(this::mapToMentorDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MenteeDto> getAllMentees() {
        return userRepository.findAllActiveMenteesWithProfile().stream()
                .map(user -> mapToMenteeDto(user, null))
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        User user = User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .role(request.getRole())
                .avatar(request.getAvatar())
                .department(request.getDepartment())
                .active(true)
                .build();

        user = userRepository.save(user);

        // Create role-specific profile
        if (request.getRole() == UserRole.MENTOR) {
            createMentorProfile(user, request);
        } else if (request.getRole() == UserRole.MENTEE) {
            createMenteeProfile(user, request);
        }

        log.info("Created user with id: {} and role: {}", user.getId(), user.getRole());
        return mapToUserDto(user);
    }

    private void createMentorProfile(User user, CreateUserRequest request) {
        MentorProfile profile = MentorProfile.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .yearsOfExperience(request.getYearsOfExperience())
                .bio(request.getBio())
                .build();
        mentorProfileRepository.save(profile);
    }

    private void createMenteeProfile(User user, CreateUserRequest request) {
        MenteeProfile profile = MenteeProfile.builder()
                .user(user)
                .joinDate(request.getJoinDate() != null ? request.getJoinDate() : LocalDate.now())
                .status(request.getStatus() != null ? request.getStatus() : MenteeStatus.ACTIVE)
                .targetRole(request.getTargetRole())
                .programId(request.getProgramId() != null ? UUID.fromString(request.getProgramId()) : null)
                .build();
        menteeProfileRepository.save(profile);
    }

    @Transactional
    public UserDto updateUser(UUID id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (request.getName() != null) {
            user.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new DuplicateResourceException("User", "email", request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getDepartment() != null) {
            user.setDepartment(request.getDepartment());
        }

        user = userRepository.save(user);

        // Update role-specific profile
        if (user.getRole() == UserRole.MENTOR) {
            updateMentorProfile(user, request);
        } else if (user.getRole() == UserRole.MENTEE) {
            updateMenteeProfile(user, request);
        }

        log.info("Updated user with id: {}", id);
        return mapToUserDto(user);
    }

    private void updateMentorProfile(User user, UpdateUserRequest request) {
        MentorProfile profile = mentorProfileRepository.findByUserId(user.getId())
                .orElse(MentorProfile.builder().user(user).build());

        if (request.getSpecialization() != null) {
            profile.setSpecialization(request.getSpecialization());
        }
        if (request.getYearsOfExperience() != null) {
            profile.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getBio() != null) {
            profile.setBio(request.getBio());
        }
        if (request.getRating() != null) {
            profile.setRating(request.getRating());
        }

        mentorProfileRepository.save(profile);
    }

    private void updateMenteeProfile(User user, UpdateUserRequest request) {
        MenteeProfile profile = menteeProfileRepository.findByUserId(user.getId())
                .orElse(MenteeProfile.builder().user(user).build());

        if (request.getJoinDate() != null) {
            profile.setJoinDate(request.getJoinDate());
        }
        if (request.getStatus() != null) {
            profile.setStatus(request.getStatus());
        }
        if (request.getTargetRole() != null) {
            profile.setTargetRole(request.getTargetRole());
        }
        if (request.getHireable() != null) {
            profile.setHireable(request.getHireable());
        }
        if (request.getProgramId() != null) {
            profile.setProgramId(UUID.fromString(request.getProgramId()));
        }
        if (request.getHireabilityScore() != null) {
            profile.setHireabilityScore(request.getHireabilityScore());
        }
        if (request.getConversionReady() != null) {
            profile.setConversionReady(request.getConversionReady());
        }

        menteeProfileRepository.save(profile);
    }

    @Transactional
    public void deactivateUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        user.setActive(false);
        userRepository.save(user);
        log.info("Deactivated user with id: {}", id);
    }

    @Transactional
    public void activateUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        user.setActive(true);
        userRepository.save(user);
        log.info("Activated user with id: {}", id);
    }

    // ========== Mapping Methods ==========

    public UserDto mapToUserDto(User user) {
        return UserDto.builder()
                .id(user.getId().toString())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .department(user.getDepartment())
                .joinedAt(user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .build();
    }

    public MentorDto mapToMentorDto(User user) {
        MentorProfile profile = user.getMentorProfile();
        if (profile == null) {
            profile = mentorProfileRepository.findByUserId(user.getId()).orElse(null);
        }

        return MentorDto.builder()
                .id(user.getId().toString())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .department(user.getDepartment())
                .joinedAt(user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .specialization(profile != null ? profile.getSpecialization() : null)
                .yearsOfExperience(profile != null ? profile.getYearsOfExperience() : null)
                .bio(profile != null ? profile.getBio() : null)
                .rating(profile != null ? profile.getRating() : null)
                .assignedMentees(List.of())  // Will be populated by mapping service
                .build();
    }

    public MenteeDto mapToMenteeDto(User user, String mentorId) {
        MenteeProfile profile = user.getMenteeProfile();
        if (profile == null) {
            profile = menteeProfileRepository.findByUserId(user.getId()).orElse(null);
        }

        return MenteeDto.builder()
                .id(user.getId().toString())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .avatar(user.getAvatar())
                .department(user.getDepartment())
                .joinedAt(user.getCreatedAt() != null ? user.getCreatedAt().toLocalDate().format(ISO_FORMATTER) : null)
                .mentorId(mentorId)
                .joinDate(profile != null && profile.getJoinDate() != null ? profile.getJoinDate().format(ISO_FORMATTER) : null)
                .status(profile != null ? profile.getStatus() : MenteeStatus.ACTIVE)
                .targetRole(profile != null ? profile.getTargetRole() : null)
                .hireable(profile != null ? profile.isHireable() : false)
                .programId(profile != null && profile.getProgramId() != null ? profile.getProgramId().toString() : null)
                .hireabilityScore(profile != null ? profile.getHireabilityScore() : null)
                .conversionReady(profile != null ? profile.isConversionReady() : false)
                .build();
    }
}
