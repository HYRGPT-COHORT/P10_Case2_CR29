package com.deloitte.its.exception;

public class EmailAlreadyExists extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public EmailAlreadyExists(String message) {
		super(message);
	}
}
