package edu.handong.sugang.service;

import edu.handong.sugang.domain.SugangDomain.*;
import edu.handong.sugang.dto.RequestDto.*;
import edu.handong.sugang.dto.ResponseDto.*;
import edu.handong.sugang.repository.SugangRepository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Transactional(readOnly = true)
public class SugangService {

    private static final int MAX_CREDIT = 18;
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final SubjectRepository subjectRepository;
    private final LectureRepository lectureRepository;
    private final RegistrationRepository registrationRepository;
    private final PracticeRecordRepository practiceRecordRepository;

    @Value("${google.client-id}")
    private String googleClientId;

    public SugangService(StudentRepository studentRepository, ProfessorRepository professorRepository,
                         SubjectRepository subjectRepository, LectureRepository lectureRepository,
                         RegistrationRepository registrationRepository, PracticeRecordRepository practiceRecordRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
        this.subjectRepository = subjectRepository;
        this.lectureRepository = lectureRepository;
        this.registrationRepository = registrationRepository;
        this.practiceRecordRepository = practiceRecordRepository;
    }

    public UserDto me(Long id) {
        return UserDto.from(getStudent(id));
    }

    @Transactional
    public UserDto googleLogin(String credential) {
        Map<?, ?> info;
        try {
            info = RestClient.create().get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", credential)
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "구글 로그인에 실패했습니다.");
        }
        if (info == null || googleClientId.isBlank() || !googleClientId.equals(info.get("aud"))
                || !"true".equals(String.valueOf(info.get("email_verified")))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "구글 로그인에 실패했습니다.");
        }
        String email = (String) info.get("email");
        String name = info.get("name") != null ? (String) info.get("name") : email;
        Student s = studentRepository.findByEmail(email)
                .orElseGet(() -> studentRepository.save(new Student(name, email)));
        return UserDto.from(s);
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "등록된 사용자가 아닙니다."));
    }

    public List<LectureDto> practiceLectures(Long studentId) {
        getStudent(studentId);
        return List.copyOf(lectures().values());
    }

    private volatile Map<Long, LectureDto> lectureCache;

    private Map<Long, LectureDto> lectures() {
        Map<Long, LectureDto> cache = lectureCache;
        if (cache == null) {
            Map<Long, LectureDto> loaded = new LinkedHashMap<>();
            lectureRepository.findAll().forEach(l -> loaded.put(l.getId(), LectureDto.from(l)));
            cache = Collections.unmodifiableMap(loaded);
            lectureCache = cache;
        }
        return cache;
    }

    private void clearLectureCacheAfterCommit() {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                lectureCache = null;
            }
        });
    }

    public List<LectureDto> myTimetable(Long studentId) {
        return registrationRepository.findByStudent(getStudent(studentId)).stream()
                .map(r -> LectureDto.from(r.getLecture())).toList();
    }

    private Lecture findLecture(Long id) {
        return lectureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 분반입니다."));
    }

    @Transactional
    public void register(Long studentId, Long lectureId) {
        long now = System.currentTimeMillis();
        Student student = studentRepository.getReferenceById(studentId);
        PracticeRecord practice = practiceRecordRepository.findTopByStudentAndFinishedFalseOrderByIdDesc(student)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "진행 중인 연습이 없습니다. 홈에서 다시 입장하세요."));
        Map<Long, LectureDto> all = lectures();
        LectureDto lecture = all.get(lectureId);
        if (lecture == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 분반입니다.");
        }

        if (now < practice.getStartMs() - 1000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "아직 신청 시간이 아닙니다.");
        }
        if (now > practice.getStartMs() + practice.getLevel().getSeconds() * 1000L) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "제한 시간이 끝났습니다.");
        }

        List<Long> mineIds = registrationRepository.findLectureIds(student);
        List<LectureDto> mine = mineIds.stream().map(all::get).filter(l -> l != null).toList();
        List<Long> priorities = practice.getPriorityList().stream().filter(all::containsKey).toList();
        for (int i = 0; i < priorities.size(); i++) {
            Long id = priorities.get(i);
            if (!mineIds.contains(id)) {
                if (!id.equals(lectureId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, (i + 1) + "순위 과목을 먼저 신청하세요.");
                }
                break;
            }
        }

        if (mineIds.contains(lectureId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신청한 분반입니다.");
        }
        if (mine.stream().anyMatch(l -> l.subjectName().equals(lecture.subjectName()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 같은 과목을 신청했습니다.");
        }
        int total = mine.stream().mapToInt(LectureDto::credit).sum();
        if (total + lecture.credit() > MAX_CREDIT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "최대 " + MAX_CREDIT + "학점까지 신청할 수 있습니다.");
        }
        for (LectureDto l : mine) {
            if (l.times().stream().anyMatch(lecture.times()::contains)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, l.subjectName() + "와(과) 시간이 겹칩니다.");
            }
        }

        if (lectureRepository.increaseIfNotFull(lectureId) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "정원이 가득 찼습니다.");
        }
        registrationRepository.save(new Registration(student, lectureRepository.getReferenceById(lectureId)));
        if (mineIds.size() + 1 >= 8) {
            clearRecordsAfterCommit(studentId);
            practice.finish(mineIds.size() + 1, now - practice.getStartMs());
        }
    }

    @Transactional
    public void withdraw(Long studentId, Long lectureId) {
        Registration reg = registrationRepository.findByStudentAndLecture(getStudent(studentId), findLecture(lectureId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청하지 않은 분반입니다."));
        lectureRepository.decrease(lectureId);
        registrationRepository.delete(reg);
    }

    public List<LectureDto> myLectures(Long studentId) {
        return lectureRepository.findByCreator(getStudent(studentId)).stream().map(LectureDto::from).toList();
    }

    @Transactional
    public LectureDto create(Long studentId, LectureReq req) {
        Student me = getStudent(studentId);
        checkDuplicateTimes(req.times());

        Subject subject = subjectRepository.findByNameIgnoringSpaces(req.subjectName().replace(" ", ""))
                .stream().findFirst().orElse(null);
        List<Lecture> existing = subject == null ? List.of() : lectureRepository.findBySubject(subject);
        if (existing.stream().anyMatch(l -> !l.isCreatedBy(me))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "다른 사용자가 이미 개설한 과목입니다.");
        }
        if (subject != null && subject.getCredit() != req.credit()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "같은 이름의 과목이 이미 " + subject.getCredit() + "학점으로 있습니다.");
        }
        if (existing.stream().anyMatch(l -> l.getClassNum() == req.classNum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 있는 분반 번호입니다.");
        }
        if (req.classNum() == 2 && existing.stream().noneMatch(l -> l.getClassNum() == 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "1분반을 먼저 개설하세요.");
        }
        String profName = req.profName().trim();
        Professor prof = professorRepository.findFirstByName(profName)
                .orElseGet(() -> professorRepository.save(new Professor(profName)));
        if (subject == null) {
            subject = subjectRepository.save(new Subject(req.subjectName().trim(), req.credit()));
        }
        Lecture lecture = new Lecture(subject, prof, req.classNum(), req.maxCount());
        lecture.setCreator(me);
        req.times().forEach(t -> lecture.addTime(t.day(), t.period()));
        clearLectureCacheAfterCommit();
        return LectureDto.from(lectureRepository.save(lecture));
    }

    @Transactional
    public void delete(Long studentId, Long lectureId) {
        Lecture lecture = findLecture(lectureId);
        if (!lecture.isCreatedBy(getStudent(studentId))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "내가 등록한 과목만 삭제할 수 있습니다.");
        }
        if (lecture.getClassNum() == 1 && lectureRepository.findBySubject(lecture.getSubject()).size() > 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "2분반을 먼저 삭제하세요.");
        }
        clearLectureCacheAfterCommit();
        registrationRepository.deleteAll(registrationRepository.findByLecture(lecture));
        lectureRepository.delete(lecture);
        if (lectureRepository.findBySubject(lecture.getSubject()).isEmpty()) {
            subjectRepository.delete(lecture.getSubject());
        }
        if (!lectureRepository.existsByProfessor(lecture.getProfessor())) {
            professorRepository.delete(lecture.getProfessor());
        }
    }

    private void checkDuplicateTimes(List<TimeDto> times) {
        Set<String> seen = new HashSet<>();
        for (TimeDto t : times) {
            if (!seen.add(t.day() + "-" + t.period())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "같은 시간이 두 번 들어있습니다.");
            }
        }
    }

    @Transactional
    public EnterDto enter(Long studentId, Level level, List<Long> priorityIds) {
        long now = System.currentTimeMillis();
        Student student = getStudent(studentId);
        String time = Instant.ofEpochMilli(now).atZone(SEOUL).format(TIME_FORMAT);
        long msInMinute = now % 60000;
        double sec = msInMinute / 1000.0;

        if (msInMinute >= 10000) {
            String message;
            if (msInMinute >= 50000) {
                message = String.format("%.3f초 빨리 눌렀습니다.", 60 - sec);
            } else {
                message = String.format("%.3f초 늦게 눌렀습니다.", sec - 10);
            }
            return new EnterDto(false, time, message, sec, level.getLabel(), level.getSeconds(), List.of(), List.of());
        }

        closePractice(student, now);
        clearRegistrations(student);

        Map<Long, LectureDto> cache = lectures();
        List<LectureDto> all = new ArrayList<>(cache.values());
        Collections.shuffle(all);
        int size = Math.min(3, all.size());
        List<LectureDto> top = priorityIds != null && priorityIds.size() == size
                && new HashSet<>(priorityIds).size() == size && cache.keySet().containsAll(priorityIds)
                ? priorityIds.stream().map(cache::get).toList()
                : all.subList(0, size);
        String ids = String.join(",", top.stream().map(l -> String.valueOf(l.id())).toList());

        practiceRecordRepository.save(new PracticeRecord(student, level, ids, now + 3000, msInMinute));
        return new EnterDto(true, time, "입장 성공", sec, level.getLabel(), level.getSeconds(), List.copyOf(top), all);
    }

    @Transactional
    public void finishPractice(Long studentId) {
        closePractice(getStudent(studentId), System.currentTimeMillis());
    }

    private final Map<Long, RecordsDto> recordsCache = new ConcurrentHashMap<>();

    public RecordsDto records(Long studentId) {
        RecordsDto cached = recordsCache.get(studentId);
        if (cached != null) {
            return cached;
        }
        List<PracticeRecord> finished = practiceRecordRepository.findByStudentAndFinishedTrue(getStudent(studentId));
        PracticeRecord recent = finished.stream().max(Comparator.comparing(PracticeRecord::getId)).orElse(null);
        RecordsDto result = new RecordsDto(recent == null ? null : RecordDto.from(recent),
                best(finished, Level.EASY), best(finished, Level.NORMAL), best(finished, Level.HARD));
        recordsCache.put(studentId, result);
        return result;
    }

    private RecordDto best(List<PracticeRecord> finished, Level level) {
        PracticeRecord best = null;
        for (PracticeRecord p : finished) {
            if (p.getLevel() != level) {
                continue;
            }
            if (best == null || p.getSuccessCount() > best.getSuccessCount()
                    || (p.getSuccessCount() == best.getSuccessCount() && p.getElapsedMs() < best.getElapsedMs())) {
                best = p;
            }
        }
        return best == null ? null : RecordDto.from(best);
    }

    private void clearRecordsAfterCommit(Long studentId) {
        recordsCache.remove(studentId);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                recordsCache.remove(studentId);
            }
        });
    }

    private void closePractice(Student student, long now) {
        PracticeRecord open = practiceRecordRepository.findFirstByStudentAndFinishedFalseOrderByIdDesc(student).orElse(null);
        if (open == null) {
            return;
        }
        clearRecordsAfterCommit(student.getId());
        int count = (int) registrationRepository.countByStudent(student);
        long limitMs = open.getLevel().getSeconds() * 1000L;
        long elapsed = Math.max(0, Math.min(now - open.getStartMs(), limitMs));
        open.finish(count, elapsed);
    }

    private void clearRegistrations(Student student) {
        lectureRepository.decreaseAllOf(student);
        registrationRepository.deleteAllOf(student);
    }

    @Transactional
    public void seed() {
        if (lectureRepository.count() > 0) {
            return;
        }
        Professor kim = professorRepository.save(new Professor("김교수"));
        Professor park = professorRepository.save(new Professor("박교수"));
        Professor lee = professorRepository.save(new Professor("이교수"));
        Professor choi = professorRepository.save(new Professor("최교수"));
        Professor jung = professorRepository.save(new Professor("정교수"));
        Professor han = professorRepository.save(new Professor("한교수"));
        addLecture("자료구조", 3, kim, Day.MON, 1, Day.WED, 1);
        addLecture("웹서비스개발", 3, park, Day.TUE, 2, Day.THU, 2);
        addLecture("데이터베이스", 2, lee, Day.MON, 3, null, 0);
        addLecture("컴퓨터구조", 2, kim, Day.TUE, 4, null, 0);
        addLecture("선형대수", 2, choi, Day.WED, 3, null, 0);
        addLecture("영어회화", 2, jung, Day.THU, 4, null, 0);
        addLecture("대학글쓰기", 2, han, Day.FRI, 1, null, 0);
        addLecture("확률과통계", 2, choi, Day.FRI, 3, null, 0);
    }

    private void addLecture(String name, int credit, Professor prof, Day d1, int p1, Day d2, int p2) {
        Subject subject = subjectRepository.save(new Subject(name, credit));
        Lecture lecture = new Lecture(subject, prof, 1, 100);
        lecture.addTime(d1, p1);
        if (d2 != null) {
            lecture.addTime(d2, p2);
        }
        lectureRepository.save(lecture);
    }
}
