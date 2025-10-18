package com.global.book;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.global.base.PageResponse;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("books")
@Tag(name = "Book")
public class BookController {

	private final BookService service;
	
	@PostMapping
	public ResponseEntity<Integer> saveBook(
			@Valid @RequestBody BookRequest request,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.save(request, connectedUser));
	}
	
	@GetMapping("/{book-id}")
	public ResponseEntity<BookResponse> findBookById(
			@PathVariable("book-id") Integer bookId
	) {
		return ResponseEntity.ok(service.findById(bookId));
	}
	
	@GetMapping
	public ResponseEntity<PageResponse<BookResponse>> findAllBooks(
			@RequestParam(name = "page", defaultValue = "0", required = false) int page,
			@RequestParam(name = "size", defaultValue = "10", required = false) int size,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.findAllBooks(page,size,connectedUser));
	}
	
	@GetMapping("/owner")
	public ResponseEntity<PageResponse<BookResponse>> findAllBooksByOwner(
			@RequestParam(name = "page", defaultValue = "0",required = false ) int page,
			@RequestParam(name = "size", defaultValue = "10", required = false) int size,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.findAllBookByOwner(page,size,connectedUser));
	}
	
	@GetMapping("/borrowed")
	public ResponseEntity<PageResponse<BorrowedBookResponse>> findAllBorrowedBooks(
			@RequestParam(name = "page", defaultValue = "0",required = false ) int page,
			@RequestParam(name = "size", defaultValue = "10", required = false) int size,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.findAllBorrowedBooks(page,size,connectedUser));
	}
	
	@GetMapping("/returned")
	public ResponseEntity<PageResponse<BorrowedBookResponse>> findAllReturnedBooks(
			@RequestParam(name = "page", defaultValue = "0",required = false ) int page,
			@RequestParam(name = "size", defaultValue = "10", required = false) int size,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.findAllReturnedBooks(page,size,connectedUser));
	}
	
	@PatchMapping("/shareable/{book-id}")
	public ResponseEntity<Integer> updateShareableStatus(
			@PathVariable("book-id") Integer bookId,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.updateShareableStatus(bookId, connectedUser));
	}
	
	@PatchMapping("/archive/{book-id}")
	public ResponseEntity<Integer> updateArchiveStatus(
			@PathVariable("book-id") Integer bookId,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.updateArchiveStatus(bookId, connectedUser));
	}
	
	@PostMapping("/borrow/{book-id}")
	public ResponseEntity<Integer> borrowBook(
			@PathVariable("book-id") Integer bookId,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.borrowBook(bookId, connectedUser));
	}
	
	@PatchMapping("/borrow/return/{book-id}")
	public ResponseEntity<Integer> returnBorrowBook(
			@PathVariable("book-id") Integer bookId,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.returnBorrowBook(bookId, connectedUser));
	}
	
	@PatchMapping("/borrow/return/approve/{book-id}")
	public ResponseEntity<Integer> approveReturnBorrowBook(
			@PathVariable("book-id") Integer bookId,
			Authentication connectedUser
	) {
		return ResponseEntity.ok(service.approveReturnBorrowBook(bookId, connectedUser));
	}
	
	@PostMapping(value = "/cover/{book-id}", consumes = "multipart/form-data")
	public ResponseEntity<?> uploudBookCoverPicture(
			@PathVariable("book-id") Integer bookId,
			@Parameter()
			@RequestPart("file") MultipartFile file,
			Authentication connectedUser
	) {
		service.uploudBookCoverPicture(file, bookId, connectedUser);
		return ResponseEntity.accepted().build();
	}
	
	
}
