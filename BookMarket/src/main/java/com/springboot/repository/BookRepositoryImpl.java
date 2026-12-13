package com.springboot.repository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.springboot.domain.Book;
import com.springboot.exception.BookIdException;

/**
 * 도서 저장소 (퍼시스턴스 계층)
 * - JdbcTemplate으로 MySQL의 book 테이블에 직접 SQL을 실행한다.
 * - 조회 결과(ResultSet)는 BookRowMapper가 Book 객체로 변환한다.
 */
@Repository
public class BookRepositoryImpl implements BookRepository {

	// application.properties의 datasource 설정으로 스프링이 만들어 주입하는 JDBC 도우미 객체
	@Autowired
	private JdbcTemplate jdbcTemplate;

	// 전체 도서 목록 (DB 조회)
	@Override
	public List<Book> getAllBookList() {
		String sql = "SELECT * FROM book";
		List<Book> listOfBooks = jdbcTemplate.query(sql, new BookRowMapper());
		return listOfBooks;
	}

	// 도서 ID로 조회
	// 1) count(*)로 도서가 있는지 확인 → 2) 있으면 한 건 조회 → 없으면 BookIdException 발생
	//    (BookIdValidator가 이 예외로 "아직 없는 ID"인지 판단한다)
	@Override
	public Book getBookById(String bookId) {
		Book bookInfo = null;
		String sql = "SELECT count(*) FROM book where b_bookId=?";
		int rowCount = jdbcTemplate.queryForObject(sql, Integer.class, bookId);
		if (rowCount != 0) {
			sql = "SELECT * FROM book where b_bookId=?";
			bookInfo = jdbcTemplate.queryForObject(sql, new BookRowMapper(), bookId);
		}
		if (bookInfo == null)
			throw new BookIdException(bookId);

		return bookInfo;
	}

	// 분류로 조회
	@Override
	public List<Book> getBookListByCategory(String category) {
		List<Book> booksByCategory = new ArrayList<Book>();
		String sql = "SELECT * FROM book where b_category LIKE '%" + category + "%'";
		booksByCategory = jdbcTemplate.query(sql, new BookRowMapper());
		return booksByCategory;
	}

	// 출판사 + 분류 필터 조회 (예: /books/filter/bookFilter;publisher=길벗;category=IT전문서)
	// 출판사 조건 결과와 분류 조건 결과를 각각 구한 뒤 retainAll()로 교집합만 남긴다.
	@Override
	public Set<Book> getBookListByFilter(Map<String, List<String>> filter) {
		Set<Book> booksByPublisher = new HashSet<Book>();
		Set<Book> booksByCategory = new HashSet<Book>();

		Set<String> booksByFilter = filter.keySet();

		if (booksByFilter.contains("publisher")) {
			for (int j = 0; j < filter.get("publisher").size(); j++) {
				String publisherName = filter.get("publisher").get(j);
				String sql = "SELECT * FROM book where b_publisher LIKE '%" + publisherName + "%'";
				List<Book> book = jdbcTemplate.query(sql, new BookRowMapper());
				booksByPublisher.addAll(book);
			}
		}

		if (booksByFilter.contains("category")) {
			for (int i = 0; i < filter.get("category").size(); i++) {
				String category = filter.get("category").get(i);
				String sql = "SELECT * FROM book where b_category LIKE '%" + category + "%'";
				List<Book> list = jdbcTemplate.query(sql, new BookRowMapper());
				booksByCategory.addAll(list);
			}
		}

		booksByCategory.retainAll(booksByPublisher);   // 두 조건을 모두 만족하는 도서만 남김
		return booksByCategory;
	}

	// 신규 도서 등록 : ? 자리에 순서대로 값이 들어간다
	@Override
	public void setNewBook(Book book) {
		String SQL = "INSERT INTO book (b_bookId, b_name, b_unitPrice, b_author, b_description, b_publisher, b_category, b_unitsInStock, b_releaseDate, b_condition, b_fileName) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		jdbcTemplate.update(SQL, book.getBookId(), book.getName(), book.getUnitPrice(), book.getAuthor(),
				book.getDescription(), book.getPublisher(), book.getCategory(), book.getUnitsInStock(),
				book.getReleaseDate(), book.getCondition(), book.getFileName());
	}

	// 도서 수정
	// - 새 이미지를 올렸으면(fileName != null) 파일명까지 수정
	// - 이미지를 올리지 않았으면 b_fileName은 그대로 두고 나머지만 수정 (기존 이미지 유지)
	@Override
	public void setUpdateBook(Book book) {
		if (book.getFileName() != null) {
			String SQL = "UPDATE book SET b_name = ?, b_unitPrice = ?, b_author = ?, b_description = ?, b_publisher = ?, b_category = ?, b_unitsInStock = ?, b_releaseDate = ?, b_condition = ?, b_fileName = ? where b_bookId = ?";
			jdbcTemplate.update(SQL, book.getName(), book.getUnitPrice(), book.getAuthor(), book.getDescription(),
					book.getPublisher(), book.getCategory(), book.getUnitsInStock(), book.getReleaseDate(),
					book.getCondition(), book.getFileName(), book.getBookId());
		} else {
			String SQL = "UPDATE book SET b_name = ?, b_unitPrice = ?, b_author = ?, b_description = ?, b_publisher = ?, b_category = ?, b_unitsInStock = ?, b_releaseDate = ?, b_condition = ? where b_bookId = ?";
			jdbcTemplate.update(SQL, book.getName(), book.getUnitPrice(), book.getAuthor(), book.getDescription(),
					book.getPublisher(), book.getCategory(), book.getUnitsInStock(), book.getReleaseDate(),
					book.getCondition(), book.getBookId());
		}
	}

	// 도서 삭제 : 도서ID가 일치하는 행 삭제 (리뷰 삭제는 서비스 계층에서 먼저 처리)
	public void setDeleteBook(String bookID) {
		String SQL = "DELETE from book where b_bookId = ?";
		jdbcTemplate.update(SQL, bookID);
	}
}