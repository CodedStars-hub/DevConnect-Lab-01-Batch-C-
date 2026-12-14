package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByProjectOwnerId(Long ownerId);

    boolean existsByProjectTitleIgnoreCaseAndProjectOwnerId(String projectTitle, Long ownerId);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.techStack ts
            LEFT JOIN p.skills s
            WHERE LOWER(ts.name) = LOWER(:skill) OR LOWER(s) = LOWER(:skill)
            """)
    List<Project> findBySkill(@Param("skill") String skill);

    @Query("""
            SELECT DISTINCT p FROM Project p
            LEFT JOIN p.members m
            WHERE p.projectOwner.id = :developerId OR m.developer.id = :developerId
            """)
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
