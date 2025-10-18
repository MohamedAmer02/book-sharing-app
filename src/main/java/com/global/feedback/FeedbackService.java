package com.global.feedback;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.global.base.PageResponse;
import com.global.book.Book;
import com.global.book.BookRepository;
import com.global.exception.OperationNotPermittedException;
import com.global.user.User;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FeedbackService {
	
	private final BookRepository bookRepository;
	private final FeedbackRepository feedbackRepository;
	private final FeedbackMapper feedbackMapper;
	
	public Integer saveFeedback(@Valid FeedbackRequest request, Authentication connectedUser) {
		Book book = bookRepository.findById(request.bookId())
				.orElseThrow(() -> new EntityNotFoundException("No book found with id: "+ request.bookId()));
		User user = (User)connectedUser.getPrincipal();
		if (Objects.equals(user.getId(), book.getOwner().getId())) {
			throw new OperationNotPermittedException("You cannot feedback your own book");
		}
		if (book.isArchived() || !book.isSharable()) {
			throw new OperationNotPermittedException("You cannot feedback this book because it archived or not shareable");
		}
		Feedback feedback = feedbackMapper.tofeedback(request);
		return feedbackRepository.save(feedback).getId();
	}

	public PageResponse<FeedbackResponse> findAllFeedbackByBookId(Integer bookId, int page, int size, Authentication connectedUser) {
		User user = (User)connectedUser.getPrincipal();
		Pageable pageable = PageRequest.of(page, size);
		Page<Feedback> feedbacks = feedbackRepository.findAllByBook(bookId, pageable);
		List<FeedbackResponse> feedbackResponses = feedbacks.stream()
				.map(f -> feedbackMapper.tofeedbackResponse(f, user.getId()))
				.toList();
		
		return new PageResponse<>(
				feedbackResponses,
				feedbacks.getNumber(),
				feedbacks.getSize(),
				feedbacks.getTotalElements(),
				feedbacks.getTotalPages(),
				feedbacks.isFirst(),
				feedbacks.isLast());
	}

}
