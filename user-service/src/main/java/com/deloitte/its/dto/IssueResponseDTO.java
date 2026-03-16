package com.deloitte.its.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class IssueResponseDTO {
	private Integer id;
	private Integer project;
	private Integer createdBy;
	private Integer assignee;

	private String summary;
	private String description;

	private String priority;
	private String status;
	private String type;

	private String sprint;
	private Integer storyPoint;
	private String tags;

	private LocalDate createdOn;
	private LocalDate lastUpdated;
}
