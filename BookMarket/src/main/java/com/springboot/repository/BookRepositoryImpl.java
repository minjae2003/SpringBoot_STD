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

@Repository
public class BookRepositoryImpl implements BookRepository {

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

	// 출판사 + 분류 필터 조회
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

		booksByCategory.retainAll(booksByPublisher);
		return booksByCategory;
	}

	// 신규 도서 등록
	@Override
	public void setNewBook(Book book) {
		String SQL = "INSERT INTO book (b_bookId, b_name, b_unitPrice, b_author, b_description, b_publisher, b_category, b_unitsInStock, b_releaseDate, b_condition, b_fileName) "
				+ "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

		jdbcTemplate.update(SQL, book.getBookId(), book.getName(), book.getUnitPrice(), book.getAuthor(),
				book.getDescription(), book.getPublisher(), book.getCategory(), book.getUnitsInStock(),
				book.getReleaseDate(), book.getCondition(), book.getFileName());
	}

	// 도서 수정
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

	// 도서 삭제
	public void setDeleteBook(String bookID) {
		String SQL = "DELETE from book where b_bookId = ?";
		jdbcTemplate.update(SQL, bookID);
	}
}