const DB_KEY = "mockDb";
const ROLE_KEY = "mockRole";

const users = {
  STUDENT: { id: 1, name: "홍길동", email: "student@test.com", role: "STUDENT", major: "컴퓨터공학" },
  PROFESSOR: { id: 1, name: "김교수", email: "prof@test.com", role: "PROFESSOR", major: "컴퓨터공학" },
};

function createDb() {
  return {
    nextSubjectId: 7,
    nextLectureId: 8,
    subjects: [
      { id: 1, name: "자료구조", credit: 3, major: "컴퓨터공학" },
      { id: 2, name: "웹서비스개발", credit: 3, major: "컴퓨터공학" },
      { id: 3, name: "컴퓨터구조", credit: 3, major: "컴퓨터공학" },
      { id: 4, name: "데이터베이스", credit: 3, major: "컴퓨터공학" },
      { id: 5, name: "선형대수", credit: 3, major: "수학" },
      { id: 6, name: "영어회화", credit: 2, major: "교양" },
    ],
    nextRegisterId: 1,
    lectures: [
      { id: 1, subjectId: 1, classNum: 1, profName: "김교수", maxCount: 30, nowCount: 12, times: [{ day: "MON", period: 1 }, { day: "WED", period: 1 }] },
      { id: 2, subjectId: 1, classNum: 2, profName: "이교수", maxCount: 30, nowCount: 30, times: [{ day: "TUE", period: 3 }, { day: "THU", period: 3 }] },
      { id: 3, subjectId: 2, classNum: 1, profName: "박교수", maxCount: 40, nowCount: 21, times: [{ day: "MON", period: 3 }, { day: "MON", period: 4 }] },
      { id: 4, subjectId: 3, classNum: 1, profName: "김교수", maxCount: 35, nowCount: 8, times: [{ day: "TUE", period: 5 }, { day: "FRI", period: 5 }] },
      { id: 5, subjectId: 4, classNum: 1, profName: "이교수", maxCount: 30, nowCount: 15, times: [{ day: "WED", period: 1 }, { day: "FRI", period: 2 }] },
      { id: 6, subjectId: 5, classNum: 1, profName: "최교수", maxCount: 50, nowCount: 33, times: [{ day: "THU", period: 6 }, { day: "THU", period: 7 }] },
      { id: 7, subjectId: 6, classNum: 1, profName: "정교수", maxCount: 25, nowCount: 10, times: [{ day: "FRI", period: 8 }] },
    ],
    registers: [],
  };
}

function loadDb() {
  const saved = localStorage.getItem(DB_KEY);
  if (saved) {
    const db = JSON.parse(saved);
    if (db.subjects) {
      return db;
    }
  }
  return createDb();
}

function saveDb(db) {
  localStorage.setItem(DB_KEY, JSON.stringify(db));
}

export function mockLogin(role, id = 1) {
  localStorage.setItem(ROLE_KEY, role);
  localStorage.setItem("mockUserId", id);
}

export function mockLogout() {
  localStorage.removeItem(ROLE_KEY);
}

export function mockReset() {
  localStorage.removeItem(DB_KEY);
}

function findSubject(db, subjectId) {
  return db.subjects.find((s) => s.id === subjectId);
}

function toLectureDto(db, lec) {
  const subject = findSubject(db, lec.subjectId);
  return {
    id: lec.id,
    subjectName: subject.name,
    classNum: lec.classNum,
    credit: subject.credit,
    profName: lec.profName,
    maxCount: lec.maxCount,
    nowCount: lec.nowCount,
    times: lec.times,
  };
}

function isTimeOverlap(timesA, timesB) {
  return timesA.some((a) => timesB.some((b) => a.day === b.day && a.period === b.period));
}

function ok(data, status = 200) {
  return { status: status, data: data };
}

function fail(status, msg) {
  return { status: status, data: { code: status, msg: msg } };
}

function handle(method, url, params, body) {
  const db = loadDb();
  const user = users[localStorage.getItem(ROLE_KEY)];

  if (!user) {
    return fail(401, "로그인이 필요합니다.");
  }

  if (url.startsWith("/api/prof") && user.role !== "PROFESSOR") {
    return fail(403, "교수만 사용할 수 있습니다.");
  }

  if (method === "get" && url === "/api/user/me") {
    return ok(user);
  }

  if (method === "get" && url === "/api/lectures") {
    let result = db.lectures;
    if (params.keyword) {
      result = result.filter((lec) => findSubject(db, lec.subjectId).name.includes(params.keyword) || lec.profName.includes(params.keyword));
    }
    if (params.major) {
      result = result.filter((lec) => findSubject(db, lec.subjectId).major.includes(params.major));
    }
    if (params.day) {
      result = result.filter((lec) => lec.times.some((t) => t.day === params.day));
    }
    return ok(result.map((lec) => toLectureDto(db, lec)));
  }

  if (method === "post" && url === "/api/register") {
    const lecture = db.lectures.find((lec) => lec.id === body.lectureId);
    if (!lecture) {
      return fail(404, "없는 과목입니다.");
    }

    const myLectures = db.registers.map((r) => db.lectures.find((lec) => lec.id === r.lectureId));

    if (myLectures.some((lec) => lec.subjectId === lecture.subjectId)) {
      return fail(409, "이미 같은 과목을 신청했습니다.");
    }
    if (lecture.nowCount >= lecture.maxCount) {
      return fail(409, "정원이 가득 찼습니다.");
    }

    let totalCredit = 0;
    myLectures.forEach((lec) => {
      totalCredit += findSubject(db, lec.subjectId).credit;
    });
    if (totalCredit + findSubject(db, lecture.subjectId).credit > 18) {
      return fail(409, "최대 18학점까지 신청할 수 있습니다.");
    }

    if (myLectures.some((lec) => isTimeOverlap(lec.times, lecture.times))) {
      return fail(409, "이미 신청한 과목과 시간이 겹칩니다.");
    }

    const register = { id: db.nextRegisterId, lectureId: lecture.id, createdAt: new Date().toISOString() };
    db.nextRegisterId += 1;
    db.registers.push(register);
    lecture.nowCount += 1;
    saveDb(db);
    return ok({ id: register.id, lecture: toLectureDto(db, lecture), createdAt: register.createdAt }, 201);
  }

  if (method === "get" && url === "/api/register") {
    let totalCredit = 0;
    const list = db.registers.map((r) => {
      const lecture = db.lectures.find((lec) => lec.id === r.lectureId);
      totalCredit += findSubject(db, lecture.subjectId).credit;
      return { id: r.id, lecture: toLectureDto(db, lecture), createdAt: r.createdAt };
    });
    return ok({ list: list, totalCredit: totalCredit, confirmed: false });
  }

  if (method === "delete" && url.startsWith("/api/register/")) {
    const id = Number(url.split("/").pop());
    const register = db.registers.find((r) => r.id === id);
    if (!register) {
      return fail(404, "신청 내역이 없습니다.");
    }
    const lecture = db.lectures.find((lec) => lec.id === register.lectureId);
    lecture.nowCount -= 1;
    db.registers = db.registers.filter((r) => r.id !== id);
    saveDb(db);
    return ok("", 204);
  }

  if (method === "get" && url === "/api/timetable") {
    const result = [];
    db.registers.forEach((r) => {
      const lecture = db.lectures.find((lec) => lec.id === r.lectureId);
      lecture.times.forEach((t) => {
        result.push({ day: t.day, period: t.period, subjectName: findSubject(db, lecture.subjectId).name, classNum: lecture.classNum });
      });
    });
    return ok(result);
  }

  if (method === "get" && url === "/api/prof/lectures") {
    const myLectures = db.lectures.filter((lec) => lec.profName === user.name);
    return ok(myLectures.map((lec) => toLectureDto(db, lec)));
  }

  if (method === "post" && url === "/api/prof/lectures") {
    if (!body.subjectName || !body.credit || !body.classNum || !body.maxCount || !body.times || body.times.length === 0) {
      return fail(400, "입력값을 모두 채워주세요.");
    }

    let subject = db.subjects.find((s) => s.name === body.subjectName);
    if (subject && subject.credit !== body.credit) {
      return fail(400, "같은 이름의 과목이 이미 " + subject.credit + "학점으로 있습니다.");
    }
    if (subject && db.lectures.some((lec) => lec.subjectId === subject.id && lec.classNum === body.classNum)) {
      return fail(409, "이미 있는 분반 번호입니다.");
    }

    const myLectures = db.lectures.filter((lec) => lec.profName === user.name);
    if (myLectures.some((lec) => isTimeOverlap(lec.times, body.times))) {
      return fail(409, "내가 개설한 과목과 시간이 겹칩니다.");
    }

    if (!subject) {
      subject = { id: db.nextSubjectId, name: body.subjectName, credit: body.credit, major: user.major };
      db.nextSubjectId += 1;
      db.subjects.push(subject);
    }

    const lecture = {
      id: db.nextLectureId,
      subjectId: subject.id,
      classNum: body.classNum,
      profName: user.name,
      maxCount: body.maxCount,
      nowCount: 0,
      times: body.times,
    };
    db.nextLectureId += 1;
    db.lectures.push(lecture);
    saveDb(db);
    return ok(toLectureDto(db, lecture), 201);
  }

  return fail(404, "없는 API입니다.");
}

export function mockAdapter(config) {
  const body = config.data ? JSON.parse(config.data) : {};
  const result = handle(config.method, config.url, config.params || {}, body);

  return new Promise((resolve, reject) => {
    setTimeout(() => {
      const response = {
        data: result.data,
        status: result.status,
        statusText: "",
        headers: {},
        config: config,
        request: {},
      };
      if (result.status >= 400) {
        reject({ response: response });
      } else {
        resolve(response);
      }
    }, 200);
  });
}
