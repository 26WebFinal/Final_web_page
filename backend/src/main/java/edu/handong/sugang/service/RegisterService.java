package edu.handong.sugang.service;

import edu.handong.sugang.domain.Lecture;
import edu.handong.sugang.domain.RegisterStatus;
import edu.handong.sugang.domain.Registration;
import edu.handong.sugang.domain.Student;
import edu.handong.sugang.dto.MyRegisterDto;
import edu.handong.sugang.dto.RegisterDto;
import edu.handong.sugang.dto.TimetableDto;
import edu.handong.sugang.exception.ApiException;
import edu.handong.sugang.repository.RegistrationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class RegisterService {

    public static final int MAX_CREDIT = 18;

    private final RegistrationRepository registrationRepository;
    private final LectureService lectureService;
    private final UserService userService;

    public RegisterService(RegistrationRepository registrationRepository, LectureService lectureService, UserService userService) {
        this.registrationRepository = registrationRepository;
        this.lectureService = lectureService;
        this.userService = userService;
    }

    // 수강신청: 검사 5가지를 통과하면 신청 저장 + 현재 인원 +1을 한 트랜잭션으로 처리
    @Transactional
    public RegisterDto register(Long studentId, Long lectureId) {
        Student student = userService.getStudent(studentId);
        Lecture lecture = lectureService.find(lectureId);

        if (registrationRepository.existsByStudentAndStatus(student, RegisterStatus.CONFIRMED)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ALREADY_CONFIRMED", "이미 수강신청을 확정했습니다.");
        }
        if (registrationRepository.existsByStudentAndLecture(student, lecture)) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_REGISTERED", "이미 신청한 분반입니다.");
        }
        if (registrationRepository.existsByStudentAndLecture_Subject(student, lecture.getSubject())) {
            throw new ApiException(HttpStatus.CONFLICT, "DUPLICATE_SUBJECT", "이미 같은 과목을 신청했습니다.");
        }
        if (lecture.isFull()) {
            throw new ApiException(HttpStatus.CONFLICT, "FULL", "정원이 가득 찼습니다.");
        }

        List<Registration> mine = registrationRepository.findByStudent(student);
        int total = mine.stream().mapToInt(r -> r.getLecture().getSubject().getCredit()).sum();
        if (total + lecture.getSubject().getCredit() > MAX_CREDIT) {
            throw new ApiException(HttpStatus.CONFLICT, "CREDIT_OVER", "최대 " + MAX_CREDIT + "학점까지 신청할 수 있습니다.");
        }
        for (Registration r : mine) {
            if (r.getLecture().overlaps(lecture.getTimes())) {
                throw new ApiException(HttpStatus.CONFLICT, "TIME_CONFLICT",
                        r.getLecture().getSubject().getName() + "와(과) 시간이 겹칩니다.");
            }
        }

        Registration saved = registrationRepository.save(new Registration(student, lecture));
        lecture.increaseCount();
        return RegisterDto.from(saved);
    }

    public MyRegisterDto myList(Long studentId) {
        Student student = userService.getStudent(studentId);
        List<Registration> mine = registrationRepository.findByStudent(student);
        List<RegisterDto> list = mine.stream().map(RegisterDto::from).toList();
        int total = mine.stream().mapToInt(r -> r.getLecture().getSubject().getCredit()).sum();
        boolean confirmed = mine.stream().anyMatch(r -> r.getStatus() == RegisterStatus.CONFIRMED);
        return new MyRegisterDto(list, total, confirmed);
    }

    @Transactional
    public void cancel(Long studentId, Long registerId) {
        Student student = userService.getStudent(studentId);
        Registration r = registrationRepository.findById(registerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "신청 내역이 없습니다."));
        if (!r.getStudent().getId().equals(student.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "본인 신청만 취소할 수 있습니다.");
        }
        if (r.getStatus() == RegisterStatus.CONFIRMED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ALREADY_CONFIRMED", "확정 후에는 취소할 수 없습니다.");
        }
        r.getLecture().decreaseCount();
        registrationRepository.delete(r);
    }

    @Transactional
    public MyRegisterDto confirm(Long studentId) {
        Student student = userService.getStudent(studentId);
        List<Registration> mine = registrationRepository.findByStudent(student);
        if (mine.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "EMPTY", "신청한 분반이 없습니다.");
        }
        if (mine.stream().anyMatch(r -> r.getStatus() == RegisterStatus.CONFIRMED)) {
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_CONFIRMED", "이미 확정했습니다.");
        }
        mine.forEach(Registration::confirm);
        return myList(studentId);
    }

    public List<TimetableDto> studentTimetable(Long studentId) {
        Student student = userService.getStudent(studentId);
        List<TimetableDto> result = new ArrayList<>();
        for (Registration r : registrationRepository.findByStudent(student)) {
            Lecture l = r.getLecture();
            l.getTimes().forEach(t -> result.add(
                    new TimetableDto(l.getId(), t.getDay(), t.getPeriod(), l.getSubject().getName(), l.getClassNum())));
        }
        return result;
    }
}
