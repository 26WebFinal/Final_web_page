package edu.handong.sugang.controller;

import edu.handong.sugang.dto.RequestDto.*;
import edu.handong.sugang.dto.ResponseDto.*;
import edu.handong.sugang.service.SugangService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@CrossOrigin(originPatterns = "${app.cors.allowed-origins}")
@RestController
@RequestMapping("/api")
public class SugangController {

    private final SugangService service;

    public SugangController(SugangService service) {
        this.service = service;
    }

    @GetMapping("/user/me")
    public UserDto me(@RequestHeader("X-User-Id") Long id) {
        return service.me(id);
    }

    @PostMapping("/user/google")
    public UserDto google(@RequestBody Map<String, String> body) {
        return service.googleLogin(body.get("credential"));
    }

    @GetMapping("/lectures")
    public List<LectureDto> lectures(@RequestHeader("X-User-Id") Long studentId) {
        return service.practiceLectures(studentId);
    }

    @GetMapping("/register")
    public List<LectureDto> myTimetable(@RequestHeader("X-User-Id") Long studentId) {
        return service.myTimetable(studentId);
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestHeader("X-User-Id") Long studentId,
                                                @Valid @RequestBody RegisterReq req) {
        service.register(studentId, req.lectureId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/register/{lectureId}")
    public ResponseEntity<Void> withdraw(@RequestHeader("X-User-Id") Long studentId,
                                         @PathVariable Long lectureId) {
        service.withdraw(studentId, lectureId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/prof/lectures")
    public ResponseEntity<LectureDto> create(@RequestHeader("X-User-Id") Long studentId,
                                             @Valid @RequestBody LectureReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(studentId, req));
    }

    @GetMapping("/prof/lectures")
    public List<LectureDto> myLectures(@RequestHeader("X-User-Id") Long studentId) {
        return service.myLectures(studentId);
    }

    @DeleteMapping("/prof/lectures/{id}")
    public ResponseEntity<Void> delete(@RequestHeader("X-User-Id") Long studentId,
                                       @PathVariable Long id) {
        service.delete(studentId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/server-time")
    public Map<String, Long> serverTime() {
        return Map.of("now", System.currentTimeMillis());
    }

    @PostMapping("/practice/enter")
    public EnterDto enter(@RequestHeader("X-User-Id") Long studentId,
                          @Valid @RequestBody EnterReq req) {
        return service.enter(studentId, req.level(), req.priorityIds());
    }

    @PostMapping("/practice/finish")
    public ResponseEntity<Void> finish(@RequestHeader("X-User-Id") Long studentId) {
        service.finishPractice(studentId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/practice/records")
    public RecordsDto records(@RequestHeader("X-User-Id") Long studentId) {
        return service.records(studentId);
    }
}
