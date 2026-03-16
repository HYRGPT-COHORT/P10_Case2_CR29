package com.deloitte.its.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.deloitte.its.dto.IssueResponseDTO;
import com.deloitte.its.dto.LoginRequestDTO;
import com.deloitte.its.dto.ProjectResponseDTO;
import com.deloitte.its.dto.SignupRequestDTO;
import com.deloitte.its.dto.UserResponseDTO;
import com.deloitte.its.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

/**
 * REST controller responsible for handling user-related operations such as
 * user creation, login, retrieval of user details, and fetching issues/projects
 * associated with a user.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	/**
	 * Retrieves all users in the system.
	 *
	 * @return list of users
	 */
	@GetMapping
	public ResponseEntity<List<UserResponseDTO>> getAllUsers() {
		return ResponseEntity.ok(userService.getAllUsers());
	}

	/**
	 * Creates a new user in the system.
	 *
	 * @param signupRequestDTO request containing user signup details
	 * @return created user details
	 */
	@PostMapping
	public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody SignupRequestDTO signupRequestDTO) {
		return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(signupRequestDTO));
	}

	/**
	 * Retrieves a user by their unique ID.
	 *
	 * @param id user identifier
	 * @return user details
	 */
	@GetMapping("/{id}")
	public ResponseEntity<UserResponseDTO> getUserById(@PathVariable int id) {
		return ResponseEntity.ok(userService.getUserById(id));
	}

	/**
	 * Authenticates a user using email and password.
	 *
	 * @param loginRequestDTO login credentials
	 * @return authenticated user details
	 */
	@PostMapping("/login")
	public ResponseEntity<UserResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
		return ResponseEntity.ok(userService.login(loginRequestDTO));
	}

	/**
	 * Retrieves all issues created by a specific user.
	 *
	 * @param userId ID of the user
	 * @return list of issues created by the user
	 */
	@GetMapping("/{userId}/issues")
	public ResponseEntity<List<IssueResponseDTO>> getIssuesByUserId(
			@Positive(message = "userId must be positive") @PathVariable Integer userId) {
		return ResponseEntity.ok(userService.getIssuesByUserId(userId));
	}

	/**
	 * Retrieves all issues created by a user using their email.
	 *
	 * @param email email of the user
	 * @return list of issues created by the user
	 */
	@GetMapping("/email/{email}/issues")
	public ResponseEntity<List<IssueResponseDTO>> getIssuesByEmail(
			@NotBlank(message = "username is required") @PathVariable String email) {

		// Fetch userId using email; service throws exception if user not found
		Integer userId = userService.getByEmail(email).getUserId();

		return ResponseEntity.ok(userService.getIssuesByUserId(userId));
	}

	/**
	 * Retrieves projects created by a specific user.
	 *
	 * @param userId ID of the user
	 * @return list of projects created by the user
	 */
	@GetMapping("/{userId}/projects")
	public ResponseEntity<List<ProjectResponseDTO>> getProjectsCreatedByMe(
			@Positive(message = "userId must be positive") @PathVariable Integer userId) {
		return ResponseEntity.ok(userService.getProjectsCreatedByUser(userId));
	}
}