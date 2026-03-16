package com.deloitte.its.dto;

import com.deloitte.its.entity.enums.IssuePriority;
import com.deloitte.its.entity.enums.IssueStatus;
import com.deloitte.its.entity.enums.IssueType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class IssueRequestDTO {

	@NotNull(message = "project is required")
	@Positive(message = "project must be positive")
	private Integer project;

	@NotNull(message = "createdBy is required")
	@Positive(message = "createdBy must be positive")
	private Integer createdBy;

	@Positive(message = "assignee must be positive")
	private Integer assignee;

	@NotBlank(message = "summary is required")
	@Size(max = 255, message = "summary must be <= 255 characters")
	private String summary;

	@Size(max = 255, message = "description must be <= 255 characters")
	private String description;

	@NotNull(message = "priority is required")
	private IssuePriority priority;

	@NotNull(message = "type is required")
	private IssueType type;
	
	@NotNull(message = "type is required")
	private IssueStatus status;

	@Size(max = 255, message = "sprint must be <= 255 characters")
	private String sprint;

	@PositiveOrZero(message = "storyPoint must be >= 0")
	private Integer storyPoint;

	@Size(max = 255, message = "tags must be <= 255 characters")
	private String tags;
}