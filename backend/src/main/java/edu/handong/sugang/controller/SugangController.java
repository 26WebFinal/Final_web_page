package edu.handong.sugang.controller;

import edu.handong.sugang.domain.SugangDomain.Day;
import edu.handong.sugang.dto.RequestDto.*;
import edu.handong.sugang.dto.ResponseDto.*;
import edu.handong.sugang.service.SugangService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(originPatterns = "${app.cors.allowed-origins}", allowCredentials = "true")
@RestController
@RequestMapping("/api")
public class SugangController {

    private final SugangService service;

    public SugangController(SugangService service) {
        this.service = service;
    }

    @Operation(summary = "내 정보 조회")
    @GetMapping("/user/me")
    public UserDto me(@RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role,
                      @RequestHeader(value = "X-User-Id", defaultValue = "1") Long id) {
        return service.me(role, id);
    }

    @Operation(summary = "구글 로그인 (학생)")
    @PostMapping("/user/google")
    public UserDto google(@RequestBody Map<String, String> body) {
        return service.googleLogin(body.get("credential"));
    }

    @Operation(summary = "분반 검색", description = "keyword는 과목명 또는 교수명, major는 학과, day는 요일(MON~FRI)")
    @GetMapping("/lectures")
    public List<LectureDto> search(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String major,
                                   @RequestParam(required = false) Day day) {
        return service.search(keyword, major, day);
    }

    @Operation(summary = "분반 상세")
    @GetMapping("/lectures/{id}")
    public LectureDto get(@PathVariable Long id) {
        return service.getLecture(id);
    }

    @Operation(summary = "수강신청")
    @PostMapping("/register")
    public ResponseEntity<RegisterDto> register(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId,
                                                @Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(studentId, req.lectureId()));
    }

    @Operation(summary = "내 신청 목록")
    @GetMapping("/register")
    public MyRegisterDto myList(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId) {
        return service.myList(studentId);
    }

    @Operation(summary = "신청 취소")
    @DeleteMapping("/register/{id}")
    public ResponseEntity<Void> cancel(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId,
                                       @PathVariable Long id) {
        service.cancel(studentId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "내 시간표", description = "학생이면 신청한 분반, 교수면 개설한 분반")
    @GetMapping("/timetable")
    public List<TimetableDto> timetable(@RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role,
                                        @RequestHeader(value = "X-User-Id", defaultValue = "1") Long id) {
        return service.timetable(role, id);
    }

    @Operation(summary = "과목 목록")
    @GetMapping("/prof/subjects")
    public List<SubjectDto> subjects() {
        return service.subjects();
    }

    @Operation(summary = "분반 개설 (Create)")
    @PostMapping("/prof/lectures")
    public ResponseEntity<LectureDto> create(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                             @Valid @RequestBody LectureReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(profId, req));
    }

    @Operation(summary = "내 분반 목록 (Read)")
    @GetMapping("/prof/lectures")
    public List<LectureDto> myLectures(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId) {
        return service.myLectures(profId);
    }

    @Operation(summary = "분반 수정 (Update)", description = "정원과 시간만 바꿀 수 있다")
    @PutMapping("/prof/lectures/{id}")
    public LectureDto update(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                             @PathVariable Long id, @Valid @RequestBody LectureUpdateReq req) {
        return service.update(profId, id, req);
    }

    @Operation(summary = "분반 삭제 (Delete)")
    @DeleteMapping("/prof/lectures/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                       @PathVariable Long id) {
        service.delete(profId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "분반 수강생 목록")
    @GetMapping("/prof/lectures/{id}/students")
    public List<StudentDto> students(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                     @PathVariable Long id) {
        return service.students(profId, id);
    }

    @Operation(summary = "서버 시간")
    @GetMapping("/server-time")
    public Map<String, Long> serverTime() {
        return Map.of("now", System.currentTimeMillis());
    }

    @Operation(summary = "수강신청 입장 판정 (연습 시작)")
    @PostMapping("/practice/enter")
    public EnterDto enter(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId,
                          @Valid @RequestBody EnterReq req) {
        return service.enter(studentId, req.level());
    }

    @Operation(summary = "연습 종료 (기록 저장)")
    @PostMapping("/practice/finish")
    public RecordDto finish(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId) {
        return service.finishPractice(studentId);
    }

    @Operation(summary = "연습 기록 조회")
    @GetMapping("/practice/records")
    public RecordsDto records(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId) {
        return service.records(studentId);
    }
}
