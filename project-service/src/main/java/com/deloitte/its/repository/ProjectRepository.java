package com.deloitte.its.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.deloitte.its.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, Integer> {
	boolean existsByProjectNameIgnoreCase(String projectName);

	Optional<Project> findByProjectNameIgnoreCase(String projectName);

	List<Project> findByProjectOwner(Integer projectOwner);

	Optional<Project> findByProjectName(String projectName);

}