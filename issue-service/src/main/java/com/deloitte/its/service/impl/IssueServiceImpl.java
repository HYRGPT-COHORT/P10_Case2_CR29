package com.deloitte.its.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.deloitte.its.client.ProjectFeignClient;
import com.deloitte.its.client.UserFeignClient;
import com.deloitte.its.dto.IssueRequestDTO;
import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.IssueUpdateRequestDTO;
import com.deloitte.its.dto.UserResponseDTO;
import com.deloitte.its.entity.Issue;
import com.deloitte.its.exception.AccessDeniedException;
import com.deloitte.its.exception.DuplicateIssueException;
import com.deloitte.its.exception.ResourceNotFoundException;
import com.deloitte.its.repository.IssueRepository;
import com.deloitte.its.service.IssueService;

import feign.FeignException;
import lombok.RequiredArgsConstructor;

/**
 * Service implementation for managing Issues.
 * 
 * Handles creation, update, retrieval and deletion of issues. Also validates
 * project and user information using external microservices through Feign
 * clients.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class IssueServiceImpl implements IssueService {

	private final IssueRepository issueRepository;
	private final ModelMapper modelMapper;
	private final UserFeignClient userFeignClient;
	private final ProjectFeignClient projectFeignClient;

	/**
	 * Retrieves all issues.
	 */
	@Override
	@Transactional(readOnly = true)
	public List<IssueResponseDTO> getAll() {
		return issueRepository.findAll().stream().map(i -> modelMapper.map(i, IssueResponseDTO.class)).toList();
	}

	/**
	 * Creates a new issue after validating project, owner and assignee.
	 * 
	 * @param request issue creation request
	 * @return created issue
	 */
	@Override
	public IssueResponseDTO create(IssueRequestDTO request) {

		Integer projectId = request.getProject();
		Integer createdBy = request.getCreatedBy();
		Integer assignee = request.getAssignee();

		try {
			projectFeignClient.getProjectById(projectId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project not found with id: " + projectId);
		}

		UserResponseDTO owner;
		try {
			owner = userFeignClient.getUserById(createdBy);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project owner not found with id: " + createdBy);
		}

		if (!owner.getRole().equalsIgnoreCase("PROJECT_OWNER")) {
			throw new AccessDeniedException("Access denied: Only PROJECT_OWNER can create issues");
		}

		if (assignee != null) {

			UserResponseDTO assigneeUser;
			try {
				assigneeUser = userFeignClient.getUserById(assignee);
			} catch (FeignException.NotFound e) {
				throw new ResourceNotFoundException("Assignee not found with id: " + assignee);
			}

			if (!assigneeUser.getRole().equalsIgnoreCase("ASSIGNEE")) {
				throw new AccessDeniedException("Invalid assignee: User must have ASSIGNEE role");
			}
		}

		String summary = normalize(request.getSummary());

		if (issueRepository.existsByProjectAndSummaryIgnoreCase(projectId, summary)) {
			throw new DuplicateIssueException("Duplicate issue summary for this project: " + summary);
		}

		Issue issue = modelMapper.map(request, Issue.class);

		issue.setSummary(summary);
		issue.setDescription(normalizeNullable(request.getDescription()));
		issue.setSprint(normalizeNullable(request.getSprint()));
		issue.setTags(normalizeNullable(request.getTags()));

		Issue saved = issueRepository.save(issue);

		return modelMapper.map(saved, IssueResponseDTO.class);
	}

	/**
	 * Retrieves issue details by id.
	 *
	 * @param id issue identifier
	 * @return issue details
	 */
	@Override
	@Transactional(readOnly = true)
	public IssueResponseDTO getById(Integer id) {

		Issue issue = issueRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

		return modelMapper.map(issue, IssueResponseDTO.class);
	}

	/**
	 * Updates an existing issue after validating project, owner and assignee
	 * information.
	 *
	 * @param id      issue identifier
	 * @param request updated issue data
	 * @return updated issue
	 */
	@Override
	public IssueResponseDTO update(Integer id, IssueUpdateRequestDTO request) {

		Issue issue = issueRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

		Integer projectId = issue.getProject();
		Integer assignee = request.getAssignee();

		if (assignee != null) {

			UserResponseDTO assigneeUser;
			try {
				assigneeUser = userFeignClient.getUserById(assignee);
			} catch (FeignException.NotFound e) {
				throw new ResourceNotFoundException("Assignee not found with id: " + assignee);
			}

			if (!assigneeUser.getRole().equalsIgnoreCase("ASSIGNEE")) {
				throw new AccessDeniedException("Invalid assignee: User must have ASSIGNEE role");
			}
		}

		String newSummary = normalize(request.getSummary());

		issueRepository.findByProjectAndSummaryIgnoreCase(projectId, newSummary)
				.filter(existing -> !existing.getId().equals(id)).ifPresent(existing -> {
					throw new DuplicateIssueException("Duplicate issue summary for this project: " + newSummary);
				});

		modelMapper.map(request, issue);

		issue.setSummary(newSummary);
		issue.setDescription(normalizeNullable(request.getDescription()));
		issue.setSprint(normalizeNullable(request.getSprint()));
		issue.setTags(normalizeNullable(request.getTags()));
		issue.setLastUpdated(LocalDate.now());
		Issue saved = issueRepository.save(issue);

		return modelMapper.map(saved, IssueResponseDTO.class);
	}

	/**
	 * Retrieves issues assigned to a specific user.
	 */
	@Override
	@Transactional(readOnly = true)
	public List<IssueResponseDTO> getByAssignee(Integer userId) {
		UserResponseDTO assigneeUser;
		try {
			assigneeUser = userFeignClient.getUserById(userId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Assignee not found with id: " + userId);
		}

		if (!assigneeUser.getRole().equalsIgnoreCase("ASSIGNEE")) {
			throw new AccessDeniedException("Invalid assignee: User must have ASSIGNEE role");
		}
		return issueRepository.findByAssignee(userId).stream().map(i -> modelMapper.map(i, IssueResponseDTO.class))
				.toList();
	}

	/**
	 * Retrieves issues created by a specific user.
	 */
	@Override
	@Transactional(readOnly = true)
	public List<IssueResponseDTO> getByCreatedBy(Integer userId) {

		UserResponseDTO owner;
		try {
			owner = userFeignClient.getUserById(userId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project owner not found with id: " + userId);
		}

		if (!owner.getRole().equalsIgnoreCase("PROJECT_OWNER")) {
			throw new AccessDeniedException("Invalid project owner: User must have PROJECT_OWNER role");
		}
		return issueRepository.findByCreatedBy(userId).stream().map(i -> modelMapper.map(i, IssueResponseDTO.class))
				.toList();
	}

	/**
	 * Retrieves issues belonging to a specific project.
	 *
	 * @param project project identifier
	 * @return list of issues
	 */
	@Override
	@Transactional(readOnly = true)
	public List<IssueResponseDTO> getIssuesByProjectId(Integer project) {

		Objects.requireNonNull(project, "projectId must not be null");

		try {
			projectFeignClient.getProjectById(project);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project not found with id: " + project);
		}
		if (project <= 0)
			throw new IllegalArgumentException("projectId must be positive");

		return issueRepository.findByProject(project).stream()
				.map(issue -> modelMapper.map(issue, IssueResponseDTO.class)).toList();
	}

	/**
	 * Deletes all issues associated with a project.
	 *
	 * @param projectId project identifier
	 * @return number of deleted issues
	 */
	@Override
	@Transactional
	public int deleteByProject(Integer projectId) {
		try {
			projectFeignClient.getProjectById(projectId);
		} catch (FeignException.NotFound e) {
			throw new ResourceNotFoundException("Project not found with id: " + projectId);
		}
		return issueRepository.deleteByProject(projectId);
	}

	/**
	 * Normalizes a string by trimming spaces and collapsing multiple spaces.
	 */
	private String normalize(String s) {
		return s == null ? null : s.trim().replaceAll("\\s+", " ");
	}

	/**
	 * Normalizes nullable string fields and converts blank values to null.
	 */
	private String normalizeNullable(String s) {
		String n = normalize(s);
		return (n != null && n.isBlank()) ? null : n;
	}
}