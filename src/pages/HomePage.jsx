import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import api from "../api";
import { useServerClock, formatTime, serverNow } from "../serverClock";
import { pendingEnter } from "./CountdownPage";
import { LEVELS, getErrorMessage, shuffle } from "../utils";

const GRAY = { fill: "none", stroke: "#6b6b6b", strokeWidth: 2.5, strokeLinejoin: "round", strokeLinecap: "round" };
const RED = { ...GRAY, stroke: "#c8102e" };

const ICONS = {
    search: (
        <>
            <path {...GRAY} d="M27 40H10V8h22v14M15 15h12M15 21h12M15 27h6" />
            <circle {...RED} cx="32" cy="32" r="6" />
            <path {...RED} d="M36.5 36.5L41 41" />
        </>
    ),
    plus: (
        <>
            <path {...GRAY} d="M28 40H10V8h22v14M15 15h12M15 21h12M15 27h6" />
            <path {...RED} d="M34 26v14M27 33h14" />
        </>
    ),
    cart: (
        <>
            <path {...GRAY} d="M6 9h5l5 24h21l4-16H13" />
            <circle {...RED} cx="19" cy="39" r="3" />
            <circle {...RED} cx="33" cy="39" r="3" />
        </>
    ),
    pen: (
        <>
            <path {...GRAY} d="M28 40H10V8h22v12M15 15h12M15 21h12M15 27h6" />
            <path {...RED} d="M28 39l1-5 10-10 4 4-10 10z" />
        </>
    ),
};

function HomePage() {
    const navigate = useNavigate();
    const location = useLocation();
    const now = useServerClock();
    const [level, setLevel] = useState(localStorage.getItem("practiceLevel") || "NORMAL");
    const [popup, setPopup] = useState(location.state?.popup || null);
    const [sending, setSending] = useState(false);
    const [lectures, setLectures] = useState(() => {
        try {
            return JSON.parse(localStorage.getItem("lectures")) || [];
        } catch {
            return [];
        }
    });

    useEffect(() => {
        api
            .get("/api/lectures")
            .then((res) => {
                setLectures(res.data);
                try {
                    localStorage.setItem("lectures", JSON.stringify(res.data));
                } catch {}
            })
            .catch(() => {});
    }, []);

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
        const clicked = serverNow();
        const ms = clicked % 60000;
        if (ms >= 10000) {
            const sec = ms / 1000;
            setPopup({
                serverTime: formatTime(clicked),
                message: ms >= 50000 ? (60 - sec).toFixed(3) + "초 빨리 눌렀습니다." : (sec - 10).toFixed(3) + "초 늦게 눌렀습니다.",
            });
            return;
        }
        const priorities = shuffle(lectures).slice(0, 3);
        const request = api.post("/api/practice/enter", {
            level: level,
            priorityIds: priorities.length ? priorities.map((p) => p.id) : null,
        });
        if (ms < 9500) {
            const lv = LEVELS.find((l) => l.value === level);
            pendingEnter.current = {
                request,
                data: lectures.length
                    ? { serverTime: formatTime(clicked), delaySec: ms / 1000, levelLabel: lv.label, limitSec: lv.sec, priorities, lectures }
                    : null,
            };
            navigate("/student/countdown");
            return;
        }
        setSending(true);
        request
            .then((res) => {
                if (res.data.ok) {
                    pendingEnter.current = { request: Promise.resolve(res), data: null };
                    navigate("/student/countdown");
                } else {
                    setPopup(res.data);
                }
            })
            .catch((err) => alert(getErrorMessage(err)))
            .finally(() => setSending(false));
    };

    const menus = [
        { title: "조　회", sub: "최근 기록, 최고 기록", icon: ICONS.search, onClick: () => navigate("/student/records") },
        { title: "과목 개설", sub: "과목 개설 · 내가 개설한 과목 조회/삭제", icon: ICONS.plus, onClick: () => navigate("/student/lectures") },
        { title: "예비수강", sub: "내 시간표", icon: ICONS.cart, onClick: () => navigate("/student/prereg") },
        { title: "수강신청", sub: "매 분 00~10초에 입장 가능", icon: ICONS.pen, onClick: handleEnter },
    ];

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

            <nav className="menu-list">
                {menus.map((m) => (
                    <button key={m.title} className="menu-item" onClick={m.onClick} disabled={m.title === "수강신청" && sending}>
                        <svg className="menu-icon" viewBox="0 0 48 48" aria-hidden="true">
                            {m.icon}
                        </svg>
                        <span className="menu-text">
                            <span className="menu-title">{m.title}</span>
                            <span className="menu-sub">{m.sub}</span>
                        </span>
                        <span className="menu-arrow">›</span>
                    </button>
                ))}
            </nav>

            <section className="home-level">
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