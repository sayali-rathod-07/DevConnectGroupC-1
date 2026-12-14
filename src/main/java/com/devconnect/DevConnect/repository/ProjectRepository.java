package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByProjectTitleIgnoreCaseAndProjectOwnerId(String projectTitle, Long ownerId);

    Optional<Project> findByProjectTitleIgnoreCaseAndProjectOwnerId(String projectTitle, Long ownerId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.skills s WHERE LOWER(s) = LOWER(:skill)")
    List<Project> findBySkillIgnoreCase(@Param("skill") String skill);

    @Query("SELECT p FROM Project p WHERE p.projectOwner.id = :developerId")
    List<Project> findByDeveloperId(@Param("developerId") Long developerId);
}