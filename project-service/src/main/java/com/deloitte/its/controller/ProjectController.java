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

import com.deloitte.its.dto.IssueDto;
import com.deloitte.its.dto.ProjectRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.ProjectUpdateRequestDTO;
import com.deloitte.its.service.ProjectService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * REST controller responsible for managing project-related operations.
 * Provides endpoints to create, retrieve, update, and delete projects,
 * as well as fetch issues associated with projects.
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@Validated
public class ProjectController {

	private final ProjectService projectService;

	/**
	 * Retrieves all projects.
	 *
	 * @return list of all projects
	 */
	@GetMapping
	public ResponseEntity<List<ProjectResponseDTO>> getAllProjects() {
		return ResponseEntity.ok(projectService.getAll());
	}

	/**
	 * Creates a new project.
	 *
	 * @param request     request body containing project details
	 * @return created project details
	 */
	@PostMapping
	public ResponseEntity<ProjectResponseDTO> createProject(
			@Valid @RequestBody ProjectRequestDTO request) {

		return ResponseEntity.ok(projectService.create(request));
	}

	/**
	 * Retrieves a project by its ID.
	 *
	 * @param projectId ID of the project
	 * @return project details
	 */
	@GetMapping("/{projectId}")
	public ResponseEntity<ProjectResponseDTO> getProjectById(
			@Positive(message = "projectId must be positive") @PathVariable Integer projectId) {

		return ResponseEntity.ok(projectService.getById(projectId));
	}

	/**
	 * Updates an existing project.
	 *
	 * @param projectId ID of the project to update
	 * @param request   request containing updated project details
	 * @return updated project
	 */
	@PutMapping("/{projectId}")
	public ResponseEntity<ProjectResponseDTO> updateProject(
			@Positive(message = "projectId must be positive") @PathVariable Integer projectId,
			@Valid @RequestBody ProjectUpdateRequestDTO request) {

		return ResponseEntity.ok(projectService.update(projectId, request));
	}

	/**
	 * Deletes a project.
	 *
	 * @param projectId ID of the project to delete
	 * @return no content response
	 */
	@DeleteMapping("/{projectId}")
	public ResponseEntity<String> deleteProject(
			@Positive(message = "projectId must be positive") @PathVariable Integer projectId) {

		projectService.delete(projectId);
		return ResponseEntity.ok("Project deleted successfully");
	}

	/**
	 * Retrieves issues belonging to a project.
	 *
	 * @param projectId ID of the project
	 * @return list of issues associated with the project
	 */
	@GetMapping("/{projectId}/issues")
	public ResponseEntity<List<IssueDto>> getIssuesByProjectId(@Positive @PathVariable Integer projectId) {
		return ResponseEntity.ok(projectService.getIssuesByProjectId(projectId));
	}

	/**
	 * Retrieves issues using project name.
	 *
	 * @param projectName name of the project
	 * @return list of issues associated with the project
	 */
	@GetMapping("/projectName/{projectName}/issues")
	public ResponseEntity<List<IssueDto>> getIssuesByProjectName(@PathVariable String projectName) {
		return ResponseEntity.ok(projectService.getIssuesByProjectName(projectName));
	}

	/**
	 * Retrieves projects created by a specific owner.
	 *
	 * @param ownerId ID of the project owner
	 * @return list of projects owned by the user
	 */
	@GetMapping("/owner/{ownerId}")
	public ResponseEntity<List<ProjectResponseDTO>> getProjectsByOwner(@Positive @PathVariable Integer ownerId) {
		return ResponseEntity.ok(projectService.getProjectsByOwner(ownerId));
	}
}