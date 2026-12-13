package com.springboot.service;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.domain.Book;
import com.springboot.repository.BookRepository;

@Service
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepository bookRepository;

    // 도서 삭제 시 해당 도서의 리뷰도 함께 지우기 위해 사용
    @Autowired
    private ReviewService reviewService;

    @Override
    public List<Book> getAllBookList() {
        List<Book> books = bookRepository.getAllBookList();
        return books;
    }

    public Book getBookById(String bookId) {
        Book bookById = bookRepository.getBookById(bookId);
        return bookById;
    }

    @Override
    public List<Book> getBookListByCategory(String category) {
        List<Book> booksByCategory =
                bookRepository.getBookListByCategory(category);

        return booksByCategory;
    }
    public Set<Book> getBookListByFilter(Map<String, List<String>> filter){
    	Set<Book> booksByFilter = bookRepository.getBookListByFilter(filter);
    	return booksByFilter;
    }
    public void setNewBook(Book book) {
    	bookRepository.setNewBook(book);
    }
    // 도서 정보 수정 → 리포지토리에 위임
    public void setUpdateBook(Book book) {
    	bookRepository.setUpdateBook(book);
    }
    // 도서 삭제
    // review 테이블이 bookId로 도서를 참조하므로, 리뷰를 먼저 지우고 도서를 지운다.
    public void setDeleteBook(String bookID) {
    	reviewService.deleteReviewsByBook(bookID);   // 도서의 리뷰 먼저 삭제
    	bookRepository.setDeleteBook(bookID);
    }
}