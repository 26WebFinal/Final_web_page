import { formatTimes } from "../utils";

function LectureList({ lectures, emptyText, actionText, onAction }) {
  return (
    <div className="list">
      {lectures.length === 0 && <p className="empty">{emptyText}</p>}
      {lectures.map((lec) => (
        <div className="list-item" key={lec.id}>
          <div>
            <div className="item-title">
              {lec.subjectName}
              <span className="badge">{lec.classNum}분반</span>
            </div>
            <div className="item-detail">
              <span>{lec.profName}</span>
              <span>시간 {formatTimes(lec.times)}</span>
              <span>{lec.credit}학점</span>
            </div>
          </div>
          <button className="btn btn-light" onClick={() => onAction(lec)}>
            {actionText}
          </button>
        </div>
      ))}
    </div>
  );
}

export default LectureList;
