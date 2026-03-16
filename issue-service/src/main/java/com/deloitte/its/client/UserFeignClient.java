package com.deloitte.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.dto.UserResponseDTO;

/**
 * Feign client for communicating with the user-service.
 * Used to retrieve user information from the User microservice.
 */
@FeignClient(name = "user-service")
public interface UserFeignClient {

	/**
	 * Fetches user details by user ID.
	 *
	 * @param id ID of the user
	 * @return user details
	 */
	@GetMapping("/api/users/{id}")
	UserResponseDTO getUserById(@PathVariable("id") Integer id);
}