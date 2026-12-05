<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${anime.title}"/> - AnimeLog</title>
  <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">
	<jsp:include page="/common/navbar.jsp"/>

<div class="container my-4">
  <a href="javascript:history.back()" class="btn btn-outline-secondary btn-sm mb-3">&larr; 목록으로</a>

  <div class="card shadow-sm">
    <div class="row g-0">
      <div class="col-md-4">
        <c:if test="${not empty anime.posterUrl}">
          <img src="${anime.posterUrl}" class="img-fluid rounded-start w-100" alt="포스터">
        </c:if>
      </div>
      <div class="col-md-8">
        <div class="card-body">
          <h3 class="card-title"><c:out value="${anime.title}"/></h3>
          <c:if test="${not empty anime.titleJa}">
            <p class="text-secondary"><c:out value="${anime.titleJa}"/></p>
          </c:if>

          <div class="mb-3">
            <c:forEach var="cat" items="${categories}" end="7">
              <span class="badge text-bg-secondary me-1"><c:out value="${cat}"/></span>
            </c:forEach>
          </div>

          <table class="table table-sm w-auto">
            <tr><th class="pe-4">유형</th><td><c:out value="${anime.subtype}"/></td></tr>
            <tr><th>상태</th><td><c:out value="${anime.status}"/></td></tr>
            <tr><th>에피소드</th><td><c:out value="${anime.episodeCount}"/></td></tr>
            <tr><th>방영 시작</th><td><c:out value="${anime.startDate}"/></td></tr>
            <tr><th>평점</th>
                <td><c:if test="${anime.averageRating != null}">
                      <fmt:formatNumber value="${anime.averageRating / 10}" pattern="0.0"/> / 10
                    </c:if></td></tr>
            <tr><th>인기 순위</th><td><c:out value="${anime.popularityRank}"/></td></tr>
          </table>

          <h6 class="mt-3">줄거리</h6>
          <p style="white-space: pre-line;"><c:out value="${anime.synopsis}"/></p>
                    <hr>
          <c:choose>
            <c:when test="${not empty sessionScope.loginUser}">
              <h6>내 시청 기록</h6>
              <form action="${pageContext.request.contextPath}/watch" method="post" class="row g-2">
                <input type="hidden" name="action" value="save">
                <input type="hidden" name="kitsuId" value="${anime.kitsuId}">
                <div class="col-sm-4">
                  <select name="state" class="form-select">
                    <option value="보고싶음" ${watch.state == '보고싶음' ? 'selected' : ''}>보고싶음</option>
                    <option value="시청중"   ${watch.state == '시청중'   ? 'selected' : ''}>시청중</option>
                    <option value="완료"     ${watch.state == '완료'     ? 'selected' : ''}>완료</option>
                  </select>
                </div>
                <div class="col-sm-3">
                  <input type="number" name="rating" min="1" max="10" class="form-control"
                         placeholder="내 별점 (1~10)" value="${watch.myRating}">
                </div>
                <div class="col-12">
                  <textarea name="memo" class="form-control" rows="2" maxlength="300"
                            placeholder="한줄평 (300자 이내)"><c:out value="${watch.memo}"/></textarea>
                </div>
                <div class="col-12 d-flex gap-2">
                  <button type="submit" class="btn btn-primary">
                    ${watch == null ? '시청 목록에 추가' : '기록 수정'}
                  </button>
                </div>
              </form>
              <c:if test="${watch != null}">
                <form action="${pageContext.request.contextPath}/watch" method="post" class="mt-2"
                      onsubmit="return confirm('이 기록을 삭제할까요?');">
                  <input type="hidden" name="action" value="delete">
                  <input type="hidden" name="kitsuId" value="${anime.kitsuId}">
                  <button type="submit" class="btn btn-outline-danger btn-sm">기록 삭제</button>
                </form>
              </c:if>
            </c:when>
            <c:otherwise>
              <a class="btn btn-outline-primary"
                 href="${pageContext.request.contextPath}/auth/login.jsp">로그인하고 시청 기록 남기기</a>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </div>
  <p class="text-muted small text-center mt-3">데이터 출처: Kitsu API</p>
</div>
</body>
</html>