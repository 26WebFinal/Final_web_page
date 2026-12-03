package edu.handong.sugang.service;

import edu.handong.sugang.domain.SugangDomain.*;
import edu.handong.sugang.dto.RequestDto.*;
import edu.handong.sugang.dto.ResponseDto.*;
import edu.handong.sugang.repository.SugangRepository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class SugangService {

    private static final int MAX_CREDIT = 18;

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final SubjectRepository subjectRepository;
    private final LectureRepository lectureRepository;
    private final RegistrationRepository registrationRepository;

    @Value("${google.client-id}")
    private String googleClientId;

    public SugangService(StudentRepository studentRepository, ProfessorRepository professorRepository,
                         SubjectRepository subjectRepository, LectureRepository lectureRepository,
                         RegistrationRepository registrationRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
        this.subjectRepository = subjectRepository;
        this.lectureRepository = lectureRepository;
        this.registrationRepository = registrationRepository;
    }

    public UserDto me(String role, Long id) {
        if ("PROFESSOR".equals(role)) {
            Professor p = getProfessor(id);
            return new UserDto(p.getId(), p.getName(), p.getEmail(), "PROFESSOR", p.getMajor());
        }
        Student s = getStudent(id);
        return new UserDto(s.getId(), s.getName(), s.getEmail(), "STUDENT", s.getMajor());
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
                .orElseGet(() -> studentRepository.save(new Student((String) info.get("sub"), name, email, null)));
        return new UserDto(s.getId(), s.getName(), s.getEmail(), "STUDENT", s.getMajor());
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "등록된 학생이 아닙니다."));
    }

    private Professor getProfessor(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "교수만 사용할 수 있습니다."));
    }

    public List<LectureDto> search(String keyword, String major, Day day) {
        String k = keyword == null ? "" : keyword.trim();
        List<Lecture> lectures = k.isEmpty()
                ? lectureRepository.findAll()
                : lectureRepository.findBySubject_NameContainingOrProfessor_NameContaining(k, k);
        return lectures.stream()
                .filter(l -> major == null || major.isBlank() || major.equals(l.getSubject().getMajor()))
                .filter(l -> day == null || l.getTimes().stream().anyMatch(t -> t.getDay() == day))
                .map(LectureDto::from)
                .toList();
    }

    public LectureDto getLecture(Long id) {
        return LectureDto.from(findLecture(id));
    }

    private Lecture findLecture(Long id) {
        return lectureRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 분반입니다."));
    }

    @Transactional
    public RegisterDto register(Long studentId, Long lectureId) {
        Student student = getStudent(studentId);
        Lecture lecture = findLecture(lectureId);

        if (registrationRepository.existsByStudentAndStatus(student, RegisterStatus.CONFIRMED)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이미 수강신청을 확정했습니다.");
        }
        if (registrationRepository.existsByStudentAndLecture(student, lecture)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 신청한 분반입니다.");
        }
        if (registrationRepository.existsByStudentAndLecture_Subject(student, lecture.getSubject())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 같은 과목을 신청했습니다.");
        }
        if (lecture.isFull()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "정원이 가득 찼습니다.");
        }

        List<Registration> mine = registrationRepository.findByStudent(student);
        int total = mine.stream().mapToInt(r -> r.getLecture().getSubject().getCredit()).sum();
        if (total + lecture.getSubject().getCredit() > MAX_CREDIT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "최대 " + MAX_CREDIT + "학점까지 신청할 수 있습니다.");
        }
        for (Registration r : mine) {
            if (r.getLecture().overlaps(lecture.getTimes())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        r.getLecture().getSubject().getName() + "와(과) 시간이 겹칩니다.");
            }
        }

        Registration saved = registrationRepository.save(new Registration(student, lecture));
        lecture.increaseCount();
        return RegisterDto.from(saved);
    }

    public MyRegisterDto myList(Long studentId) {
        List<Registration> mine = registrationRepository.findByStudent(getStudent(studentId));
        List<RegisterDto> list = mine.stream().map(RegisterDto::from).toList();
        int total = mine.stream().mapToInt(r -> r.getLecture().getSubject().getCredit()).sum();
        boolean confirmed = mine.stream().anyMatch(r -> r.getStatus() == RegisterStatus.CONFIRMED);
        return new MyRegisterDto(list, total, confirmed);
    }

    @Transactional
    public void cancel(Long studentId, Long registerId) {
        Student student = getStudent(studentId);
        Registration r = registrationRepository.findById(registerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "신청 내역이 없습니다."));
        if (!r.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 신청만 취소할 수 있습니다.");
        }
        if (r.getStatus() == RegisterStatus.CONFIRMED) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "확정 후에는 취소할 수 없습니다.");
        }
        r.getLecture().decreaseCount();
        registrationRepository.delete(r);
    }

    @Transactional
    public MyRegisterDto confirm(Long studentId) {
        List<Registration> mine = registrationRepository.findByStudent(getStudent(studentId));
        if (mine.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "신청한 분반이 없습니다.");
        }
        if (mine.stream().anyMatch(r -> r.getStatus() == RegisterStatus.CONFIRMED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 확정했습니다.");
        }
        mine.forEach(Registration::confirm);
        return myList(studentId);
    }

    public List<TimetableDto> timetable(String role, Long id) {
        List<Lecture> lectures = "PROFESSOR".equals(role)
                ? lectureRepository.findByProfessor(getProfessor(id))
                : registrationRepository.findByStudent(getStudent(id)).stream().map(Registration::getLecture).toList();

        List<TimetableDto> result = new ArrayList<>();
        for (Lecture l : lectures) {
            l.getTimes().forEach(t -> result.add(
                    new TimetableDto(l.getId(), t.getDay(), t.getPeriod(), l.getSubject().getName(), l.getClassNum())));
        }
        return result;
    }

    public List<SubjectDto> subjects() {
        return subjectRepository.findAll().stream().map(SubjectDto::from).toList();
    }

    public List<LectureDto> myLectures(Long profId) {
        return lectureRepository.findByProfessor(getProfessor(profId)).stream().map(LectureDto::from).toList();
    }

    @Transactional
    public LectureDto create(Long profId, LectureReq req) {
        Professor prof = getProfessor(profId);
        checkDuplicateTimes(req.times());

        Subject subject = subjectRepository.findByName(req.subjectName().trim()).orElse(null);
        if (subject != null && subject.getCredit() != req.credit()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "같은 이름의 과목이 이미 " + subject.getCredit() + "학점으로 있습니다.");
        }
        if (subject != null && lectureRepository.existsBySubjectAndClassNum(subject, req.classNum())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 있는 분반 번호입니다.");
        }
        checkProfessorOverlap(prof, toTimes(req.times()), null);

        if (subject == null) {
            subject = subjectRepository.save(new Subject(req.subjectName().trim(), req.credit(), prof.getMajor()));
        }
        Lecture lecture = new Lecture(subject, prof, req.classNum(), req.maxCount());
        req.times().forEach(t -> lecture.addTime(t.day(), t.period()));
        return LectureDto.from(lectureRepository.save(lecture));
    }

    @Transactional
    public LectureDto update(Long profId, Long lectureId, LectureUpdateReq req) {
        Professor prof = getProfessor(profId);
        Lecture lecture = myLecture(prof, lectureId);
        checkDuplicateTimes(req.times());

        if (req.maxCount() < lecture.getNowCount()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "정원은 현재 신청 인원(" + lecture.getNowCount() + "명)보다 작을 수 없습니다.");
        }

        List<LectureTime> newTimes = toTimes(req.times());
        boolean timeChanged = !sameSlots(lecture.getTimes(), newTimes);
        if (timeChanged && registrationRepository.existsByLecture(lecture)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "수강생이 있는 분반은 시간을 바꿀 수 없습니다.");
        }
        if (timeChanged) {
            checkProfessorOverlap(prof, newTimes, lecture.getId());
            lecture.replaceTimes(newTimes);
        }
        lecture.changeMaxCount(req.maxCount());
        return LectureDto.from(lecture);
    }

    @Transactional
    public void delete(Long profId, Long lectureId) {
        Lecture lecture = myLecture(getProfessor(profId), lectureId);
        if (registrationRepository.existsByLecture(lecture)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "수강생이 있는 분반은 삭제할 수 없습니다.");
        }
        lectureRepository.delete(lecture);
    }

    public List<StudentDto> students(Long profId, Long lectureId) {
        Lecture lecture = myLecture(getProfessor(profId), lectureId);
        return registrationRepository.findByLecture(lecture).stream()
                .map(r -> StudentDto.from(r.getStudent()))
                .toList();
    }

    private Lecture myLecture(Professor prof, Long lectureId) {
        Lecture lecture = findLecture(lectureId);
        if (!lecture.getProfessor().getId().equals(prof.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "본인 분반만 관리할 수 있습니다.");
        }
        return lecture;
    }

    private void checkProfessorOverlap(Professor prof, List<LectureTime> newTimes, Long exceptId) {
        for (Lecture l : lectureRepository.findByProfessor(prof)) {
            if (l.getId().equals(exceptId)) {
                continue;
            }
            if (l.overlaps(newTimes)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "내가 개설한 " + l.getSubject().getName() + " 분반과 시간이 겹칩니다.");
            }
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

    private List<LectureTime> toTimes(List<TimeDto> times) {
        return times.stream().map(t -> new LectureTime(null, t.day(), t.period())).toList();
    }

    private boolean sameSlots(List<LectureTime> a, List<LectureTime> b) {
        if (a.size() != b.size()) {
            return false;
        }
        return a.stream().allMatch(x -> b.stream().anyMatch(x::sameSlot));
    }
}
