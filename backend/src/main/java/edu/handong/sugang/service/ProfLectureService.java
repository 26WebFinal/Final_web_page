package edu.handong.sugang.service;

import edu.handong.sugang.domain.Lecture;
import edu.handong.sugang.domain.LectureTime;
import edu.handong.sugang.domain.Professor;
import edu.handong.sugang.domain.Subject;
import edu.handong.sugang.dto.*;
import edu.handong.sugang.exception.ApiException;
import edu.handong.sugang.repository.LectureRepository;
import edu.handong.sugang.repository.RegistrationRepository;
import edu.handong.sugang.repository.SubjectRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// 교수의 분반 CRUD
@Service
@Transactional(readOnly = true)
public class ProfLectureService {

    private final LectureRepository lectureRepository;
    private final SubjectRepository subjectRepository;
    private final RegistrationRepository registrationRepository;
    private final LectureService lectureService;
    private final UserService userService;

    public ProfLectureService(LectureRepository lectureRepository, SubjectRepository subjectRepository,
                              RegistrationRepository registrationRepository, LectureService lectureService,
                              UserService userService) {
        this.lectureRepository = lectureRepository;
        this.subjectRepository = subjectRepository;
        this.registrationRepository = registrationRepository;
        this.lectureService = lectureService;
        this.userService = userService;
    }

    public List<SubjectDto> subjects() {
        return subjectRepository.findAll().stream().map(SubjectDto::from).toList();
    }

    public List<LectureDto> myLectures(Long profId) {
        Professor prof = userService.getProfessor(profId);
        return lectureRepository.findByProfessor(prof).stream().map(LectureDto::from).toList();
    }

    @Transactional
    public LectureDto create(Long profId, LectureReq req) {
        Professor prof = userService.getProfessor(profId);
        checkDuplicateTimes(req.times());

        Subject subject = subjectRepository.findByName(req.subjectName().trim()).orElse(null);
        if (subject != null && subject.getCredit() != req.credit()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID",
                    "같은 이름의 과목이 이미 " + subject.getCredit() + "학점으로 있습니다.");
        }
        if (subject != null && lectureRepository.existsBySubjectAndClassNum(subject, req.classNum())) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_CLASS", "이미 있는 분반 번호입니다.");
        }

        List<LectureTime> newTimes = toTimes(req.times());
        checkProfessorOverlap(prof, newTimes, null);

        if (subject == null) {
            subject = subjectRepository.save(new Subject(req.subjectName().trim(), req.credit(), prof.getMajor()));
        }
        Lecture lecture = new Lecture(subject, prof, req.classNum(), req.maxCount());
        req.times().forEach(t -> lecture.addTime(t.day(), t.period()));
        return LectureDto.from(lectureRepository.save(lecture));
    }

    @Transactional
    public LectureDto update(Long profId, Long lectureId, LectureUpdateReq req) {
        Professor prof = userService.getProfessor(profId);
        Lecture lecture = myLecture(prof, lectureId);
        checkDuplicateTimes(req.times());

        if (req.maxCount() < lecture.getNowCount()) {
            throw new ApiException(HttpStatus.CONFLICT, "FULL",
                    "정원은 현재 신청 인원(" + lecture.getNowCount() + "명)보다 작을 수 없습니다.");
        }
        List<LectureTime> newTimes = toTimes(req.times());
        boolean timeChanged = !sameSlots(lecture.getTimes(), newTimes);
        if (timeChanged && registrationRepository.existsByLecture(lecture)) {
            throw new ApiException(HttpStatus.CONFLICT, "HAS_STUDENT", "수강생이 있는 분반은 시간을 바꿀 수 없습니다.");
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
        Professor prof = userService.getProfessor(profId);
        Lecture lecture = myLecture(prof, lectureId);
        if (registrationRepository.existsByLecture(lecture)) {
            throw new ApiException(HttpStatus.CONFLICT, "HAS_STUDENT", "수강생이 있는 분반은 삭제할 수 없습니다.");
        }
        lectureRepository.delete(lecture);
    }

    public List<StudentDto> students(Long profId, Long lectureId) {
        Professor prof = userService.getProfessor(profId);
        Lecture lecture = myLecture(prof, lectureId);
        return registrationRepository.findByLecture(lecture).stream()
                .map(r -> StudentDto.from(r.getStudent()))
                .toList();
    }

    public List<TimetableDto> timetable(Long profId) {
        Professor prof = userService.getProfessor(profId);
        List<TimetableDto> result = new ArrayList<>();
        for (Lecture l : lectureRepository.findByProfessor(prof)) {
            l.getTimes().forEach(t -> result.add(
                    new TimetableDto(l.getId(), t.getDay(), t.getPeriod(), l.getSubject().getName(), l.getClassNum())));
        }
        return result;
    }

    private Lecture myLecture(Professor prof, Long lectureId) {
        Lecture lecture = lectureService.find(lectureId);
        if (!lecture.getProfessor().getId().equals(prof.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "본인 분반만 관리할 수 있습니다.");
        }
        return lecture;
    }

    private void checkProfessorOverlap(Professor prof, List<LectureTime> newTimes, Long exceptId) {
        for (Lecture l : lectureRepository.findByProfessor(prof)) {
            if (l.getId().equals(exceptId)) {
                continue;
            }
            if (l.overlaps(newTimes)) {
                throw new ApiException(HttpStatus.CONFLICT, "TIME_CONFLICT",
                        "내가 개설한 " + l.getSubject().getName() + " 분반과 시간이 겹칩니다.");
            }
        }
    }

    private void checkDuplicateTimes(List<TimeDto> times) {
        Set<String> seen = new HashSet<>();
        for (TimeDto t : times) {
            if (!seen.add(t.day() + "-" + t.period())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "INVALID", "같은 시간이 두 번 들어있습니다.");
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
