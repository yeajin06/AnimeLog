<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>회원가입 - AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<jsp:include page="/common/navbar.jsp"/>
<div class="container my-5" style="max-width: 420px;">
  <div class="card shadow-sm"><div class="card-body p-4">
    <h4 class="mb-3 text-center">회원가입</h4>
    <c:if test="${not empty error}">
      <div class="alert alert-danger"><c:out value="${error}"/></div>
    </c:if>
    <form action="${pageContext.request.contextPath}/register" method="post">
      <div class="mb-3">
        <label class="form-label">아이디 (영문·숫자·_ 4~20자)</label>
        <input type="text" name="userid" class="form-control" required
               value="<c:out value='${userid}'/>">
      </div>
      <div class="mb-3">
        <label class="form-label">이름</label>
        <input type="text" name="name" class="form-control" required
               value="<c:out value='${name}'/>">
      </div>
      <div class="mb-3">
        <label class="form-label">비밀번호 (4자 이상)</label>
        <input type="password" name="password" class="form-control" required>
      </div>
      <button type="submit" class="btn btn-primary w-100">가입하기</button>
    </form>
  </div></div>
</div>
</body>
</html>