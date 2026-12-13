package com.springboot.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.springboot.domain.Book;

/**
 * Book 엔티티용 JPA 리포지토리
 * - 메서드 이름만으로 쿼리가 만들어진다 (findByCategory → WHERE b_category = ?).
 * - 현재 도서 CRUD는 BookRepositoryImpl(JdbcTemplate)을 사용하므로 이 인터페이스는 사용되지 않는다.
 */
public interface BookJpaRepository extends JpaRepository<Book, String> {
	List<Book> findByCategory(String category);
	List<Book> findByPublisherIgnoreCase(String publisher);
}