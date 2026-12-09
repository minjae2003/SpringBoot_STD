package com.springboot.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.springboot.domain.Book;

public interface BookJpaRepository extends JpaRepository<Book, String> {
	List<Book> findByCategory(String category);
	List<Book> findByPublisherIgnoreCase(String publisher);
}