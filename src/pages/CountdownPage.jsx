import { useEffect, useState } from "react";
import { useNavigate, Navigate } from "react-router-dom";
import { formatTimes, getErrorMessage } from "../utils";

export const pendingEnter = { current: null };

function CountdownPage() {
    const navigate = useNavigate();
    const [pending] = useState(() => pendingEnter.current);
    const request = pending?.request;
    const [data, setData] = useState(pending?.data || null);
    const [confirmed, setConfirmed] = useState(false);
    const [count, setCount] = useState(3);

    useEffect(() => {
        if (!request) {
            return;
        }
        pendingEnter.current = null;
        request
            .then((res) => {
                if (res.data.ok) {
                    setData((prev) => (prev ? { ...prev, priorities: res.data.priorities, lectures: res.data.lectures } : res.data));
                    setConfirmed(true);
                } else {
                    navigate("/student", { replace: true, state: { popup: res.data } });
                }
            })
            .catch((err) => {
                alert(getErrorMessage(err));
                navigate("/student", { replace: true });
            });
        const timer = setInterval(() => {
            setCount((c) => c - 1);
        }, 1000);
        return () => clearInterval(timer);
    }, []);

    useEffect(() => {
        if (confirmed && count <= 0) {
            navigate("/student/apply", { state: data, replace: true });
        }
    }, [count, confirmed]);

    if (!request) {
        return <Navigate to="/student" />;
    }

    if (!data) {
        return (
            <div className="countdown">
                <p className="count-line">
                    <b>{Math.max(count, 0)}</b>초 후 수강신청이 시작됩니다.
                </p>
                <p className="empty-note">입장 정보를 불러오는 중...</p>
            </div>
        );
    }

    return (
        <div className="countdown">
            <p className="count-line">
                <b>{Math.max(count, 0)}</b>초 후 수강신청이 시작됩니다.
            </p>

            <section>
                <div className="rec-head">
                    <h2 className="rec-title">입장 정보</h2>
                </div>
                <dl className="kv-list">
                    <dt>난이도</dt>
                    <dd>
                        {data.levelLabel} (제한 {data.limitSec}초)
                    </dd>
                    <dt>입장 시각</dt>
                    <dd>{data.serverTime}</dd>
                    <dt>정각 대비</dt>
                    <dd>+{data.delaySec.toFixed(3)}초</dd>
                </dl>
            </section>

            <section>
                <div className="rec-head">
                    <h2 className="rec-title">신청 순서</h2>
                </div>
                <p className="empty-note">아래 과목을 순서대로 먼저 신청한 뒤, 나머지는 자유롭게 신청하세요.</p>
                <table className="rec-table">
                    <thead>
                        <tr>
                            <th>순위</th>
                            <th>과목</th>
                            <th>교수</th>
                            <th>시간</th>
                        </tr>
                    </thead>
                    <tbody>
                        {data.priorities.map((lec, index) => (
                            <tr key={lec.id}>
                                <th>{index + 1}</th>
                                <td>
                                    {lec.subjectName} {lec.classNum}분반
                                </td>
                                <td>{lec.profName}</td>
                                <td>{formatTimes(lec.times)}</td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </section>
        </div>
    );
}

export default CountdownPage;