package com.springboot.domain;

import java.math.BigDecimal;

import org.springframework.web.multipart.MultipartFile;

import com.springboot.validator.BookId;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "book")
public class Book {

	@Id
	@Column(name = "b_bookid", length = 10)
	@BookId
	private String bookId;//도서id

	@Column(name = "b_name", length = 30)
	private String name;//도서 제목

	@Column(name = "b_unitprice")
	private BigDecimal unitPrice;//가격

	@Column(name = "b_author", length = 50)
	private String author;//저자

	@Column(name = "b_description", columnDefinition = "TEXT")
	private String description;//설명

	@Column(name = "b_publisher", length = 20)
	private String publisher;//출판사

	@Column(name = "b_category", length = 20)
	private String category;//분류

	@Column(name = "b_unitsinstock")
	private long unitsInStock;//재고수

	@Column(name = "b_releasedate", length = 20)
	private String releaseDate;//출판일(년/월)

	@Column(name = "b_condition", length = 20)
	private String condition;//신규도서or중고도서or 전자책

	@Column(name = "b_filename", length = 20)
	private String fileName;

	@Transient
	private MultipartFile bookImage;//업로드 이미지 (DB 저장 안 함)
}