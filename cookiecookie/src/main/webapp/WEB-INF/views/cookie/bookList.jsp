<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<html>
<head>
    <meta charset="UTF-8">
    <title>책 목록</title>
    <style>
        .book-list {
            display: flex;
            flex-wrap: wrap;
        }
        .book-item {
            width: 18%; /* 약 5개씩 배치 */
            box-sizing: border-box;
            margin: 1%;
            border: 1px solid #ccc;
            padding: 10px;
            text-align: center;
        }
    </style>
</head>
<body>

<h3>책 목록</h3>

<div class="book-list">
    <c:forEach var="book" items="${books}">
        <div class="book-item">
            <p>책제목: ${book.title}</p>
            <p>가격: ${book.price}</p>
            <form action="addToCart" method="post">
                <input type="hidden" name="bookId" value="${book.book_id}" />
                <input type="hidden" name="bookName" value="${book.title}" />
                <input type="hidden" name="price" value="${book.price}" />
                <button type="submit">장바구니 담기</button>
            </form>
        </div>
    </c:forEach>
</div>

<form action="cart" method="get" style="margin-top:20px;">
    <button type="submit">장바구니 이동</button>
</form>

<!-- 화면 밑으로 이동 버튼 추가 -->
<button onclick="window.scrollTo(0, document.body.scrollHeight);" 
        style="position: fixed; bottom: 20px; right: 20px; padding: 10px 15px; font-size: 14px;">
    맨 아래로 이동
</button>

<c:if test="${not empty message}">
    <p style="color: green; font-weight: bold;">${message}</p>
</c:if>

</body>
</html>
