import { useEffect, useState } from "react";
import api from "../api";
import Timetable from "../components/Timetable";
import LectureModal from "../components/LectureModal";
import { formatTimes, getErrorMessage } from "../utils";

function ProfessorPage({ user }) {
  const [lectures, setLectures] = useState([]);
  const [showModal, setShowModal] = useState(false);

  const loadLectures = () => {
    api
      .get("/api/prof/lectures")
      .then((res) => setLectures(res.data))
      .catch((err) => alert(getErrorMessage(err)));
  };

  useEffect(() => {
    loadLectures();
  }, []);

  const handleCreated = () => {
    setShowModal(false);
    loadLectures();
  };

  return (
    <div>
      <div className="page-header">
        <h2 className="page-title">수강등록</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          과목 개설
        </button>
      </div>

      <h3 className="section-title">교수용 시간표</h3>
      <Timetable lectures={lectures} />

      <h3 className="section-title">내가 개설한 과목</h3>
      <div className="list">
        {lectures.length === 0 && <p className="empty">아직 개설한 과목이 없습니다.</p>}
        {lectures.map((lec) => (
          <div className="list-item" key={lec.id}>
            <div className="item-info">
              <div className="item-title">
                {lec.subjectName}
                <span className="badge">{lec.classNum}분반</span>
              </div>
              <div className="item-detail">
                <span>시간 {formatTimes(lec.times)}</span>
                <span>{lec.credit}학점</span>
              </div>
            </div>
          </div>
        ))}
      </div>

      {showModal && <LectureModal user={user} onClose={() => setShowModal(false)} onCreated={handleCreated} />}
    </div>
  );
}

export default ProfessorPage;
