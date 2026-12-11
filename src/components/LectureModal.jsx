import { useState } from "react";
import api from "../api";
import { DAYS, DAY_NAMES, PERIODS, getErrorMessage } from "../utils";

function LectureModal({ myLectures, onClose, onCreated }) {
  const [subjectName, setSubjectName] = useState("");
  const [profName, setProfName] = useState("");
  const [credit, setCredit] = useState(3);
  const [classNum, setClassNum] = useState(1);
  const [maxCount, setMaxCount] = useState("");
  const [times, setTimes] = useState([{ day: "MON", period: 1 }]);

  const key = subjectName.replace(/\s/g, "");
  const hasClass1 = myLectures.some((l) => l.classNum === 1 && l.subjectName.replace(/\s/g, "") === key);
  const selectedClass = hasClass1 ? classNum : 1;

  const changeTime = (index, field, value) => {
    const newTimes = times.map((t, i) => (i === index ? { ...t, [field]: value } : t));
    setTimes(newTimes);
  };

  const addTime = () => {
    setTimes([...times, { day: "MON", period: 1 }]);
  };

  const removeTime = (index) => {
    setTimes(times.filter((t, i) => i !== index));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!subjectName.trim() || !profName.trim() || !maxCount) {
      alert("과목명, 교수명, 정원을 모두 입력하세요.");
      return;
    }
    if (times.length === 0) {
      alert("수업 시간을 하나 이상 추가하세요.");
      return;
    }

    const body = {
      subjectName: subjectName.trim(),
      profName: profName.trim(),
      credit: Number(credit),
      classNum: selectedClass,
      maxCount: Number(maxCount),
      times: times,
    };

    api
      .post("/api/prof/lectures", body)
      .then(() => {
        alert("과목이 개설되었습니다.");
        onCreated();
      })
      .catch((err) => alert(getErrorMessage(err)));
  };

  return (
    <div className="modal-overlay">
      <form className="modal" onSubmit={handleSubmit}>
        <h3>과목 개설</h3>

        <label>과목명</label>
        <input placeholder="예: 웹서비스개발" value={subjectName} onChange={(e) => setSubjectName(e.target.value)} />

        <div className="row">
          <div>
            <label>학점</label>
            <select value={credit} onChange={(e) => setCredit(Number(e.target.value))}>
              <option value={1}>1학점</option>
              <option value={2}>2학점</option>
              <option value={3}>3학점</option>
              <option value={4}>4학점</option>
            </select>
          </div>
          <div>
            <label>교수명</label>
            <input placeholder="예: 김교수" value={profName} onChange={(e) => setProfName(e.target.value)} />
          </div>
        </div>

        <div className="row">
          <div>
            <label>분반</label>
            <select value={selectedClass} onChange={(e) => setClassNum(Number(e.target.value))}>
              <option value={1}>1분반</option>
              <option value={2} disabled={!hasClass1}>
                2분반{hasClass1 ? "" : " (1분반 먼저)"}
              </option>
            </select>
          </div>
          <div>
            <label>정원</label>
            <input type="number" min="1" value={maxCount} onChange={(e) => setMaxCount(e.target.value)} />
          </div>
        </div>

        <label>시간</label>
        {times.map((t, index) => (
          <div className="time-row" key={index}>
            <select value={t.day} onChange={(e) => changeTime(index, "day", e.target.value)}>
              {DAYS.map((d) => (
                <option key={d} value={d}>
                  {DAY_NAMES[d]}요일
                </option>
              ))}
            </select>
            <select value={t.period} onChange={(e) => changeTime(index, "period", Number(e.target.value))}>
              {PERIODS.map((p) => (
                <option key={p} value={p}>
                  {p}교시
                </option>
              ))}
            </select>
            <button type="button" className="btn btn-light" onClick={() => removeTime(index)}>
              삭제
            </button>
          </div>
        ))}
        <button type="button" className="btn btn-light add-time" onClick={addTime}>
          + 시간 추가
        </button>

        <div className="modal-footer">
          <button type="button" className="btn btn-light" onClick={onClose}>
            취소
          </button>
          <button type="submit" className="btn btn-primary">
            개설
          </button>
        </div>
      </form>
    </div>
  );
}

export default LectureModal;
