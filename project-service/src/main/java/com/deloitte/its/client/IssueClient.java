package com.deloitte.its.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.dto.IssueDto;

/**
 * Feign client used for communication with the Issue Service.
 *
 * <p>
 * Provides methods to retrieve and manage issues associated with projects.
 * Spring Cloud OpenFeign generates the implementation automatically
 * and performs service-to-service REST calls.
 * </p>
 */
@FeignClient(name = "issue-service")
public interface IssueClient {

	/**
	 * Retrieves all issues belonging to a specific project.
	 *
	 * @param projectId ID of the project
	 * @return list of issues associated with the given project
	 */
	@GetMapping("/api/issues/project/{projectId}")
	List<IssueDto> getIssuesByProjectId(@PathVariable Integer projectId);

	/**
	 * Retrieves issues using the project name.
	 *
	 * @param projectName name of the project
	 * @return list of issues associated with the given project name
	 */
	@GetMapping("/api/issues/projectName/{projectName}")
	List<IssueDto> getIssuesByProjectName(@PathVariable String projectName);

	/**
	 * Deletes all issues associated with a specific project.
	 *
	 * @param projectId ID of the project whose issues should be deleted
	 */
	@DeleteMapping("/api/issues/project/{projectId}")
	void deleteIssuesByProjectId(@PathVariable("projectId") Integer projectId);
}