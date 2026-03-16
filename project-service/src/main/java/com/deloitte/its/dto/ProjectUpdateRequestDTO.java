package com.deloitte.its.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectUpdateRequestDTO {

	@NotBlank(message = "projectName is required")
	@Size(max = 255, message = "projectName must be <= 255 characters")
	private String projectName;

	@NotNull(message = "startDate is required")
	private LocalDate startDate;

	@NotNull(message = "startDate is required")
	private LocalDate endDate;

}