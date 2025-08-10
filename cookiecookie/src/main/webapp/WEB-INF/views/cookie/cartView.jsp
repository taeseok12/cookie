<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>장바구니</title>
</head>
<body>

<c:if test="${not empty cartItems}">
    <c:forEach var="item" items="${cartItems}">
        <div style="margin-bottom:10px; border-bottom:1px solid #ccc; padding-bottom:5px;">
            책 번호: ${item.book_id} <br/>
            책 제목: ${item.title} <br/>
            가격: ${item.price} <br/>
            수량: ${item.quantity} <br/>
            <form action="cart/remove" method="post" style="margin-top:5px;">
                <input type="hidden" name="bookId" value="${item.book_id}" />
                <button type="submit">삭제</button>
            </form>
        </div>
    </c:forEach>
</c:if>

<c:if test="${empty cartItems}">
    <p>empty</p>
</c:if>


<br/>

<a href="bookList">목록으로 이동</a>

<form action="cart/clear" method="post" style="margin-top:10px;">
    <button type="submit">장바구니 비우기</button>
</form>

</body>
</html>
