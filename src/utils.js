export const DAYS = ["MON", "TUE", "WED", "THU", "FRI"];

export const DAY_NAMES = {
  MON: "월",
  TUE: "화",
  WED: "수",
  THU: "목",
  FRI: "금",
};

export const PERIODS = [1, 2, 3, 4, 5, 6, 7, 8, 9];

export const LEVELS = [
  { value: "EASY", label: "쉬움", sec: 10 },
  { value: "NORMAL", label: "보통", sec: 7 },
  { value: "HARD", label: "어려움", sec: 5 },
];

export function formatTimes(times) {
  if (!times || times.length === 0) {
    return "-";
  }
  return times.map((t) => DAY_NAMES[t.day] + t.period).join(", ");
}

export function getErrorMessage(error) {
  const data = (error.response && error.response.data) || {};
  return data.msg || data.message || "요청을 처리하지 못했습니다.";
}

export function shuffle(list) {
  const result = [...list];
  for (let i = result.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    const temp = result[i];
    result[i] = result[j];
    result[j] = temp;
  }
  return result;
}
