<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>로그인 - AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<jsp:include page="/common/navbar.jsp"/>
<div class="container my-5" style="max-width: 420px;">
  <div class="card shadow-sm"><div class="card-body p-4">
    <h4 class="mb-3 text-center">로그인</h4>
    <c:if test="${param.registered == '1'}">
      <div class="alert alert-success">회원가입이 완료되었습니다. 로그인해 주세요.</div>
    </c:if>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>
    <form action="${pageContext.request.contextPath}/login" method="post">
      <div class="mb-3">
        <label class="form-label">아이디</label>
        <input type="text" name="userid" class="form-control" required>
      </div>
      <div class="mb-3">
        <label class="form-label">비밀번호</label>
        <input type="password" name="password" class="form-control" required>
      </div>
      <button type="submit" class="btn btn-primary w-100">로그인</button>
    </form>
    <p class="text-center mt-3 mb-0 small">
      계정이 없나요? <a href="${pageContext.request.contextPath}/auth/register.jsp">회원가입</a>
    </p>
  </div></div>
</div>
</body>
</html>