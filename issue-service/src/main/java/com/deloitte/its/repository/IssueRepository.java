package com.deloitte.its.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import com.deloitte.its.entity.Issue;

import jakarta.transaction.Transactional;

public interface IssueRepository extends JpaRepository<Issue, Integer> {

	List<Issue> findByProject(Integer project);

	boolean existsByProjectAndSummaryIgnoreCase(Integer project, String summary);

	Optional<Issue> findByProjectAndSummaryIgnoreCase(Integer project, String summary);

	// for communication with user service
	List<Issue> findByAssignee(Integer assignee);

	List<Issue> findByCreatedBy(Integer userId);

	@Modifying
	@Transactional
	int deleteByProject(Integer projectId);

}