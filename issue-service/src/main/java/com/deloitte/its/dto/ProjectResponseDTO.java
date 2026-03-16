package com.deloitte.its.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponseDTO {
	Integer id;
	String projectName;
	LocalDate startDate;
	LocalDate endDate;
	Integer projectOwner;
}