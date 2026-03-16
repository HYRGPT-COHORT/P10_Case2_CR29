package com.deloitte.its.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.its.client.IssueClient;
import com.deloitte.its.client.UserFeignClient;
import com.deloitte.its.dto.IssueDto;
import com.deloitte.its.dto.ProjectRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.ProjectUpdateRequestDTO;
import com.deloitte.its.dto.UserResponseDTO;
import com.deloitte.its.entity.Project;
import com.deloitte.its.exception.AccessDeniedException;
import com.deloitte.its.exception.DuplicateProjectException;
import com.deloitte.its.exception.ResourceNotFoundException;
import com.deloitte.its.repository.ProjectRepository;
import com.deloitte.its.service.ProjectService;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

/**
 * Service implementation responsible for project management operations.
 * 
 * Handles project creation, update, deletion, and retrieval while
 * coordinating with external microservices (user-service and issue-service).
 */
@Service
@Transactional
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

	private final ProjectRepository projectRepository;
	private final ModelMapper modelMapper;
	private final IssueClient issueClient;
	private final UserFeignClient userFeignClient;

	/** Retrieves all projects. */
	@Override
	@Transactional(readOnly = true)
	public List<ProjectResponseDTO> getAll() {
		return projectRepository.findAll()
				.stream()
				.map(p -> modelMapper.map(p, ProjectResponseDTO.class))
				.toList();
	}

	/**
	 * Creates a new project.
	 *
	 * @param request project creation request
	 * @return created project details
	 */
	@Override
	public ProjectResponseDTO create(ProjectRequestDTO request) {

		Integer ownerId = request.getProjectOwner();
		UserResponseDTO owner;

		try {
			owner = userFeignClient.getUserById(ownerId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project owner not found with id: " + ownerId);
		}

		// Only users with PROJECT_OWNER role can create projects
		if (!owner.getRole().equalsIgnoreCase("PROJECT_OWNER")) {
			throw new AccessDeniedException(
					"User is not authorized to create project. Role must be PROJECT_OWNER");
		}

		String name = normalizeName(request.getProjectName());

		if (projectRepository.existsByProjectNameIgnoreCase(name)) {
			throw new DuplicateProjectException("Project name already exists: " + name);
		}
		
		LocalDate startDate = request.getStartDate();
		LocalDate endDate = request.getEndDate();

		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException(
					"Start date must be before or equal to end date");
		}

		Project project = modelMapper.map(request, Project.class);
		Project savedProject = projectRepository.save(project);

		return modelMapper.map(savedProject, ProjectResponseDTO.class);
	}

	/**
	 * Retrieves a project by ID.
	 *
	 * @param projectId project identifier
	 * @return project details
	 */
	@Override
	@Transactional(readOnly = true)
	public ProjectResponseDTO getById(Integer projectId) {

		Project project = projectRepository.findById(projectId)
				.orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

		return modelMapper.map(project, ProjectResponseDTO.class);
	}

	/**
	 * Updates an existing project.
	 *
	 * @param projectId project identifier
	 * @param request updated project data
	 * @return updated project details
	 */
	@Override
	public ProjectResponseDTO update(Integer projectId, ProjectUpdateRequestDTO request) {

		Project project = projectRepository.findById(projectId)
				.orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

		String newName = normalizeName(request.getProjectName());

		projectRepository.findByProjectNameIgnoreCase(newName)
				.filter(p -> !p.getId().equals(projectId))
				.ifPresent(p -> {
					throw new DuplicateProjectException("Project name already exists: " + newName);
				});

		LocalDate startDate = request.getStartDate();
		LocalDate endDate = request.getEndDate();

		if (startDate.isAfter(endDate)) {
			throw new IllegalArgumentException(
					"Start date must be before or equal to end date");
		}

		project.setProjectName(newName);
		project.setStartDate(startDate);
		project.setEndDate(endDate);
		project.setProjectOwner(project.getProjectOwner());

		Project saved = projectRepository.save(project);
		return modelMapper.map(saved, ProjectResponseDTO.class);
	}

	/**
	 * Deletes a project and its associated issues.
	 *
	 * @param projectId project identifier
	 */
	@Override
	@Transactional
	public void delete(Integer projectId) {

		if (!projectRepository.existsById(projectId)) {
			throw new ResourceNotFoundException("Project not found: " + projectId);
		}

		try {
			// Delete related issues from issue-service first
			issueClient.deleteIssuesByProjectId(projectId);
		} catch (FeignException e) {
			// Prevent partial deletion across microservices
			throw new IllegalStateException(
					"Unable to delete issues for project " + projectId + " (issue-service error).", e);
		}

		projectRepository.deleteById(projectId);
	}

	/** Normalizes project name by trimming and removing extra spaces. */
	private String normalizeName(String name) {
		if (name == null)
			return null;
		return name.trim().replaceAll("\\s+", " ");
	}

	/** Retrieves all projects owned by a specific user. */
	public List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId) {
		UserResponseDTO owner;

		try {
			owner = userFeignClient.getUserById(ownerId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project owner not found with id: " + ownerId);
		}

		// Only users with PROJECT_OWNER role can create projects
		if (!owner.getRole().equalsIgnoreCase("PROJECT_OWNER")) {
			throw new AccessDeniedException(
					"User is not authorized to view project. Role must be PROJECT_OWNER");
		}
		return projectRepository.findByProjectOwner(ownerId)
				.stream()
				.map(this::toDto)
				.toList();
	}

	/** Retrieves issues belonging to a project by project ID. */
	public List<IssueDto> getIssuesByProjectId(Integer projectId) {
		if(!projectRepository.existsByProjectNameIgnoreCase(null))
			throw new ResourceNotFoundException("Project not found: " + projectId);
		return issueClient.getIssuesByProjectId(projectId);
	}

	/**
	 * Retrieves issues by project name.
	 *
	 * @param projectName name of the project
	 * @return list of issues belonging to the project
	 */
	public List<IssueDto> getIssuesByProjectName(String projectName) {

		Optional<Project> project = projectRepository.findByProjectName(projectName);

		if (project.isEmpty()) {
			throw new ResourceNotFoundException("Project not found: " + projectName);
		}

		return issueClient.getIssuesByProjectId(project.get().getId());
	}

	/** Converts a Project entity into a response DTO. */
	private ProjectResponseDTO toDto(Project p) {
		return new ProjectResponseDTO(
				p.getId(),
				p.getProjectName(),
				p.getStartDate(),
				p.getEndDate(),
				p.getProjectOwner());
	}
}