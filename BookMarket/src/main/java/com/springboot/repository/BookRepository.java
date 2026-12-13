package com.springboot.repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.springboot.domain.Book;

public interface BookRepository {
	List<Book> getAllBookList();
	Book getBookById(String bookId);
	void setNewBook(Book book);
	void setUpdateBook(Book book);        // 도서 정보 수정
	void setDeleteBook(String bookID);    // 도서 삭제
	List<Book> getBookListByCategory(String category);
	Set<Book> getBookListByFilter(Map<String, List<String>> filter);


}
