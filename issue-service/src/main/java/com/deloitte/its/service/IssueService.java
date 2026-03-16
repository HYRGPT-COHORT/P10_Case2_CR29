package com.deloitte.its.service;

import java.util.List;

import com.deloitte.its.dto.IssueRequestDTO;
import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.IssueUpdateRequestDTO;

public interface IssueService {
	List<IssueResponseDTO> getAll();

	IssueResponseDTO create(IssueRequestDTO request);

	IssueResponseDTO getById(Integer id);

	IssueResponseDTO update(Integer id, IssueUpdateRequestDTO request);

	// communication with user service
	List<IssueResponseDTO> getByAssignee(Integer userId);

	List<IssueResponseDTO> getIssuesByProjectId(Integer projectId);

//  List<IssueResponseDTO> getIssuesByProjectName(String projectName);
	List<IssueResponseDTO> getByCreatedBy(Integer userId);

	int deleteByProject(Integer project);
}