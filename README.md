# AnimeLog

Kitsu API로 수집한 애니메이션 정보를 조회하고, 개인 시청 기록을 관리하는 웹 서비스입니다.
(JSP / Servlet / JSTL / JDBC / MySQL / Bootstrap, Maven)

## 주요 기능
- 작품 검색, 장르 필터, 정렬, 페이지 나누기
- 작품 상세 보기
- 회원가입 / 로그인 (BCrypt)
- 내 시청 기록 등록 · 수정 · 삭제
- 장르별 작품 통계, 내 시청 통계

## 실행 환경
Java 21, Apache Tomcat 11.0.x, MySQL 8.0, Maven

## 실행 방법
1. MySQL Workbench에서 `animelog.sql`을 실행해 DB를 만듭니다.
2. `src/main/resources/db.properties.example.properties`를 복사해 `db.properties`로 만들고 `db.password`를 본인 MySQL 비밀번호로 적습니다.
3. Eclipse에서 Maven 프로젝트로 가져와 Tomcat에서 실행하거나, 빌드한 `AnimeLog.war`를 Tomcat의 `webapps`에 넣습니다.
4. 브라우저에서 `http://localhost:8080/AnimeLog/anime/list`로 접속합니다.

## 데모 계정
- 아이디: `demo`
- 비밀번호: `demo1234`

## 외부 API
Kitsu API (https://kitsu.docs.apiary.io/)
