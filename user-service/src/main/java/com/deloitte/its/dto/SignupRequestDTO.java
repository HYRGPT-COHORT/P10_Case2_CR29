package com.deloitte.its.dto;

import com.deloitte.its.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequestDTO {

	@NotNull(message = "Role is required")
	private Role role;

	@NotBlank(message = "Email is required")
	@Email(message = "Email must be valid")
	@Size(max = 255, message = "Email must be <= 255 characters")
	private String email;

	@NotBlank(message = "Name is required")
	@Size(min = 2, max = 255, message = "Name must be 2-255 characters")
	private String name;

	@NotBlank(message = "Password is required")
	@Size(min = 8, max = 255, message = "Password must be 8-255 characters")
	@Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).+$", message = "Password must include upper, lower, number, special character")
	private String password;

	@Size(max = 255, message = "Profile must be <= 255 characters")
	private String profile; // optional
}