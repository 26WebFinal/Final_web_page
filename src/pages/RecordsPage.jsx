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

function Result({ success }) {
    return <span className={success ? "result-ok" : "result-fail"}>{success ? "성공" : "시간 초과"}</span>;
}

const cacheKey = () => "records:" + localStorage.getItem("userId");

function readCache() {
    try {
        return JSON.parse(localStorage.getItem(cacheKey()));
    } catch {
        return null;
    }
}

function RecordsPage() {
    const navigate = useNavigate();
    const [data, setData] = useState(readCache);

    useEffect(() => {
        api
            .get("/api/practice/records")
            .then((res) => {
                setData(res.data);
                try {
                    localStorage.setItem(cacheKey(), JSON.stringify(res.data));
                } catch {}
            })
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

            <section>
                <div className="rec-head">
                    <h2 className="rec-title">최근 기록</h2>
                    {recent && <span className="rec-meta">{formatDate(recent.createdAt)}</span>}
                </div>
                {recent ? (
                    <dl className="kv-list">
                        <dt>결과</dt>
                        <dd>
                            <Result success={recent.success} />
                        </dd>
                        <dt>신청 과목</dt>
                        <dd>{recent.count} / 8</dd>
                        <dt>난이도</dt>
                        <dd>{recent.level}</dd>
                        <dt>걸린 시간</dt>
                        <dd>{recent.elapsedSec.toFixed(3)}초</dd>
                        <dt>입장 지연</dt>
                        <dd>+{recent.delaySec.toFixed(3)}초</dd>
                    </dl>
                ) : (
                    <p className="empty">아직 연습 기록이 없습니다.</p>
                )}
            </section>

            <section>
                <div className="rec-head">
                    <h2 className="rec-title">난이도별 최고 기록</h2>
                </div>
                <table className="rec-table">
                    <thead>
                        <tr>
                            <th>난이도</th>
                            <th>과목</th>
                            <th>시간</th>
                            <th>결과</th>
                        </tr>
                    </thead>
                    <tbody>
                        {[
                            ["쉬움", data.easy],
                            ["보통", data.normal],
                            ["어려움", data.hard],
                        ].map(([label, r]) => (
                            <tr key={label}>
                                <th>{label}</th>
                                {r ? (
                                    <>
                                        <td>{r.count} / 8</td>
                                        <td>{r.elapsedSec.toFixed(3)}초</td>
                                        <td>
                                            <Result success={r.success} />
                                        </td>
                                    </>
                                ) : (
                                    <td colSpan={3} className="rec-none">
                                        기록 없음
                                    </td>
                                )}
                            </tr>
                        ))}
                    </tbody>
                </table>
            </section>
        </div>
    );
}

export default RecordsPage;
