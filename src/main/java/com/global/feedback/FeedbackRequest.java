package com.global.feedback;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record FeedbackRequest(
		@Positive(message = "The note cannot be negative")
		@Min(value = 0, message = "The note cannot be less than 0")
		@Max(value = 5, message = "The note cannot be more than 5")
		Double note,
		@NotNull(message = "The comment must be exist")
		@NotEmpty(message = "The comment must be exist")
		@NotBlank(message = "The comment must be exist")
		String comment,
		@NotNull (message = "The book must be exist")
		Integer bookId
) {

}
