package com.springboot.repository;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;


import org.springframework.jdbc.core.RowMapper;

import com.springboot.domain.Book;

import lombok.Data;
/**
 * SELECT 결과의 한 행(ResultSet)을 Book 객체 하나로 바꿔 주는 클래스
 * - jdbcTemplate.query(sql, new BookRowMapper()) 처럼 사용하면 행마다 mapRow()가 호출된다.
 * - rs.getString(1)의 숫자는 컬럼 순서(1부터 시작)이며, book.sql의 CREATE TABLE 순서와 같다.
 */
@Data
public class BookRowMapper implements RowMapper<Book>{ 
	
	
	
	
	public Book mapRow(ResultSet rs, int rowNum) throws SQLException {     
		   Book book = new Book();
		   book.setBookId(rs.getString(1));          // 1: b_bookId
		   book.setName(rs.getString(2));            // 2: b_name
		   book.setUnitPrice(new BigDecimal(rs.getInt(3)));   // 3: b_unitPrice (INTEGER → BigDecimal)
		   book.setAuthor(rs.getString(4));          // 4: b_author
		   book.setDescription(rs.getString(5));     // 5: b_description
		   book.setPublisher(rs.getString(6));       // 6: b_publisher
		   book.setCategory(rs.getString(7));        // 7: b_category
		   book.setUnitsInStock(rs.getLong(8));      // 8: b_unitsInStock		    	
		   book.setReleaseDate(rs.getString(9));     // 9: b_releaseDate
		   book.setCondition(rs.getString(10));      // 10: b_condition
		   book.setFileName(rs.getString(11));       // 11: b_fileName
		   return book;
	}
}
