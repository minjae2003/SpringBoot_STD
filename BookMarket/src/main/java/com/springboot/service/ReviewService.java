package com.springboot.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.springboot.domain.Member;
import com.springboot.domain.Review;
import com.springboot.repository.MemberRepository;
import com.springboot.repository.ReviewRepository;

/**
 * 리뷰 비즈니스 로직 (서비스 계층)
 * - 컨트롤러는 이 클래스만 호출하고, DB 처리는 ReviewRepository에 맡긴다.
 * - 삭제 권한(작성자 본인 또는 관리자)을 화면이 아닌 서버에서 한 번 더 확인한다.
 */
@Service
public class ReviewService {

	@Autowired
	private ReviewRepository reviewRepository;

	@Autowired
	private MemberRepository memberRepository;

	// 도서별 리뷰 목록
	public List<Review> getReviewList(String bookId) {
		return reviewRepository.selectByBookId(bookId);
	}

	// 도서별 평균 별점 (소수점 첫째 자리까지, 리뷰 없으면 0)
	public double getAvgRating(String bookId) {
		Double avg = reviewRepository.selectAvgRating(bookId);
		if (avg == null)
			return 0;
		return Math.round(avg * 10) / 10.0;
	}

	// 리뷰 등록
	public void addReview(Review review, String bookId, String memberId) {
		Member member = memberRepository.findByMemberId(memberId);   // 로그인 아이디로 작성자 조회
		// 폼에서는 별점·내용만 받으므로 나머지 값은 서버에서 채운다
		review.setBookId(bookId);
		review.setMember(member);
		review.setCreatedDate(LocalDate.now().toString());
		reviewRepository.save(review);
	}

	// 리뷰 삭제 (작성자 본인 또는 관리자만)
	public void deleteReview(Long reviewId, String memberId, boolean isAdmin) {
		Review review = reviewRepository.findById(reviewId).orElse(null);
		if (review == null)
			return;
		// 관리자이거나, 리뷰 작성자 아이디와 로그인 아이디가 같을 때만 삭제
		if (isAdmin || review.getMember().getMemberId().equals(memberId)) {
			reviewRepository.deleteById(reviewId);
		}
	}

	// 도서 삭제 시 리뷰 함께 삭제
	public void deleteReviewsByBook(String bookId) {
		reviewRepository.deleteByBookId(bookId);
	}
}
