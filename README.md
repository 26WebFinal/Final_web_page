# 모수 - 모의 수강신청 사이트

수강신청이 익숙하지 않은 대학생이 실제와 비슷한 화면에서 분반 검색, 신청, 취소, 확정을 미리 연습해 보는 서비스입니다. 교수는 분반을 개설·수정·삭제하고 수강생을 확인할 수 있습니다.

## 구조

- `/` (루트): React + Vite 프론트엔드
- `backend/`: Spring Boot 3.5 + Spring Data JPA + MariaDB 백엔드

## 실행 방법

### 프론트엔드

```
npm install
npm run dev
```

기본은 Mock 데이터로 동작합니다. 백엔드와 연결할 때는 `.env.local`에 아래 두 줄을 넣습니다.

```
VITE_USE_MOCK=false
VITE_API_URL=http://localhost:8080
```

### 백엔드

1. `backend/src/main/resources/application-secret.properties.example`을 `application-secret.properties`로 복사하고 DB 접속 정보를 넣습니다. (git에 올라가지 않음)
2. IntelliJ에서 `backend` 폴더를 Gradle 프로젝트로 열고 `SugangApplication`을 실행합니다. 또는 `cd backend && ./gradlew bootRun`
3. Swagger UI: http://localhost:8080/swagger-ui.html (포트는 `PORT` 환경변수로 바꿀 수 있습니다)

처음 실행하면 테이블이 비어 있을 때 시연용 seed 데이터(교수 5명, 학생 2명, 과목 6개, 분반 7개)가 들어갑니다. 사용자는 `X-User-Role`(STUDENT/PROFESSOR), `X-User-Id` 헤더로 구분합니다.

### 구글 로그인 (학생만)

학생은 구글 로그인, 교수는 데모 로그인입니다. Google Cloud Console에서 OAuth 클라이언트 ID(웹 애플리케이션)를 만들고 "승인된 JavaScript 원본"에 `http://localhost:5173`과 배포 주소를 넣은 뒤, 같은 ID를 두 곳에 적습니다.

- 프론트 `.env.local`: `VITE_GOOGLE_CLIENT_ID=<클라이언트 ID>`
- 백엔드 `application-secret.properties`: `GOOGLE_CLIENT_ID=<클라이언트 ID>`

흐름: 구글 버튼 클릭 → 구글이 ID 토큰 발급 → 프론트가 `POST /api/user/google`로 토큰 전달 → 백엔드가 구글에 토큰을 검증하고 이메일로 학생을 찾아(처음이면 자동 가입) 반환 → 프론트가 학생 id를 저장해 이후 요청의 `X-User-Id`로 보냄.

## URL

- Vercel: (배포 후 작성)
- Render: (배포 후 작성)

## 담당 기능

- 조현웅: 백엔드 (Entity·JPA 연관관계, 분반 CRUD, 수강신청·취소·확정, 검색 Query Method, Swagger)
- 김산울: 프론트엔드 (React 화면, Mock 데이터)
