package com.global.history;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BookTransactionHistoryRepository extends JpaRepository<BookTransactionHistory, Integer> {

	@Query("""
			Select history 
			From BookTransactionHistory history
			Where history.user.id = :userId
			""")
	Page<BookTransactionHistory> findAllBorrowedBooks(Pageable pageable, Integer userId);

	@Query("""
			Select history 
			From BookTransactionHistory history
			Where history.book.owner.id = :userId
			""")
	Page<BookTransactionHistory> findAllReturnedBooks(Pageable pageable, Integer userId);

	@Query("""
			Select (Count(*) > 0)
			From BookTransactionHistory bth
			Where bth.user.id = :userId
			And bth.book.id = :bookId
			And bth.returnApproved = false
			""")
	boolean isAlreadyBorrowedByUser(Integer bookId, Integer userId);

	@Query("""
			Select bth
			From BookTransactionHistory bth
			Where bth.user.id = :userId
			And bth.book.id = :bookId
			And bth.returned = false
			And bth.returnApproved = false
			""")
	
	Optional<BookTransactionHistory> findByBookIdAndUserId(Integer bookId, Integer userId);

	@Query("""
			Select bth
			From BookTransactionHistory bth
			Where bth.book.owner.id = :userId
			And bth.book.id = :bookId
			And bth.returned = false
			And bth.returnApproved = false
			""")
	Optional<BookTransactionHistory> findByBookIdAndOwnerId(Integer bookId, Integer userId);

}
