package com.springboot.service;


import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import com.springboot.domain.Member;
import com.springboot.repository.MemberRepository;
import com.springboot.repository.ReviewRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class MemberService implements UserDetailsService {


    private final MemberRepository memberRepository;
    private final ReviewRepository reviewRepository;

    public Member saveMember(Member member){
        validateDuplicateMember(member);
        return memberRepository.save(member);
    }

    public Member getMemberById(String memberId){
    	Member member = memberRepository.findByMemberId(memberId);
    	 System.out.println("22222   "+ member.getMemberId());
        return member;
    }
   
    public void deleteMember(String memberId){
    	Member member = memberRepository.findByMemberId(memberId);
    	reviewRepository.deleteByMember(member);   // 회원이 쓴 리뷰 먼저 삭제
    	memberRepository.deleteById(member.getNum());
    	 
        
    }    
  
     private void validateDuplicateMember(Member member){
    	 Member findMember = memberRepository.findByMemberId(member.getMemberId());
    	 if(findMember != null){
    		 throw new IllegalStateException("이미 가입된 회원입니다.");
    	}
     }
     
     @Override
     public UserDetails loadUserByUsername(String id) throws UsernameNotFoundException {

    	 System.out.println("11111111111   "+ id);
    	 Member member = memberRepository.findByMemberId(id);
    	 System.out.println("22222   "+ member);
    	 if(member == null){
    		 throw new UsernameNotFoundException(id);
    	 }

    	 return User.builder()
    			 .username(member.getMemberId())
    			 .password(member.getPassword())
    			 .roles(member.getRole().toString())
    			 .build();
     }

}