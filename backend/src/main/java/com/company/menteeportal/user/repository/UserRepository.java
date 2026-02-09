package com.company.menteeportal.user.repository;

import com.company.menteeportal.common.enums.UserRole;
import com.company.menteeportal.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Page<User> findByRole(UserRole role, Pageable pageable);

    List<User> findByRole(UserRole role);

    Page<User> findByRoleAndActiveTrue(UserRole role, Pageable pageable);

    List<User> findByRoleAndActiveTrue(UserRole role);

    @Query("SELECT u FROM User u WHERE u.role = :role AND u.active = true AND " +
           "(LOWER(u.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<User> searchByRoleAndNameOrEmail(
            @Param("role") UserRole role,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.mentorProfile WHERE u.role = 'MENTOR' AND u.active = true")
    List<User> findAllActiveMentorsWithProfile();

    @Query("SELECT u FROM User u LEFT JOIN FETCH u.menteeProfile WHERE u.role = 'MENTEE' AND u.active = true")
    List<User> findAllActiveMenteesWithProfile();

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role AND u.active = true")
    long countActiveByRole(@Param("role") UserRole role);
}
