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

/**
 * 도서 정보 도메인 클래스
 * - @Entity / @Table : JPA가 이 클래스를 book 테이블과 연결한다 (ddl-auto=update 시 테이블 자동 생성).
 * - @Column(name=...) : 필드와 DB 컬럼명을 연결한다.
 *   컬럼명을 소문자로 쓴 이유: 스프링 기본 이름 규칙은 b_bookId → b_book_id 처럼 바꾸기 때문.
 *   MySQL은 컬럼명 대소문자를 구분하지 않으므로 JDBC SQL의 b_bookId와 같은 컬럼으로 인식된다.
 * - 도서 조회·등록·수정·삭제는 BookRepositoryImpl(JdbcTemplate)에서 처리한다.
 */
@Data
@Entity
@Table(name = "book")
public class Book {

	@Id                                      // 기본 키
	@Column(name = "b_bookid", length = 10)
	@BookId                                  // 사용자 정의 유효성 검사: 이미 있는 도서ID면 오류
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

	@Transient   // DB 컬럼이 아님: 업로드된 파일 자체는 폴더에 저장하고 DB에는 fileName만 저장
	private MultipartFile bookImage;//업로드 이미지 (DB 저장 안 함)
}