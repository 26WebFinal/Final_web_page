import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import Timetable from "../components/Timetable";
import LectureList from "../components/LectureList";
import { getErrorMessage } from "../utils";

function ProfessorPage() {
  const navigate = useNavigate();
  const [timetable, setTimetable] = useState([]);

  const load = () => {
    api
      .get("/api/register")
      .then((res) => setTimetable(res.data))
      .catch((err) => alert(getErrorMessage(err)));
  };

  useEffect(load, []);

  const handleWithdraw = (lec) => {
    if (!window.confirm(lec.subjectName + " " + lec.classNum + "분반 수강을 철회할까요?")) {
      return;
    }
    api
      .delete("/api/register/" + lec.id)
      .then(load)
      .catch((err) => alert(getErrorMessage(err)));
  };

  return (
    <div>
      <button className="back-btn" onClick={() => navigate("/student")}>
        ← 홈으로
      </button>
      <h2 className="page-title">예비수강</h2>

      <h3 className="section-title">내 시간표</h3>
      <p className="empty-note">수강신청 연습에서 신청에 성공한 과목이 표시됩니다.</p>
      <Timetable lectures={timetable} />

      <h3 className="section-title">수강 중인 과목</h3>
      <LectureList lectures={timetable} emptyText="신청한 과목이 없습니다." actionText="철회" onAction={handleWithdraw} />
    </div>
  );
}

export default ProfessorPage;
