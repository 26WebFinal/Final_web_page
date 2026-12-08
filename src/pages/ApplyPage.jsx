import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate, Navigate } from "react-router-dom";
import api from "../api";
import { formatTimes, getErrorMessage, shuffle } from "../utils";

function ApplyPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const data = location.state;
    const startRef = useRef(Date.now());
    const [now, setNow] = useState(Date.now());
    const [lectures, setLectures] = useState([]);
    const [picked, setPicked] = useState([]);
    const [toast, setToast] = useState("");
    const [result, setResult] = useState(null);

    useEffect(() => {
        if (!data) {
            return;
        }
        api.get("/api/lectures").then((res) => setLectures(shuffle(res.data)));
        const timer = setInterval(() => setNow(Date.now()), 47);
        return () => {
            clearInterval(timer);
            api.post("/api/practice/finish").catch(() => {});
        };
    }, []);

    const limit = data ? data.limitSec : 0;
    const elapsed = (now - startRef.current) / 1000;
    const left = Math.max(0, limit - elapsed);

    useEffect(() => {
        if (data && left <= 0 && !result) {
            setResult({ success: false, count: picked.length });
            api.post("/api/practice/finish").catch(() => {});
            setTimeout(() => navigate("/student", { replace: true }), 2000);
        }
    }, [left]);

    useEffect(() => {
        if (picked.length === 8 && !result) {
            setResult({ success: true, sec: (Date.now() - startRef.current) / 1000 });
            setTimeout(() => navigate("/student", { replace: true }), 2000);
        }
    }, [picked]);

    if (!data) {
        return <Navigate to="/student" />;
    }

    const showToast = (msg) => {
        setToast(msg);
        setTimeout(() => setToast(""), 1200);
    };

    const handleApply = (lectureId) => {
        if (result || picked.includes(lectureId)) {
            return;
        }
        api
            .post("/api/register", { lectureId: lectureId })
            .then(() => setPicked((prev) => [...prev, lectureId]))
            .catch((err) => showToast(getErrorMessage(err)));
    };

    const nextIndex = data.priorities.findIndex((p) => !picked.includes(p.id));
    const hint = nextIndex >= 0 ? "다음 순서: " + (nextIndex + 1) + "순위" : "나머지 과목은 순서 상관없이 신청하세요";

    return (
        <div className="apply">
            <div className="apply-top">
                <div className="apply-row">
          <span className="apply-left">
            남은 시간 <b className={left <= 2 ? "danger" : ""}>{left.toFixed(2)}</b>초
          </span>
                    <span className="apply-count">
            신청 <b>{picked.length}</b> / 8
          </span>
                </div>
                <div className="time-bar">
                    <div className={left <= 2 ? "time-bar-fill danger-bg" : "time-bar-fill"} style={{ width: (left / limit) * 100 + "%" }}></div>
                </div>
                <span className="apply-hint">
          {data.levelLabel} · {hint}
        </span>
            </div>

            <div className="apply-list">
                {lectures.map((lec) => (
                    <div className={picked.includes(lec.id) ? "lecture-card done" : "lecture-card"} key={lec.id}>
                        <div className="lecture-info">
                            <div className="lecture-name">
                                {lec.subjectName}
                                <span className="badge">{lec.classNum}분반</span>
                            </div>
                            <span className="lecture-detail">
                {formatTimes(lec.times)} · {lec.profName} · {lec.credit}학점
              </span>
                        </div>
                        {picked.includes(lec.id) ? (
                            <span className="applied-mark">신청됨</span>
                        ) : (
                            <button className="btn btn-primary apply-btn" onClick={() => handleApply(lec.id)}>
                                신청
                            </button>
                        )}
                    </div>
                ))}
            </div>

            {toast && <div className="toast">{toast}</div>}

            {result && (
                <div className="popup-overlay">
                    <div className="popup">
                        <h3 className={result.success ? "popup-title green" : "popup-title red"}>{result.success ? "성공!" : "시간 초과"}</h3>
                        <p className="popup-text">
                            {result.success ? "8과목을 " + result.sec.toFixed(3) + "초 만에 신청했습니다." : "8과목 중 " + result.count + "과목을 신청했습니다."}
                        </p>
                        <span className="popup-note">기록이 저장되었고, 잠시 후 홈으로 돌아갑니다</span>
                    </div>
                </div>
            )}
        </div>
    );
}

export default ApplyPage;