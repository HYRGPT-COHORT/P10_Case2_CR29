package com.deloitte.its.entity;

import java.time.LocalDate;

import com.deloitte.its.entity.enums.IssuePriority;
import com.deloitte.its.entity.enums.IssueStatus;
import com.deloitte.its.entity.enums.IssueType;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "issue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Issue {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id", nullable = false)
	private Integer id;

	@Column(name = "assignee")
	private Integer assignee; // user_id

	@Column(name = "created_on", nullable = false, updatable = false)
	private LocalDate createdOn;

	@Column(name = "last_updated", nullable = false)
	private LocalDate lastUpdated;

	@Column(name = "project", nullable = false)
	private Integer project; // project.id

	@Column(name = "description", length = 255)
	private String description;

	@Column(name = "summary", length = 255)
	private String summary;

	@Enumerated(EnumType.STRING)
	@Column(name = "priority", nullable = false, length = 50)
	private IssuePriority priority;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 50)
	private IssueStatus status;

	@Column(name = "created_by", nullable = false)
	private Integer createdBy; // user_id

	@Column(name = "sprint", length = 255)
	private String sprint;

	@Column(name = "story_point")
	private Integer storyPoint;

	@Column(name = "tags", length = 255)
	private String tags;

	@Enumerated(EnumType.STRING)
	@Column(name = "type", nullable = false, length = 50)
	private IssueType type;

	@PrePersist
	void onCreate() {
		LocalDate today = LocalDate.now();
		if (createdOn == null)
			createdOn = today;
		if (lastUpdated == null)
			lastUpdated = today;
		if (status == null)
			status = IssueStatus.OPEN;
	}
}