package com.deloitte.its.service;

import java.util.List;

import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.LoginRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.SignupRequestDTO;
import com.deloitte.its.dto.UserResponseDTO;

public interface UserService {
	List<UserResponseDTO> getAllUsers();

	UserResponseDTO createUser(SignupRequestDTO signupRequestDTO);

	UserResponseDTO getUserById(int id);

	UserResponseDTO login(LoginRequestDTO loginRequestDTO);

	public List<IssueResponseDTO> getIssuesByUserId(Integer userId);

	boolean existsById(Integer userId);

	UserResponseDTO getByEmail(String username);

	List<ProjectResponseDTO> getProjectsCreatedByUser(Integer userId);
}
