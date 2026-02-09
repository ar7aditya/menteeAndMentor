package com.company.menteeportal.program.repository;

import com.company.menteeportal.program.entity.MentorshipProgram;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface MentorshipProgramRepository extends JpaRepository<MentorshipProgram, UUID> {

    List<MentorshipProgram> findByIsActiveTrue();

    Page<MentorshipProgram> findByIsActiveTrue(Pageable pageable);

    List<MentorshipProgram> findByYear(Integer year);

    Page<MentorshipProgram> findByYear(Integer year, Pageable pageable);

    @Query("SELECT mp FROM MentorshipProgram mp WHERE mp.isActive = true AND " +
           "mp.startDate <= :date AND mp.endDate >= :date")
    List<MentorshipProgram> findCurrentlyActivePrograms(@Param("date") LocalDate date);

    @Query("SELECT mp FROM MentorshipProgram mp WHERE mp.startDate > :date")
    List<MentorshipProgram> findUpcomingPrograms(@Param("date") LocalDate date);

    @Query("SELECT mp FROM MentorshipProgram mp WHERE mp.endDate < :date")
    List<MentorshipProgram> findCompletedPrograms(@Param("date") LocalDate date);

    @Query("SELECT COUNT(mp) FROM MentorshipProgram mp WHERE mp.isActive = true")
    long countActivePrograms();

    boolean existsByNameAndYear(String name, Integer year);
}
