package com.deloitte.its.service.impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.deloitte.its.client.IssueFeignClient;
import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.LoginRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.SignupRequestDTO;
import com.deloitte.its.dto.UserResponseDTO;
import com.deloitte.its.entity.Role;
import com.deloitte.its.entity.User;
import com.deloitte.its.exception.AccessDeniedException;
import com.deloitte.its.exception.EmailAlreadyExists;
import com.deloitte.its.exception.InvalidCredentialsException;
import com.deloitte.its.exception.UserNotFoundException;
import com.deloitte.its.respository.UserRepository;
import com.deloitte.its.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Implementation of {@link UserService}.
 * 
 * <p>
 * Handles user-related business logic such as user registration,
 * authentication, and retrieving issues or projects associated with users.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final ModelMapper modelMapper;
	private final IssueFeignClient issueFeignClient;
	private final RestTemplate restTemplate;

	/**
	 * Retrieves all users in the system.
	 */
	@Override
	public List<UserResponseDTO> getAllUsers() {
		return userRepository.findAll()
				.stream()
				.map(user -> modelMapper.map(user, UserResponseDTO.class))
				.toList();
	}

	/**
	 * Registers a new user after validating that the email does not already exist.
	 */
	@Override
	public UserResponseDTO createUser(SignupRequestDTO dto) {

		if (userRepository.existsByEmailIgnoreCase(dto.getEmail())) {
			throw new EmailAlreadyExists("User with email " + dto.getEmail() + " already exists");
		}

		User user = User.builder()
				.role(dto.getRole())
				.email(dto.getEmail())
				.name(dto.getName())
				.password(passwordEncoder.encode(dto.getPassword()))
				.profile(dto.getProfile())
				.build();

		UserResponseDTO userResponseDTO = modelMapper.map(userRepository.save(user), UserResponseDTO.class);
		userResponseDTO.setMessage("User registered successfully");
		return userResponseDTO;
	}

	/**
	 * Fetches a user by ID.
	 */
	@Override
	public UserResponseDTO getUserById(int id) {

		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User with id " + id + " not found"));

		return modelMapper.map(user, UserResponseDTO.class);
	}

	/**
	 * Authenticates a user using email and password.
	 */
	@Override
	public UserResponseDTO login(LoginRequestDTO dto) {

		User user = userRepository.findByEmailIgnoreCase(dto.getEmail())
				.orElseThrow(() -> new UserNotFoundException("User not found"));

		if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
			throw new InvalidCredentialsException("Invalid credentials");
		}

		UserResponseDTO res = modelMapper.map(user, UserResponseDTO.class);
		res.setMessage("Logged in successfully");
		return res;
	}

	/**
	 * Retrieves issues associated with a user.
	 * 
	 * <p>
	 * Uses Feign client to communicate with the Issue Service.
	 * The endpoint called depends on the role of the user.
	 * </p>
	 */
	@Override
	public List<IssueResponseDTO> getIssuesByUserId(Integer userId) {

		if (!userRepository.existsById(userId)) {
			throw new UserNotFoundException("User not found: " + userId);
		}

		UserResponseDTO user = getUserById(userId);

		if (user.getRole() == Role.ASSIGNEE)
			return issueFeignClient.getIssuesByAssignee(userId);
		else if (user.getRole() == Role.PROJECT_OWNER)
			return issueFeignClient.getIssuesByOwner(userId);
		else
			return List.of();
	}

	/**
	 * Checks whether a user exists by ID.
	 */
	@Override
	public boolean existsById(Integer userId) {
		return userRepository.existsById(userId);
	}

	/**
	 * Retrieves a user by email.
	 */
	@Override
	public UserResponseDTO getByEmail(String email) {

		User user = userRepository.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new UserNotFoundException("User not found: " + email));

		return modelMapper.map(user, UserResponseDTO.class);
	}

	/**
	 * Retrieves projects created by a specific user.
	 * 
	 * <p>
	 * Only users with role {@code PROJECT_OWNER} are allowed to view projects.
	 * Uses RestTemplate to call the Project Service.
	 * </p>
	 */
	@Override
	public List<ProjectResponseDTO> getProjectsCreatedByUser(Integer userId) {

		if (!userRepository.existsById(userId)) {
			throw new UserNotFoundException("User not found: " + userId);
		}

		UserResponseDTO user = getUserById(userId);

		if (user.getRole() != Role.PROJECT_OWNER) {
			throw new AccessDeniedException("Only project owners can view projects");
		}

		String url = "http://PROJECT-SERVICE/api/projects/owner/{ownerId}";

		// Calls Project Service using service discovery and RestTemplate
		return restTemplate.exchange(
				url,
				HttpMethod.GET,
				null,
				new ParameterizedTypeReference<List<ProjectResponseDTO>>() {},
				userId
		).getBody();
	}
}