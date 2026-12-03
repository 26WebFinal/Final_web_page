import { useEffect, useRef } from "react";
import axios from "axios";
import { USE_MOCK, API_URL } from "../api";
import { mockLogin, mockReset } from "../mock";

function LoginPage() {
  const googleBtn = useRef(null);

  // 백엔드 연동 모드일 때만 학생 카드에 진짜 구글 로그인 버튼을 그린다.
  useEffect(() => {
    if (USE_MOCK || !window.google) {
      return;
    }
    window.google.accounts.id.initialize({
      client_id: import.meta.env.VITE_GOOGLE_CLIENT_ID,
      // 구글 로그인 성공 → 받은 토큰(credential)을 백엔드로 보내 검증 → 학생 id를 저장
      callback: (res) => {
        axios
          .post(API_URL + "/api/user/google", { credential: res.credential })
          .then((r) => {
            mockLogin("STUDENT", r.data.id);
            window.location.href = "/";
          })
          .catch((e) => alert(e.response?.data?.msg || "구글 로그인에 실패했습니다."));
      },
    });
    window.google.accounts.id.renderButton(googleBtn.current, { theme: "outline", size: "large" });
  }, []);

  const handleLogin = (role) => {
    mockLogin(role);
    window.location.href = "/";
  };

  const handleReset = () => {
    mockReset();
    alert("테스트 데이터를 처음 상태로 되돌렸습니다.");
  };

  return (
    <div className="login-page">
      <h1>모의 수강신청 사이트</h1>
      <p className="sub">실제 수강신청 전에 미리 연습해 보세요</p>

      <div className="login-cards">
        <div className="login-card">
          <h2>학생 로그인</h2>
          <p>과목 검색, 수강신청, 내 장바구니</p>
          {USE_MOCK ? (
            <button className="btn btn-primary" onClick={() => handleLogin("STUDENT")}>
              Google로 로그인
            </button>
          ) : (
            <div ref={googleBtn} />
          )}
        </div>
        <div className="login-card">
          <h2>교수 로그인</h2>
          <p>과목 등록, 교수용 시간표</p>
          <button className="btn btn-primary" onClick={() => handleLogin("PROFESSOR")}>
            데모 로그인
          </button>
        </div>
      </div>

      <p className="hint">등록된 이메일로 로그인하면 학생·교수 화면으로 자동 이동합니다.</p>

      {USE_MOCK && (
        <div className="mock-box">
          테스트 모드: 서버 없이 가짜 데이터로 동작합니다.
          <button className="btn btn-light" onClick={handleReset}>
            테스트 데이터 초기화
          </button>
        </div>
      )}
    </div>
  );
}

export default LoginPage;
