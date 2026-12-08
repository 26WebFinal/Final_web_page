import { useEffect, useState } from "react";
import { useLocation, useNavigate, Navigate } from "react-router-dom";
import { formatTimes } from "../utils";

function CountdownPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const data = location.state;
    const [count, setCount] = useState(3);

    useEffect(() => {
        if (!data) {
            return;
        }
        const timer = setInterval(() => {
            setCount((c) => c - 1);
        }, 1000);
        return () => clearInterval(timer);
    }, []);

    useEffect(() => {
        if (data && count <= 0) {
            navigate("/student/apply", { state: data, replace: true });
        }
    }, [count]);

    if (!data) {
        return <Navigate to="/student" />;
    }

    return (
        <div className="countdown">
            <div className="level-chip">
                {data.levelLabel} · 제한 {data.limitSec}초
            </div>

            <section className="success-card">
                <span className="success-title">입장 성공!</span>
                <div className="success-grid">
                    <div className="success-box">
                        <span className="success-label">입장한 서버 시각</span>
                        <span className="success-value">{data.serverTime}</span>
                    </div>
                    <div className="success-box">
                        <span className="success-label">정각보다</span>
                        <span className="success-value green">+{data.delaySec.toFixed(3)}초</span>
                    </div>
                </div>
            </section>

            <section className="card">
                <h2 className="card-title">이번 신청 순서</h2>
                <p className="card-desc">
                    아래 세 과목을 <b>순서대로 먼저</b> 신청한 뒤, 나머지 과목은 아무 순서로 신청하세요.
                </p>
                <ol className="priority-list">
                    {data.priorities.map((lec, index) => (
                        <li key={lec.id} className="priority-item">
                            <span className="priority-rank">{index + 1}순위</span>
                            <span className="priority-info">
                <span className="priority-name">{lec.subjectName}</span>
                <span className="priority-detail">
                  {lec.classNum}분반 · {lec.profName} · {formatTimes(lec.times)}
                </span>
              </span>
                        </li>
                    ))}
                </ol>
            </section>

            <section className="count-box">
                <span className="count-number">{Math.max(count, 0)}</span>
                <span className="count-text">초 후 수강신청 목록이 열립니다</span>
            </section>
        </div>
    );
}

export default CountdownPage;