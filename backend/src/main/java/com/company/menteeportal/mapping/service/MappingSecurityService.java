package com.company.menteeportal.mapping.service;

import com.company.menteeportal.config.SecurityUser;
import com.company.menteeportal.mapping.repository.MentorMenteeMappingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Service for security-related mapping checks used in @PreAuthorize expressions
 */
@Service("mappingSecurityService")
@RequiredArgsConstructor
public class MappingSecurityService {

    private final MentorMenteeMappingRepository mappingRepository;

    /**
     * Check if the current authenticated user is the specified mentor
     */
    public boolean isMentor(UUID mentorId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUser securityUser) {
            return securityUser.getId().equals(mentorId);
        }

        return false;
    }

    /**
     * Check if the current authenticated user is the mentor of the specified mentee
     */
    public boolean isMentorOfMentee(UUID menteeId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof SecurityUser securityUser) {
            return mappingRepository.existsByMentorIdAndMenteeIdAndIsActiveTrue(
                    securityUser.getId(), menteeId);
        }

        return false;
    }
}
