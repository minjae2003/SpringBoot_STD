package com.springboot;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.springboot.domain.Member;
import com.springboot.domain.Role;
import com.springboot.service.MemberService;


//@EnableJpaAuditing
@SpringBootApplication
public class BookMarketApplication {
	
		
  	public static void main(String[] args) {
		SpringApplication.run(BookMarketApplication.class, args);
		
        
	}
 	
 @Bean
     public CommandLineRunner run(MemberService memberService) throws Exception {
         return (String[] args) -> {
        	 Member member = new Member();
     		
             member.setMemberId("Admin");
             member.setName("관리자");
             member.setPhone("");
             member.setEmail("");
             member.setAddress("");
             String password = new BCryptPasswordEncoder().encode("Admin1234");
             member.setPassword(password);
             member.setRole(Role.ADMIN);
     		
             try {
                 memberService.saveMember(member);  
             } catch (IllegalStateException e) {
                 System.out.println("관리자 계정이 이미 존재합니다. 등록을 건너뜁니다.");
             }
            
         };
     }
  	 
  	/*@Bean
    public ApplicationRunner applicationRunner() {
  		Member member = new Member();
		member.createAdmin();
		System.out.println("11111111111   "+ member);
		memberService.saveMember(member);
        return args -> System.out.println("member");
    }
*/
}
