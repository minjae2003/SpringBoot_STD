package com.springboot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.springboot.domain.Member;
import com.springboot.domain.Review;

import jakarta.transaction.Transactional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

	// 도서별 리뷰 목록 (최신순)
	@Query(value = "SELECT r FROM Review r WHERE r.bookId = :bookId ORDER BY r.id DESC")
	List<Review> selectByBookId(@Param("bookId") String bookId);

	// 도서별 평균 별점 (리뷰가 없으면 null)
	@Query(value = "SELECT AVG(r.rating) FROM Review r WHERE r.bookId = :bookId")
	Double selectAvgRating(@Param("bookId") String bookId);

	// 도서 삭제 시 해당 도서의 리뷰 전체 삭제
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM Review r WHERE r.bookId = :bookId")
	int deleteByBookId(@Param("bookId") String bookId);

	// 회원 탈퇴 시 해당 회원의 리뷰 전체 삭제
	@Transactional
	@Modifying
	@Query(value = "DELETE FROM Review r WHERE r.member = :member")
	int deleteByMember(@Param("member") Member member);
}
