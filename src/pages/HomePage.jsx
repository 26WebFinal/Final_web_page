import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import { useServerClock, formatTime } from "../serverClock";
import { LEVELS, getErrorMessage } from "../utils";

function HomePage() {
    const navigate = useNavigate();
    const now = useServerClock();
    const [level, setLevel] = useState(localStorage.getItem("practiceLevel") || "NORMAL");
    const [popup, setPopup] = useState(null);
    const [sending, setSending] = useState(false);

    const time = formatTime(now);
    const d = new Date(now);
    const date = d.getFullYear() + "." + (d.getMonth() + 1) + "." + d.getDate() + " (" + "일월화수목금토"[d.getDay()] + ")";

    const changeLevel = (value) => {
        setLevel(value);
        localStorage.setItem("practiceLevel", value);
    };

    const handleEnter = () => {
        if (sending) {
            return;
        }
        setSending(true);
        api
            .post("/api/practice/enter", { level: level })
            .then((res) => {
                if (res.data.ok) {
                    navigate("/student/countdown", { state: res.data });
                } else {
                    setPopup(res.data);
                }
            })
            .catch((err) => alert(getErrorMessage(err)))
            .finally(() => setSending(false));
    };

    return (
        <div className="home">
            <section className="clock-card">
                <div className="clock-top">
                    <span>서버 시간</span>
                    <span className="clock-badge">서버 기준</span>
                </div>
                <div className="clock-time">
                    {time.slice(0, 8)}
                    <span className="clock-ms">{time.slice(8)}</span>
                </div>
                <span className="clock-date">{date}</span>
            </section>

            <section className="card">
                <h2 className="card-title">조회</h2>
                <button className="big-btn big-btn-outline" onClick={() => navigate("/student/records")}>
                    <span className="big-btn-main">조회</span>
                    <span className="big-btn-sub">최근 기록 · 최고 기록 보기</span>
                </button>
            </section>

            <section className="card card-grow">
                <h2 className="card-title">수강신청</h2>
                <button className="big-btn big-btn-primary" onClick={handleEnter} disabled={sending}>
                    <span className="big-btn-main">수강신청</span>
                    <span className="big-btn-sub">매 분 00~10초에 입장 가능</span>
                </button>
                <div className="level-box">
                    <span className="level-title">수강신청 난이도</span>
                    <div className="level-group">
                        {LEVELS.map((lv) => (
                            <button
                                key={lv.value}
                                className={level === lv.value ? "level-btn active" : "level-btn"}
                                onClick={() => changeLevel(lv.value)}
                            >
                                <span className="level-label">{lv.label}</span>
                                <span className="level-sec">제한 {lv.sec}초</span>
                            </button>
                        ))}
                    </div>
                </div>
            </section>

            {popup && (
                <div className="popup-overlay">
                    <div className="popup">
                        <h3 className="popup-title">현재 수강신청 타이밍이 아닙니다.</h3>
                        <div className="popup-time-box">
                            <span className="popup-time-label">현재 서버 시각</span>
                            <span className="popup-time">{popup.serverTime}</span>
                        </div>
                        <p className={popup.message.includes("빨리") ? "popup-msg early" : "popup-msg late"}>{popup.message}</p>
                        <button className="popup-btn" onClick={() => setPopup(null)}>
                            확인
                        </button>
                    </div>
                </div>
            )}
        </div>
    );
}

export default HomePage;