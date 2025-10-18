package com.global.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Integer>, JpaSpecificationExecutor<Book> {

	@Query("""
			Select book
			From Book book
			Where book.archived = false
			And book.sharable = true
			And book.owner.id != :userId
			""")
	Page<Book> findAllDisplayableBook(Pageable pageable, Integer userId);

}
