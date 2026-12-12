import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate, Navigate } from "react-router-dom";
import api from "../api";
import { formatTimes, getErrorMessage, shuffle } from "../utils";

const MAX_CREDIT = 18;

function ApplyPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const data = location.state;
    const startRef = useRef(Date.now());
    const [now, setNow] = useState(Date.now());
    const [lectures] = useState(() => shuffle(data?.lectures || []));
    const [picked, setPicked] = useState([]);
    const [toast, setToast] = useState("");
    const [result, setResult] = useState(null);
    const [confirm, setConfirm] = useState(null);

    useEffect(() => {
        if (!data) {
            return;
        }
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

    const rankOf = (id) => data.priorities.findIndex((p) => p.id === id) + 1;
    const next = data.priorities.find((p) => !picked.includes(p.id));

    const checkRules = (lec) => {
        if (picked.includes(lec.id)) {
            return "이미 신청한 분반입니다.";
        }
        if (next && next.id !== lec.id) {
            return rankOf(next.id) + "순위 과목을 먼저 신청하세요.";
        }
        const mine = lectures.filter((l) => picked.includes(l.id));
        if (mine.some((l) => l.subjectName === lec.subjectName)) {
            return "이미 같은 과목을 신청했습니다.";
        }
        if (mine.reduce((sum, l) => sum + l.credit, 0) + lec.credit > MAX_CREDIT) {
            return "최대 " + MAX_CREDIT + "학점까지 신청할 수 있습니다.";
        }
        const clash = mine.find((l) => l.times.some((t) => lec.times.some((u) => u.day === t.day && u.period === t.period)));
        if (clash) {
            return clash.subjectName + "와(과) 시간이 겹칩니다.";
        }
        return null;
    };

    const handleSave = () => {
        const lec = confirm;
        setConfirm(null);
        if (result) {
            return;
        }
        const error = checkRules(lec);
        if (error) {
            showToast(error);
            return;
        }
        setPicked((prev) => [...prev, lec.id]);
        api.post("/api/register", { lectureId: lec.id }).catch((err) => {
            setPicked((prev) => prev.filter((id) => id !== lec.id));
            showToast(getErrorMessage(err));
        });
    };

    return (
        <div className="apply">
            <div className="apply-top">
                <div className="apply-row">
                    <span className={left <= 2 ? "apply-time danger" : "apply-time"}>{left.toFixed(2)}초</span>
                    <span className="apply-count">
                        <b>{picked.length}</b> / 8
                    </span>
                </div>
                <div className="time-bar">
                    <div className={left <= 2 ? "time-bar-fill danger" : "time-bar-fill"} style={{ width: (left / limit) * 100 + "%" }}></div>
                </div>
                <span className="apply-hint">{next ? "다음: " + next.subjectName + " " + next.classNum + "분반" : "나머지는 순서 상관없이 신청"}</span>
            </div>

            <div className="apply-list">
                {lectures.map((lec) => {
                    const rank = rankOf(lec.id);
                    const done = picked.includes(lec.id);
                    return (
                        <div className={done ? "lecture-row done" : "lecture-row"} key={lec.id}>
                            <div className="lecture-info">
                                <span className="lecture-name">
                                    {rank > 0 && <span className="rank">{rank}순위</span>}
                                    {lec.subjectName} <small>{lec.classNum}분반</small>
                                </span>
                                <span className="lecture-detail">
                                    {formatTimes(lec.times)} · {lec.profName} · {lec.credit}학점
                                </span>
                            </div>
                            {done ? (
                                <span className="applied-mark">신청됨</span>
                            ) : (
                                <button className="btn btn-primary" onClick={() => !result && setConfirm(lec)}>
                                    신청
                                </button>
                            )}
                        </div>
                    );
                })}
            </div>

            {toast && <div className="toast">{toast}</div>}

            {confirm && !result && (
                <div className="popup-overlay">
                    <div className="popup">
                        <h3 className="popup-title">
                            {confirm.subjectName} {confirm.classNum}분반
                        </h3>
                        <span className="popup-note">
                            {formatTimes(confirm.times)} · {confirm.profName} · {confirm.credit}학점
                        </span>
                        <div className="popup-actions">
                            <button className="popup-btn light" onClick={() => setConfirm(null)}>
                                취소
                            </button>
                            <button className="popup-btn" onClick={handleSave} autoFocus>
                                저장
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {result && (
                <div className="popup-overlay">
                    <div className="popup">
                        <h3 className={result.success ? "popup-title green" : "popup-title red"}>{result.success ? "성공!" : "시간 초과"}</h3>
                        <p className="popup-text">
                            {result.success ? "8과목을 " + result.sec.toFixed(3) + "초 만에 신청했습니다." : "8과목 중 " + result.count + "과목을 신청했습니다."}
                        </p>
                        <span className="popup-note">잠시 후 홈으로 돌아갑니다</span>
                    </div>
                </div>
            )}
        </div>
    );
}

export default ApplyPage;