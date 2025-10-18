package com.global.feedback;

import com.global.base.BaseEntity;
import com.global.book.Book;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public class Feedback extends BaseEntity{

	private Double note;
	private String comment;
	
	@ManyToOne
	@JoinColumn(name = "book_id")
	private Book book;
}
