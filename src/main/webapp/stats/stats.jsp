<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>통계 - AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
<jsp:include page="/common/navbar.jsp"/>

<div class="container my-4">

  <!-- 전체 통계 -->
  <div class="card shadow-sm mb-4">
    <div class="card-body">
      <h5 class="card-title">장르별 작품 수 TOP 10</h5>
      <p class="text-muted small">저장된 인기 애니 기준 · 막대는 작품 수, 오른쪽은 평균 평점(10점 만점)</p>
      <c:forEach var="g" items="${genres}">
        <div class="row align-items-center mb-2">
          <div class="col-3 col-md-2"><c:out value="${g.label}"/></div>
          <div class="col-6 col-md-8">
            <div class="progress" style="height: 22px;">
              <div class="progress-bar" style="width: ${g.pct}%">${g.cnt}</div>
            </div>
          </div>
          <div class="col-3 col-md-2 text-end small text-secondary">평점 ${g.avg}</div>
        </div>
      </c:forEach>
    </div>
  </div>

  <!-- 내 통계 -->
  <c:choose>
    <c:when test="${not empty sessionScope.loginUser}">
      <div class="card shadow-sm">
        <div class="card-body">
          <h5 class="card-title">내 시청 통계</h5>
          <div class="row text-center my-3">
            <c:forEach var="e" items="${myStates}">
              <div class="col-4 col-md-2">
                <div class="fs-3 fw-bold text-primary">${e.value}</div>
                <div class="small text-muted"><c:out value="${e.key}"/></div>
              </div>
            </c:forEach>
            <div class="col-6 col-md-3">
              <div class="fs-3 fw-bold text-primary">${myTotal}</div>
              <div class="small text-muted">전체 기록</div>
            </div>
            <div class="col-6 col-md-3">
              <div class="fs-3 fw-bold text-primary">
                <c:choose>
                  <c:when test="${myAvg != null}">${myAvg}</c:when>
                  <c:otherwise>-</c:otherwise>
                </c:choose>
              </div>
              <div class="small text-muted">내 평균 별점</div>
            </div>
          </div>

          <h6 class="mt-4">내가 많이 기록한 장르</h6>
          <c:choose>
            <c:when test="${empty myGenres}">
              <p class="text-muted small">아직 기록이 없습니다. 애니를 시청 목록에 추가해 보세요.</p>
            </c:when>
            <c:otherwise>
              <c:forEach var="g" items="${myGenres}">
                <div class="row align-items-center mb-2">
                  <div class="col-3 col-md-2"><c:out value="${g.label}"/></div>
                  <div class="col-9 col-md-10">
                    <div class="progress" style="height: 22px;">
                      <div class="progress-bar bg-success" style="width: ${g.pct}%">${g.cnt}</div>
                    </div>
                  </div>
                </div>
              </c:forEach>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </c:when>
    <c:otherwise>
      <div class="alert alert-secondary text-center">
        <a href="${pageContext.request.contextPath}/auth/login.jsp">로그인</a>하면 내 시청 통계도 볼 수 있어요.
      </div>
    </c:otherwise>
  </c:choose>

  <p class="text-muted small text-center mt-3">데이터 출처: Kitsu API</p>
</div>
</body>
</html>