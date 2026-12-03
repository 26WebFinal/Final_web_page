# 모수 - 모의 수강신청 사이트

수강신청이 익숙하지 않은 대학생이 실제와 비슷한 화면에서 분반 검색, 신청, 취소, 확정을 미리 연습해 보는 서비스입니다. 교수는 분반을 개설·수정·삭제하고 수강생을 확인할 수 있습니다.

## 구조

- `/` (루트): React + Vite 프론트엔드
- `backend/`: Spring Boot 3.5 + Spring Data JPA + MariaDB 백엔드

---

# 협업 가이드

`main` 브랜치는 보호되어 있어서 **직접 push할 수 없습니다.** 각자 개인 브랜치(`dev/내이름`)에서 작업하고, `git pr` 명령으로 PR을 보낸 뒤 팀원의 승인을 받아 병합합니다.

```
이슈 작성 → dev/내이름에서 작업 → 커밋 → git pr → 팀원 리뷰·승인 → main에 병합
```

## 처음 한 번만 하는 설정

모든 명령은 프로젝트 폴더(`Final_web_page`)의 터미널에서 실행합니다.

### 0. 저장소 주소 확인

```
git remote -v
```

`origin`이 `https://github.com/26WebFinal/Final_web_page.git`이어야 합니다. 다르면 아래 명령으로 바꿉니다.

```
git remote set-url origin https://github.com/26WebFinal/Final_web_page.git
```

### 1. 내 전용 브랜치 만들기

```
git checkout main
git pull
git checkout -b dev/내이름
git push -u origin dev/내이름
```

`내이름`은 영어로 씁니다. (예: `dev/sanul`, `dev/hyunwoong`)

### 2. GitHub CLI 설치 + 로그인

```
winget install --id GitHub.cli
```

설치 후 **IntelliJ / VS Code를 완전히 껐다 켭니다.** (그래야 터미널이 `gh`를 인식합니다)

```
gh auth login
gh repo set-default 26WebFinal/Final_web_page
```

- `gh auth login`: **GitHub.com → HTTPS → Yes → Login with a web browser** 순서로 고르고, 화면의 코드를 브라우저에 입력합니다.
- `gh repo set-default`: PR이 우리 조직 저장소로 가도록 지정합니다. **꼭 해야 합니다.**

### 3. `git pr` 단축 명령어 등록

```
git config --global alias.pr '!git push -u origin HEAD && gh pr create --base main --fill-first'
```

- `git pr` = 지금 브랜치를 push하고 + `main` 대상으로 PR 생성
- PR 제목과 본문은 **첫 커밋 메시지**로 자동으로 채워집니다.
- PowerShell에서 따옴표 오류가 나면 터미널을 Command Prompt로 바꾸고, 작은따옴표를 큰따옴표로 바꿔서 입력합니다.

## 매일 작업 순서

### 작업 시작 전: main 최신 내용 받기

```
git checkout dev/내이름
git pull origin main
```

팀원이 병합한 내용을 내 브랜치로 가져옵니다. **빼먹으면 나중에 충돌이 커집니다.**

### 이슈 만들기

GitHub → **Issues → New issue**에서 알맞은 템플릿을 골라 작성합니다.

| 템플릿 | 언제 쓰나요 | 제목 말머리 |
|---|---|---|
| 기능 추가 | 새 기능을 만들 때 | `[Feat]` |
| 버그 제보 | 오류나 이상한 동작을 발견했을 때 | `[Bug]` |
| 리팩터링 | 기능은 그대로, 코드 구조만 고칠 때 | `[Refactor]` |
| 세팅/문서 | 환경 설정, 배포, README·보고서 작업 | `[Chore]` |



### PR 보내기

```
git pr
```

터미널에 `https://github.com/26WebFinal/Final_web_page/pull/번호`가 나오면 성공입니다.

### 리뷰와 병합

1. 팀원이 PR을 열어 **Files changed** 탭에서 코드를 확인하고 의견을 남깁니다.
2. 문제가 없으면 **Review changes → Approve**를 누릅니다. (자기 PR은 승인할 수 없습니다)
3. 승인되면 **Merge pull request**로 병합합니다. **병합 방식은 "Create a merge commit"을 사용합니다.**
4. 병합 후 두 사람 모두 ①번(`git pull origin main`)을 합니다.