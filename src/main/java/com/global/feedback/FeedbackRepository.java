package com.global.feedback;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {

	@Query ("""
			Select fd
			From Feedback fd
			Where fd.book.id = :bookId
			""")
	Page<Feedback> findAllByBook(Integer bookId, Pageable pageable);

}
