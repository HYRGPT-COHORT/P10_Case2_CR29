package com.deloitte.its.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.dto.ProjectResponseDTO;

/**
 * Feign client used to communicate with the project-service.
 * Provides methods to fetch project information from the project microservice.
 */
@FeignClient(name = "project-service")
public interface ProjectFeignClient {

	/**
	 * Retrieves project details by project ID.
	 *
	 * @param projectId ID of the project
	 * @return project details
	 */
	@GetMapping("/api/projects/{projectId}")
	ProjectResponseDTO getProjectById(@PathVariable("projectId") Integer projectId);
}