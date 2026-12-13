function addToCart(bookid) {
   
   if (confirm("장바구니에 도서를 추가하시겠습니까?")==true){
	
		document.addForm.action="/BookMarket/cart/book/"+bookid;			
   		document.addForm.submit();   
   }
   
    
}

function removeFromCart(bookid, cartId) {
	
	   document.removeForm.action = "/BookMarket/cart/book/"+bookid;		
	   document.removeForm.submit();	  
	   setTimeout('location.reload()',10); 
}

function clearCart(cartId) {
	
	if (confirm("모든 도서를 장바구니에서 삭제하시겠습니까?")==true){
		
	   document.clearForm.submit();
	   setTimeout('location.reload()',10); 
	
	}
}
// 도서 삭제 확인창
// 상세페이지 [삭제] 버튼에서 호출 → [확인]을 누르면 /books/delete?id=도서ID 로 이동해 삭제 처리
function deleteConfirm(id) {
	if (confirm("삭제 합니다!!") == true) location.href = "/BookMarket/books/delete?id=" + id;
	else return;
}
