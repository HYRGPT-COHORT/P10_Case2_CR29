package com.deloitte.its.dto;

import com.deloitte.its.entity.Role;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {
	private Integer userId;
	@NotNull
	private Role role;
	private String email;
	private String name;
	private String profile;
	private String message;
}