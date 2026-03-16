package com.deloitte.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.dto.UserResponseDTO;

/**
 * Feign client for communicating with the User Service.
 * Used to retrieve user information from the user-service.
 */
@FeignClient(name = "user-service")
public interface UserFeignClient {

	/**
	 * Retrieves user details by user ID.
	 *
	 * @param id ID of the user
	 * @return user details
	 */
	@GetMapping("/api/users/{id}")
	UserResponseDTO getUserById(@PathVariable Integer id);

}