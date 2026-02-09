package com.company.menteeportal.mapping.repository;

import com.company.menteeportal.mapping.entity.MentorMenteeMapping;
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
public interface MentorMenteeMappingRepository extends JpaRepository<MentorMenteeMapping, UUID> {

    // Find by program
    List<MentorMenteeMapping> findByProgramId(UUID programId);
    
    Page<MentorMenteeMapping> findByProgramId(UUID programId, Pageable pageable);

    List<MentorMenteeMapping> findByProgramIdAndIsActiveTrue(UUID programId);

    // Find by mentor
    List<MentorMenteeMapping> findByMentorId(UUID mentorId);
    
    List<MentorMenteeMapping> findByMentorIdAndIsActiveTrue(UUID mentorId);

    @Query("SELECT m FROM MentorMenteeMapping m WHERE m.mentor.id = :mentorId AND m.program.id = :programId AND m.isActive = true")
    List<MentorMenteeMapping> findByMentorIdAndProgramIdAndIsActiveTrue(
            @Param("mentorId") UUID mentorId, 
            @Param("programId") UUID programId);

    // Find by mentee
    List<MentorMenteeMapping> findByMenteeId(UUID menteeId);
    
    Optional<MentorMenteeMapping> findByMenteeIdAndIsActiveTrue(UUID menteeId);

    @Query("SELECT m FROM MentorMenteeMapping m " +
           "JOIN FETCH m.mentor " +
           "JOIN FETCH m.program " +
           "WHERE m.mentee.id = :menteeId AND m.isActive = true")
    List<MentorMenteeMapping> findActiveMappingsByMenteeWithDetails(@Param("menteeId") UUID menteeId);

    Optional<MentorMenteeMapping> findByMenteeIdAndProgramId(UUID menteeId, UUID programId);

    // Check existence
    boolean existsByProgramIdAndMenteeId(UUID programId, UUID menteeId);

    boolean existsByMentorIdAndMenteeIdAndIsActiveTrue(UUID mentorId, UUID menteeId);

    // Counts
    @Query("SELECT COUNT(m) FROM MentorMenteeMapping m WHERE m.mentor.id = :mentorId AND m.isActive = true")
    long countActiveMenteesByMentorId(@Param("mentorId") UUID mentorId);

    @Query("SELECT COUNT(DISTINCT m.mentee.id) FROM MentorMenteeMapping m WHERE m.program.id = :programId AND m.isActive = true")
    long countActiveMenteesByProgramId(@Param("programId") UUID programId);

    // Fetch with eager loading
    @Query("SELECT m FROM MentorMenteeMapping m " +
           "JOIN FETCH m.mentor " +
           "JOIN FETCH m.mentee " +
           "JOIN FETCH m.program " +
           "WHERE m.program.id = :programId")
    List<MentorMenteeMapping> findByProgramIdWithDetails(@Param("programId") UUID programId);

    @Query("SELECT m FROM MentorMenteeMapping m " +
           "JOIN FETCH m.mentor " +
           "JOIN FETCH m.mentee " +
           "JOIN FETCH m.program " +
           "WHERE m.mentor.id = :mentorId AND m.isActive = true")
    List<MentorMenteeMapping> findActiveMappingsByMentorWithDetails(@Param("mentorId") UUID mentorId);

    @Query("SELECT m FROM MentorMenteeMapping m " +
           "JOIN FETCH m.mentor " +
           "JOIN FETCH m.program " +
           "WHERE m.mentee.id = :menteeId AND m.isActive = true")
    Optional<MentorMenteeMapping> findActiveMappingByMenteeWithDetails(@Param("menteeId") UUID menteeId);

    // Get mentee IDs for a mentor
    @Query("SELECT m.mentee.id FROM MentorMenteeMapping m WHERE m.mentor.id = :mentorId AND m.isActive = true")
    List<UUID> findMenteeIdsByMentorId(@Param("mentorId") UUID mentorId);
}
