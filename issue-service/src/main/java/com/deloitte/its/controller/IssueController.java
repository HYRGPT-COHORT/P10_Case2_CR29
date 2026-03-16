package com.deloitte.its.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import com.deloitte.its.dto.IssueRequestDTO;
import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.IssueUpdateRequestDTO;
import com.deloitte.its.service.IssueService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * REST controller responsible for managing issues.
 * Provides endpoints for creating, updating, retrieving,
 * and deleting issues.
 */
@RestController
@RequestMapping("/api/issues")
@Validated
@RequiredArgsConstructor
public class IssueController {

	private final IssueService issueService;

	/** Retrieves all issues. */
	@GetMapping
	public ResponseEntity<List<IssueResponseDTO>> getAllIssues() {
		return ResponseEntity.ok(issueService.getAll());
	}

	/**
	 * Creates a new issue.
	 *
	 * @param request issue creation request
	 * @return created issue details
	 */
	@PostMapping
	public ResponseEntity<IssueResponseDTO> createIssue(@Valid @RequestBody IssueRequestDTO request,
			UriComponentsBuilder uriBuilder) {

		return ResponseEntity.ok(issueService.create(request));
	}

	/**
	 * Retrieves an issue by ID.
	 *
	 * @param id issue identifier
	 * @return issue details
	 */
	@GetMapping("/{id}")
	public ResponseEntity<IssueResponseDTO> getIssueById(@Positive @PathVariable Integer id) {
		return ResponseEntity.ok(issueService.getById(id));
	}

	/**
	 * Updates an existing issue.
	 *
	 * @param id issue identifier
	 * @param request updated issue data
	 * @return updated issue details
	 */
	@PutMapping("/{id}")
	public ResponseEntity<IssueResponseDTO> updateIssue(
			@Positive @PathVariable Integer id,
			@Valid @RequestBody IssueUpdateRequestDTO request) {

		return ResponseEntity.ok(issueService.update(id, request));
	}

	/** Retrieves all issues belonging to a project. */
	@GetMapping("/project/{projectId}")
	public ResponseEntity<List<IssueResponseDTO>> getIssuesByProjectId(
			@Positive @PathVariable Integer projectId) {

		List<IssueResponseDTO> list = issueService.getIssuesByProjectId(projectId);
		return ResponseEntity.ok(list);
	}

	/** Retrieves issues assigned to a specific user. */
	@GetMapping("/assignee/{assigneeId}")
	public ResponseEntity<List<IssueResponseDTO>> getIssuesByAssignee(
			@Positive @PathVariable Integer assigneeId) {

		return ResponseEntity.ok(issueService.getByAssignee(assigneeId));
	}

	/** Retrieves issues created by a project owner. */
	@GetMapping("/owner/{ownerId}")
	public ResponseEntity<List<IssueResponseDTO>> getIssuesByOwner(
			@Positive @PathVariable Integer ownerId) {

		return ResponseEntity.ok(issueService.getByCreatedBy(ownerId));
	}

	/**
	 * Deletes all issues belonging to a specific project.
	 *
	 * @param projectId project identifier
	 */
	@DeleteMapping("/project/{projectId}")
	public ResponseEntity<String> deleteIssuesByProjectId(
			@Positive @PathVariable Integer projectId) {

		issueService.deleteByProject(projectId);
		return ResponseEntity.ok("Issues deleted successfully");
	}
}