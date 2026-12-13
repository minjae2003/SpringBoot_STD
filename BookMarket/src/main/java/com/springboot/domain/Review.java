package com.springboot.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Entity
@Data
public class Review {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;                 // 리뷰 번호

	private String bookId;           // 리뷰 대상 도서ID

	@ManyToOne                       // N:1 단방향 (리뷰 여러 개 → 회원 1명)
	@JoinColumn(name = "member_num")
	private Member member;           // 작성자

	@Min(value = 1, message = "별점을 선택해 주세요.")
	@Max(value = 5, message = "별점은 5점까지 입니다.")
	private int rating;              // 별점 1~5

	@NotBlank(message = "리뷰 내용을 입력해 주세요.")
	@Size(max = 500, message = "리뷰는 500자 이내로 작성해 주세요.")
	@Column(length = 500)
	private String content;          // 리뷰 내용

	private String createdDate;      // 작성일 (yyyy-MM-dd)
}
