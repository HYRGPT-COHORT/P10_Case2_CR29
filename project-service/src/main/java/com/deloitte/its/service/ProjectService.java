package com.deloitte.its.service;

import java.util.List;

import com.deloitte.its.dto.IssueDto;
import com.deloitte.its.dto.ProjectRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.ProjectUpdateRequestDTO;

public interface ProjectService {
	List<ProjectResponseDTO> getAll();

	ProjectResponseDTO create(ProjectRequestDTO request);

	ProjectResponseDTO getById(Integer projectId);

	ProjectResponseDTO update(Integer projectId, ProjectUpdateRequestDTO request);

	void delete(Integer projectId);

	// feign

	public List<ProjectResponseDTO> getProjectsByOwner(Integer ownerId);

	public List<IssueDto> getIssuesByProjectId(Integer projectId);

	public List<IssueDto> getIssuesByProjectName(String projectName);
}