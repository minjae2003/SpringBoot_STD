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

@Controller
@RequestMapping("/reviews")
public class ReviewController {

	@Autowired
	private ReviewService reviewService;

	@Autowired
	private BookService bookService;

	// 리뷰 등록
	@PostMapping("/add")
	public String addReview(@RequestParam("bookId") String bookId,
			@Valid @ModelAttribute("review") Review review, BindingResult bindingResult,
			Authentication authentication, Model model) {

		UserDetails userDetails = (UserDetails) authentication.getPrincipal();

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

	// 리뷰 삭제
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
