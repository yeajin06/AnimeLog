<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
  <style>
    .poster { height: 260px; object-fit: cover; background: #e9ecef; }
    .poster-empty { height: 260px; background: #e9ecef; }
    .card-title { font-size: 1rem; min-height: 2.6em; }
  </style>
</head>
<body class="bg-light">
	<jsp:include page="/common/navbar.jsp"/>

<div class="container my-4">

  <!-- 검색 / 필터 / 정렬 -->
  <form class="row g-2 mb-3" action="${pageContext.request.contextPath}/anime/list" method="get">
    <div class="col-md-5">
      <input type="text" name="keyword" class="form-control" placeholder="제목으로 검색"
             value="<c:out value='${keyword}'/>">
    </div>
    <div class="col-md-3">
      <select name="category" class="form-select">
        <option value="0">전체 장르</option>
        <c:forEach var="cat" items="${categories}">
          <option value="${cat.categoryId}" ${cat.categoryId == category ? 'selected' : ''}>
            <c:out value="${cat.title}"/>
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="col-md-2">
      <select name="sort" class="form-select">
        <option value="popular" ${sort == 'popular' ? 'selected' : ''}>인기순</option>
        <option value="rating"  ${sort == 'rating'  ? 'selected' : ''}>평점순</option>
        <option value="latest"  ${sort == 'latest'  ? 'selected' : ''}>최신순</option>
      </select>
    </div>
    <div class="col-md-2">
      <button type="submit" class="btn btn-primary w-100">검색</button>
    </div>
  </form>

  <p class="text-secondary">검색 결과 <strong>${totalCount}</strong>건</p>

  <!-- 카드 목록 -->
  <c:choose>
    <c:when test="${empty animeList}">
      <div class="alert alert-warning text-center">검색 결과가 없습니다.</div>
    </c:when>
    <c:otherwise>
      <div class="row row-cols-2 row-cols-md-4 g-3">
        <c:forEach var="a" items="${animeList}">
          <div class="col">
            <div class="card h-100 shadow-sm">
              <c:choose>
                <c:when test="${not empty a.posterUrl}">
                  <img src="${a.posterUrl}" class="card-img-top poster" alt="포스터">
                </c:when>
                <c:otherwise><div class="poster-empty"></div></c:otherwise>
              </c:choose>
              <div class="card-body">
                <h5 class="card-title">
				  <a class="text-dark text-decoration-none"
				     href="${pageContext.request.contextPath}/anime/detail?id=${a.kitsuId}">
				    <c:out value="${a.title}"/>
				  </a>
				</h5>
                <p class="small text-secondary mb-1">
                  <c:out value="${a.subtype}"/>
                  <c:if test="${a.episodeCount != null}"> · ${a.episodeCount}화</c:if>
                </p>
                <c:if test="${a.averageRating != null}">
                  <p class="fw-bold text-primary mb-0">
                    평점 <fmt:formatNumber value="${a.averageRating / 10}" pattern="0.0"/>
                  </p>
                </c:if>
              </div>
            </div>
          </div>
        </c:forEach>
      </div>
    </c:otherwise>
  </c:choose>

  <!-- 페이지 이동 -->
  <nav class="mt-4">
    <ul class="pagination justify-content-center">
      <c:forEach begin="1" end="${totalPages}" var="p">
        <c:url var="pageUrl" value="/anime/list">
          <c:param name="keyword" value="${keyword}"/>
          <c:param name="category" value="${category}"/>
          <c:param name="sort" value="${sort}"/>
          <c:param name="page" value="${p}"/>
        </c:url>
        <li class="page-item ${p == page ? 'active' : ''}">
          <a class="page-link" href="${pageUrl}">${p}</a>
        </li>
      </c:forEach>
    </ul>
  </nav>

  <p class="text-muted small text-center">데이터 출처: Kitsu API</p>
</div>
</body>
</html>