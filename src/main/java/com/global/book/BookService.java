package com.global.book;

import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.global.base.PageResponse;
import com.global.exception.OperationNotPermittedException;
import com.global.file.FileStorageService;
import com.global.history.BookTransactionHistory;
import com.global.history.BookTransactionHistoryRepository;
import com.global.user.User;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookService {
	
	private final BookRepository bookRepository;
	private final BookTransactionHistoryRepository bookTransactionHistoryRepository;
	private final BookMapper bookMapper;
	private final FileStorageService fileStorageService;

	public Integer save(@Valid BookRequest request, Authentication connectedUser) {
		User user = (User)connectedUser.getPrincipal();
		Book book = bookMapper.toBook(request);
		book.setOwner(user);
		return bookRepository.save(book).getId();
	}

	public BookResponse findById(Integer bookId) {
		return bookRepository.findById(bookId)
				.map(bookMapper::toBookResponse)
				.orElseThrow(()-> new EntityNotFoundException("No book found with id: "+ bookId));
	}

	public PageResponse<BookResponse> findAllBooks(int page, int size, Authentication connectedUser) {
		User user = (User) connectedUser.getPrincipal();
		Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
		Page<Book> books = bookRepository.findAllDisplayableBook(pageable, user.getId());
		List<BookResponse> bookResponse = books.stream()
				.map(bookMapper::toBookResponse)
				.toList();
		return new PageResponse<>(
				bookResponse,
				books.getNumber(), 
				books.getSize(), 
				books.getTotalElements(), 
				books.getTotalPages(), 
				books.isFirst(), 
				books.isLast()
		);
	}

	public PageResponse<BookResponse> findAllBookByOwner(int page, int size, Authentication connectedUser) {
		User user = (User)connectedUser.getPrincipal();
		Pageable pageable = PageRequest.of(page, size, Sort.by("createDate").descending());
		Page<Book> books = bookRepository.findAll(BookSpecification.withOwnerId(user.getId()), pageable);
		List<BookResponse> bookResponse = books.stream()
				.map(bookMapper::toBookResponse)
				.toList();
		return new PageResponse<>(
				bookResponse,
				books.getNumber(),
				books.getSize(),
				books.getTotalElements(),
				books.getTotalPages(),
				books.isFirst(),
				books.isLast()
		);
	}

	public PageResponse<BorrowedBookResponse> findAllBorrowedBooks(int page, int size, Authentication connectedUser) {
		User user = (User)connectedUser.getPrincipal();
		Pageable pageable = PageRequest.of(page, size, Sort.by("createDate").descending());
		Page<BookTransactionHistory> books = bookTransactionHistoryRepository.findAllBorrowedBooks(pageable, user.getId());
		List<BorrowedBookResponse> bookResponse = books.stream()
				.map(bookMapper::toBorrowedBookResponse)
				.toList();
		return new PageResponse<>(
				bookResponse,
				books.getNumber(),
				books.getSize(),
				books.getTotalElements(),
				books.getTotalPages(),
				books.isFirst(),
				books.isLast()
		);
	}

	public PageResponse<BorrowedBookResponse> findAllReturnedBooks(int page, int size, Authentication connectedUser) {
		User user = (User)connectedUser.getPrincipal();
		Pageable pageable = PageRequest.of(page, size, Sort.by("createDate").descending());
		Page<BookTransactionHistory> books = bookTransactionHistoryRepository.findAllReturnedBooks(pageable, user.getId());
		List<BorrowedBookResponse> bookResponse = books.stream()
				.map(bookMapper::toBorrowedBookResponse)
				.toList();
		return new PageResponse<>(
				bookResponse,
				books.getNumber(),
				books.getSize(),
				books.getTotalElements(),
				books.getTotalPages(),
				books.isFirst(),
				books.isLast()
		);
	}

	public Integer updateShareableStatus(Integer bookId, Authentication connectedUser) {
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		if (!Objects.equals(book.getOwner().getId(), user.getId())) {
			throw new OperationNotPermittedException("You can not update shareable status");
		}
		book.setSharable(!book.isSharable());
		bookRepository.save(book);
		return bookId;
	}

	public Integer updateArchiveStatus(Integer bookId, Authentication connectedUser) {
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		if (!Objects.equals(book.getOwner().getId(), user.getId())) {
			throw new OperationNotPermittedException("You can not update archive status");
		}
		book.setArchived(!book.isArchived());
		bookRepository.save(book);
		return bookId;
	}

	public Integer borrowBook(Integer bookId, Authentication connectedUser) {
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		if (Objects.equals(book.getOwner().getId(), user.getId())) {
			throw new OperationNotPermittedException("You can not borrow your own book");
		}
		if (book.isArchived() || !book.isSharable()) {
			throw new OperationNotPermittedException("You can not borrow this book because it is archived or not shareable");
		}
		final boolean isAlreadyBorrowed = bookTransactionHistoryRepository.isAlreadyBorrowedByUser(bookId, user.getId());
		if (isAlreadyBorrowed) {
			throw new OperationNotPermittedException("You can not borrow this book because it already borrowed");
		}
		BookTransactionHistory bookTransactionHistory = BookTransactionHistory.builder()
				.book(book)
				.user(user)
				.returned(false)
				.returnApproved(false)
				.build();
		return bookTransactionHistoryRepository.save(bookTransactionHistory).getId();
	}

	public Integer returnBorrowBook(Integer bookId, Authentication connectedUser) {
		
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		if (Objects.equals(book.getOwner().getId(), user.getId())) {
			throw new OperationNotPermittedException("You cannot borrow or return your own book");
		}
		if (book.isArchived() || !book.isSharable()) {
			throw new OperationNotPermittedException("You cannot return borrow this book because it is archived or not shareable");
		}
		BookTransactionHistory bookTransactionHistory = bookTransactionHistoryRepository.findByBookIdAndUserId(bookId, user.getId())
				.orElseThrow(() -> new OperationNotPermittedException("You didn't borrow this book"));
		bookTransactionHistory.setReturned(true);
		return bookTransactionHistoryRepository.save(bookTransactionHistory).getId();
	}

	public Integer approveReturnBorrowBook(Integer bookId, Authentication connectedUser) {
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		if (!Objects.equals(book.getOwner().getId(), user.getId())) {
			throw new OperationNotPermittedException("You cannot return approve this book");
		}
		if (book.isArchived() || !book.isSharable()) {
			throw new OperationNotPermittedException("You cannot return approve this book because it is archived or not shareable");
		}
		BookTransactionHistory bookTransactionHistory = bookTransactionHistoryRepository.findByBookIdAndOwnerId(bookId, user.getId())
				.orElseThrow(() -> new OperationNotPermittedException("The book is not returned yet"));
		bookTransactionHistory.setReturnApproved(true);
		return bookTransactionHistoryRepository.save(bookTransactionHistory).getId();
	}

	public void uploudBookCoverPicture(MultipartFile file, Integer bookId, Authentication connectedUser) {
		
		User user = (User) connectedUser.getPrincipal();
		Book book = bookRepository.findById(bookId)
				.orElseThrow(() -> new EntityNotFoundException("Book with id: "+ bookId + " not found"));
		String bookCover = fileStorageService.saveFile(file, user.getId());
		book.setBookCover(bookCover);
		bookRepository.save(book);
		
	}



	
}
