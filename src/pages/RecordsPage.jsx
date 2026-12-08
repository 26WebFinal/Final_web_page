import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import { getErrorMessage } from "../utils";

function formatDate(text) {
    if (!text) {
        return "";
    }
    return text.slice(0, 16).replace("T", " ");
}

function RecordRow({ label, record }) {
    return (
        <div className="best-row">
            <span className="best-level">{label}</span>
            {record ? (
                <>
                    <div className="best-info">
            <span className="best-main">
              {record.count}/8과목 · {record.elapsedSec.toFixed(3)}초
            </span>
                        <span className="best-sub">
              입장 +{record.delaySec.toFixed(3)}초 · {formatDate(record.createdAt)}
            </span>
                    </div>
                    <span className={record.success ? "result-chip ok" : "result-chip fail"}>{record.success ? "성공" : "시간 초과"}</span>
                </>
            ) : (
                <span className="best-empty">기록 없음</span>
            )}
        </div>
    );
}

function RecordsPage() {
    const navigate = useNavigate();
    const [data, setData] = useState(null);

    useEffect(() => {
        api
            .get("/api/practice/records")
            .then((res) => setData(res.data))
            .catch((err) => alert(getErrorMessage(err)));
    }, []);

    if (!data) {
        return <div className="loading">불러오는 중...</div>;
    }

    const recent = data.recent;

    return (
        <div className="records">
            <button className="back-btn" onClick={() => navigate("/student")}>
                ← 홈으로
            </button>

            <section className="card">
                <div className="card-head">
                    <h2 className="card-title">최근 기록</h2>
                    {recent && <span className="card-date">{formatDate(recent.createdAt)}</span>}
                </div>
                {recent ? (
                    <>
                        <div className="recent-row">
              <span className="recent-count">
                {recent.count}
                  <small> / 8과목</small>
              </span>
                            <span className={recent.success ? "result-chip ok" : "result-chip fail"}>{recent.success ? "성공" : "시간 초과"}</span>
                        </div>
                        <div className="recent-grid">
                            <div className="recent-box">
                                <span>난이도</span>
                                <b>{recent.level}</b>
                            </div>
                            <div className="recent-box">
                                <span>걸린 시간</span>
                                <b>{recent.elapsedSec.toFixed(3)}초</b>
                            </div>
                            <div className="recent-box">
                                <span>입장</span>
                                <b>+{recent.delaySec.toFixed(3)}초</b>
                            </div>
                        </div>
                    </>
                ) : (
                    <p className="empty">아직 연습 기록이 없습니다.</p>
                )}
            </section>

            <section className="card">
                <h2 className="card-title">난이도별 최고 기록</h2>
                <RecordRow label="쉬움" record={data.easy} />
                <RecordRow label="보통" record={data.normal} />
                <RecordRow label="어려움" record={data.hard} />
            </section>
        </div>
    );
}

export default RecordsPage;