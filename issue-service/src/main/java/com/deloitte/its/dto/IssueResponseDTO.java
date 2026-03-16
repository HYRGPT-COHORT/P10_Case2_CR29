package com.deloitte.its.dto;

import java.time.LocalDate;

import com.deloitte.its.entity.enums.IssuePriority;
import com.deloitte.its.entity.enums.IssueStatus;
import com.deloitte.its.entity.enums.IssueType;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class IssueResponseDTO {
	Integer id;
	Integer project;
	Integer createdBy;
	Integer assignee;
	String summary;
	String description;
	IssuePriority priority;
	IssueStatus status;
	IssueType type;
	String sprint;
	Integer storyPoint;
	String tags;
	LocalDate createdOn;
	LocalDate lastUpdated;
}