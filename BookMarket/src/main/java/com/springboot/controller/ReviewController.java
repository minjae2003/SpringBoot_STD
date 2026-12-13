package com.springboot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.springboot.domain.Review;
import com.springboot.service.BookService;
import com.springboot.service.ReviewService;

import jakarta.validation.Valid;

/**
 * 리뷰 등록·삭제 요청을 처리하는 컨트롤러 (/reviews/**)
 * - SecurityConfig에서 /reviews/**는 authenticated()로 막혀 있어 로그인한 사용자만 들어온다.
 * - Authentication : 스프링 시큐리티가 넣어 주는 로그인 사용자 정보
 */
@Controller
@RequestMapping("/reviews")
public class ReviewController {

	@Autowired
	private ReviewService reviewService;

	@Autowired
	private BookService bookService;

	// 리뷰 등록 (POST /reviews/add)
	// - @Valid : Review의 @Min/@Max/@NotBlank/@Size 검사, 결과는 BindingResult에 담김
	// - 성공하면 상세페이지로 리다이렉트 (새로고침 시 중복 등록 방지)
	@PostMapping("/add")
	public String addReview(@RequestParam("bookId") String bookId,
			@Valid @ModelAttribute("review") Review review, BindingResult bindingResult,
			Authentication authentication, Model model) {

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();   // 로그인 사용자 정보

		// 유효성 검사 오류 → 상세페이지를 다시 보여주며 오류 메시지 출력
		if (bindingResult.hasErrors()) {
			model.addAttribute("book", bookService.getBookById(bookId));
			model.addAttribute("reviewList", reviewService.getReviewList(bookId));
			model.addAttribute("avgRating", reviewService.getAvgRating(bookId));
			model.addAttribute("loginId", userDetails.getUsername());
			return "book";
		}

		reviewService.addReview(review, bookId, userDetails.getUsername());
		return "redirect:/books/book?id=" + bookId;
	}

	// 리뷰 삭제 (POST /reviews/delete)
	// - 사용자의 권한 목록에 ROLE_ADMIN이 있는지 확인해 관리자 여부를 판단한다.
	@PostMapping("/delete")
	public String deleteReview(@RequestParam("id") Long reviewId,
			@RequestParam("bookId") String bookId, Authentication authentication) {

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();

		boolean isAdmin = false;
		for (GrantedAuthority authority : userDetails.getAuthorities()) {
			if (authority.getAuthority().equals("ROLE_ADMIN"))
				isAdmin = true;
		}

		reviewService.deleteReview(reviewId, userDetails.getUsername(), isAdmin);
		return "redirect:/books/book?id=" + bookId;
	}

	// 폼에서 별점과 내용만 바인딩 (id, member 등 조작 방지)
	@InitBinder("review")
	public void initBinder(WebDataBinder binder) {
		binder.setAllowedFields("rating", "content");
	}
}
