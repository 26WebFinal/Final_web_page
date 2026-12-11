import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";
import LectureModal from "../components/LectureModal";
import LectureList from "../components/LectureList";
import { getErrorMessage } from "../utils";

function LecturesPage() {
  const navigate = useNavigate();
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

  const handleDelete = (lec) => {
    if (!window.confirm(lec.subjectName + " " + lec.classNum + "분반을 삭제할까요?")) {
      return;
    }
    api
      .delete("/api/prof/lectures/" + lec.id)
      .then(loadLectures)
      .catch((err) => alert(getErrorMessage(err)));
  };

  return (
    <div>
      <button className="back-btn" onClick={() => navigate("/student")}>
        ← 홈으로
      </button>
      <div className="page-header">
        <h2 className="page-title">과목 개설</h2>
        <button className="btn btn-primary" onClick={() => setShowModal(true)}>
          + 새 과목
        </button>
      </div>

      <h3 className="section-title">내가 개설한 과목</h3>
      <LectureList lectures={lectures} emptyText="아직 개설한 과목이 없습니다." actionText="삭제" onAction={handleDelete} />

      {showModal && <LectureModal myLectures={lectures} onClose={() => setShowModal(false)} onCreated={handleCreated} />}
    </div>
  );
}

export default LecturesPage;
