package com.deloitte.its.exception;

public class DuplicateIssueException extends RuntimeException {
	private static final long serialVersionUID = 1L;

	public DuplicateIssueException(String message) {
		super(message);
	}
}
