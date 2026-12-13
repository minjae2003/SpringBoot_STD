package com.springboot.controller;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.MatrixVariable;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import com.springboot.domain.Book;
import com.springboot.domain.Review;
import com.springboot.service.BookService;
import com.springboot.service.ReviewService;

import jakarta.validation.Valid;

@Controller
@RequestMapping(value = "/books")
public class BookController {

    @Autowired
    private BookService bookService;

    // 상세페이지에 리뷰 목록·평균 별점을 함께 보여주기 위해 주입
    @Autowired
    private ReviewService reviewService;

    @Value("${file.uploadDir}")
    String fileDir;

    @GetMapping
    public String requestBookList(Model model) {

        List<Book> list = bookService.getAllBookList();

        model.addAttribute("bookList", list);

        return "books";
    }

    @GetMapping("/all")
    public ModelAndView requestAllBooks() {

        ModelAndView modelAndView = new ModelAndView();

        List<Book> list = bookService.getAllBookList();

        modelAndView.addObject("bookList", list);

        modelAndView.setViewName("books");

        return modelAndView;
    }

    /**
     * 도서 상세 정보 페이지 (GET /books/book?id=도서ID)
     * - 도서 정보와 함께 해당 도서의 리뷰 목록, 평균 별점을 모델에 담는다.
     * - Authentication : 로그인한 사용자 정보 (로그인하지 않았으면 null)
     *   → 화면에서 "내가 쓴 리뷰"에만 삭제 버튼을 보여주기 위해 loginId를 넘긴다.
     */
    @GetMapping("/book")
    public String requestBookById(
            @RequestParam("id") String bookId, Model model, Authentication authentication) {

        Book bookById = bookService.getBookById(bookId);

        model.addAttribute("book", bookById);

        // 상품 리뷰
        model.addAttribute("reviewList", reviewService.getReviewList(bookId));
        model.addAttribute("avgRating", reviewService.getAvgRating(bookId));
        model.addAttribute("review", new Review());   // 리뷰 작성 폼용 빈 객체
        if (authentication != null)
            model.addAttribute("loginId", authentication.getName());

        return "book";
    }

    @GetMapping("/{category}")
    public String requestBookByCategory(
            @PathVariable("category") String bookCategory,
            Model model) {

        List<Book> booksByCategory =
                bookService.getBookListByCategory(bookCategory);

        model.addAttribute("bookList", booksByCategory);

        return "books";
    }

    @GetMapping("/filter/{bookFilter}")
    public String requestBooksByFilter(
            @MatrixVariable(pathVar = "bookFilter")
            Map<String, List<String>> bookFilter,
            Model model) {

        Set<Book> booksByFilter =
                bookService.getBookListByFilter(bookFilter);

        model.addAttribute("bookList", booksByFilter);

        return "books";
    }

    @GetMapping("/add")
    public String requestAddBookForm(Model model) {

    	model.addAttribute("book",new Book());
        return "addBook";
        
        
    }

    @PostMapping("/add")
    public String submitAddNewBook(
            @Valid @ModelAttribute Book book, BindingResult bindingResult) {
    	if(bindingResult.hasErrors())
    		return "addBook";
        MultipartFile bookImage = book.getBookImage();

        if (bookImage != null && !bookImage.isEmpty()) {

            String saveName = bookImage.getOriginalFilename();

            File saveFile = new File(fileDir, saveName);

            try {
                bookImage.transferTo(saveFile);

            } catch (Exception e) {
                throw new RuntimeException(
                        "도서 이미지 업로드가 실패하였습니다", e);
            }

            book.setFileName(saveName);
        }

        bookService.setNewBook(book);

        return "redirect:/books";
    }

    @ModelAttribute
    public void addAttributes(Model model) {

        model.addAttribute("addTitle", "신규도서 등록");
    }

    /**
     * 폼 데이터 중 바인딩을 허용할 필드 목록 (화이트리스트)
     * - 여기에 없는 이름의 값은 Book 객체에 들어가지 않는다.
     * - 대소문자를 구분하므로 Book의 필드명(bookId)과 정확히 같아야 한다.
     */
    @InitBinder
    public void initBinder(WebDataBinder binder) {

        binder.setAllowedFields(
                "bookId",
                "name",
                "unitPrice",
                "author",
                "description",
                "publisher",
                "category",
                "unitsInStock",
                "releaseDate",
                "condition",
                "bookImage"
        );
    }
    /**
     * 도서 수정 페이지 열기 (GET /books/update?id=도서ID)
     * - 수정할 도서 정보를 DB에서 가져와 "book"으로 모델에 담고 updateForm.html을 보여준다.
     * - updateForm.html의 th:object="${book}"이 이 객체를 사용해 입력칸에 기존 값을 채운다.
     */
    @GetMapping("/update") 
	public String getUpdateBookForm(@ModelAttribute("updateBook") Book book, @RequestParam("id") String bookId, Model model) {
		Book bookById = bookService.getBookById(bookId);
		model.addAttribute("book", bookById);
		return "updateForm";
	} 
	   
	/**
	 * 도서 수정 처리 (POST /books/update)
	 * - 수정 폼에서 보낸 값이 @ModelAttribute로 Book 객체에 바인딩된다.
	 * - 새 이미지를 올린 경우에만 파일을 저장하고 fileName을 바꾼다.
	 *   (이미지를 올리지 않으면 fileName이 null → 리포지토리에서 기존 파일명을 유지)
	 * - 수정 후 도서 목록으로 리다이렉트한다.
	 */
	@PostMapping("/update") 
	public String processUpdatewBookForm(@ModelAttribute("updateBook") Book book) {
		
		MultipartFile bookImage = book.getBookImage();
					
		//String rootDirectory = fileDir;
		// 새 이미지 파일이 업로드된 경우에만 저장
		if (bookImage!=null && !bookImage.isEmpty()) {
			try {
				String fname = bookImage.getOriginalFilename(); 
				bookImage.transferTo(new File(fileDir + fname));   // 업로드 폴더에 파일 저장
				book.setFileName(fname);                           // DB에 저장할 파일명 변경
			} catch (Exception e) {
				throw new RuntimeException("Book Image saving failed", e);
			}
		}
		bookService.setUpdateBook(book);   // DB의 도서 정보 수정
		return "redirect:/books";
		
	} 
	/**
	 * 도서 삭제 처리 (GET /books/delete?id=도서ID)
	 * - 상세페이지 [삭제] 버튼 → controllers.js의 deleteConfirm() 확인창 → 이 주소로 이동
	 * - 서비스에서 해당 도서의 리뷰를 먼저 지운 뒤 도서를 삭제한다.
	 */
	@GetMapping("/delete")
	public String getDeleteBookForm(@RequestParam("id") String bookId) {
	    bookService.setDeleteBook(bookId);
	    return "redirect:/books";
	}
    
}