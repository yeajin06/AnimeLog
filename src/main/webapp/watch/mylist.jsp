<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>내 시청 목록 - AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<jsp:include page="/common/navbar.jsp"/>

<div class="container my-4">
  <h4 class="mb-3">내 시청 목록</h4>

  <ul class="nav nav-pills mb-3">
    <li class="nav-item">
      <a class="nav-link ${empty state ? 'active' : ''}" href="${pageContext.request.contextPath}/watch">전체</a>
    </li>
    <c:forEach var="s" items="${states}">
      <li class="nav-item">
        <c:url var="tabUrl" value="/watch"><c:param name="state" value="${s}"/></c:url>
        <a class="nav-link ${s == state ? 'active' : ''}" href="${tabUrl}"><c:out value="${s}"/></a>
      </li>
    </c:forEach>
  </ul>

  <c:choose>
    <c:when test="${empty items}">
      <div class="alert alert-secondary text-center">
        기록이 없습니다. <a href="${pageContext.request.contextPath}/anime/list">애니 목록</a>에서 추가해 보세요.
      </div>
    </c:when>
    <c:otherwise>
      <div class="list-group">
        <c:forEach var="w" items="${items}">
          <div class="list-group-item">
            <div class="d-flex gap-3">
              <c:if test="${not empty w.posterUrl}">
                <img src="${w.posterUrl}" alt="포스터" style="width:70px; height:100px; object-fit:cover;">
              </c:if>
              <div class="flex-grow-1">
                <h6 class="mb-1">
                  <a class="text-dark text-decoration-none"
                     href="${pageContext.request.contextPath}/anime/detail?id=${w.kitsuId}">
                    <c:out value="${w.title}"/>
                  </a>
                </h6>
                <span class="badge text-bg-primary"><c:out value="${w.state}"/></span>
                <c:if test="${w.myRating != null}">
                  <span class="ms-2 fw-bold text-primary">내 별점 ${w.myRating} / 10</span>
                </c:if>
                <p class="mb-1 mt-2 small"><c:out value="${w.memo}"/></p>
                <small class="text-muted">${w.createdAt}</small>
              </div>
              <form action="${pageContext.request.contextPath}/watch" method="post"
                    onsubmit="return confirm('삭제할까요?');">
                <input type="hidden" name="action" value="delete">
                <input type="hidden" name="kitsuId" value="${w.kitsuId}">
                <input type="hidden" name="from" value="list">
                <button class="btn btn-outline-danger btn-sm">삭제</button>
              </form>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>
</div>
</body>
</html>