package com.global.feedback;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.global.base.PageResponse;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("feedbacks")
@Tag(name = "Feedback")
public class FeedBackController {
	
	private final FeedbackService service; 

	@PostMapping
	public ResponseEntity<Integer> saveFeedback(
			@Valid @RequestBody FeedbackRequest request,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.saveFeedback(request, connectedUser));
	}
	
	@GetMapping("/feedback/{book-id}")
	public ResponseEntity<PageResponse<FeedbackResponse>> findAllFeedbackByBookId(
			@PathVariable("book-id") Integer bookId,
			@RequestParam(name = "page", defaultValue = "0", required = false) int page,
			@RequestParam(name = "size", defaultValue = "10", required = false) int size,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.findAllFeedbackByBookId(bookId, page, size,connectedUser));
	}
	
	
}
