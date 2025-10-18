package com.global.book;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record BookRequest(
		Integer id,
		@NotNull(message = "Title can not be null")
		@NotEmpty(message = "Title can not be empty")
		String title,
		@NotNull(message = "authorName can not be null")
		@NotEmpty(message = "authorName can not be empty")
		String authorName,
		@NotNull(message = "isbn can not be null")
		@NotEmpty(message = "isbn can not be empty")
		String isbn,
		@NotNull(message = "synopsis can not be null")
		@NotEmpty(message = "synopsis can not be empty")
		String synopsis,
		Boolean sharable
) {

}
