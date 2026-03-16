package com.deloitte.its.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.deloitte.its.dto.IssueResponseDTO;

/**
 * Feign client used for communication with the Issue Service.
 *
 * <p>
 * Provides methods to fetch issues associated with users based on their role.
 * Spring Cloud OpenFeign automatically generates the implementation at runtime.
 * </p>
 */
@FeignClient(name = "issue-service")
public interface IssueFeignClient {

	/**
	 * Retrieves issues assigned to a specific assignee.
	 *
	 * @param assigneeId ID of the assignee
	 * @return list of issues assigned to the user
	 */
	@GetMapping("/api/issues/assignee/{assigneeId}")
	List<IssueResponseDTO> getIssuesByAssignee(@PathVariable Integer assigneeId);

	/**
	 * Retrieves issues belonging to projects owned by a specific project owner.
	 *
	 * @param ownerId ID of the project owner
	 * @return list of issues under projects owned by the user
	 */
	@GetMapping("/api/issues/owner/{ownerId}")
	List<IssueResponseDTO> getIssuesByOwner(@PathVariable Integer ownerId);
}