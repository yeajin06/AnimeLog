<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<nav class="navbar navbar-dark bg-dark">
  <div class="container">
    <a class="navbar-brand" href="${pageContext.request.contextPath}/anime/list">AnimeLog</a>
    <div class="d-flex align-items-center gap-2">
	  <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/stats">통계</a>
	  <c:choose>
        <c:when test="${not empty sessionScope.loginUser}">
          <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/watch">내 시청 목록</a>
          <span class="text-white small"><c:out value="${sessionScope.loginUser.name}"/>님</span>
          <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/logout">로그아웃</a>
        </c:when>
        <c:otherwise>
          <a class="btn btn-outline-light btn-sm" href="${pageContext.request.contextPath}/auth/login.jsp">로그인</a>
          <a class="btn btn-primary btn-sm" href="${pageContext.request.contextPath}/auth/register.jsp">회원가입</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</nav>