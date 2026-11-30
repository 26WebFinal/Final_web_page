package edu.handong.sugang.controller;

import edu.handong.sugang.dto.*;
import edu.handong.sugang.service.ProfLectureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 핵심 엔티티(분반) 전체 CRUD
@Tag(name = "분반 관리 (교수)")
@RestController
@RequestMapping("/api/prof")
public class ProfLectureController {

    private final ProfLectureService service;

    public ProfLectureController(ProfLectureService service) {
        this.service = service;
    }

    @Operation(summary = "과목 목록")
    @GetMapping("/subjects")
    public List<SubjectDto> subjects() {
        return service.subjects();
    }

    @Operation(summary = "분반 개설 (Create)")
    @PostMapping("/lectures")
    public ResponseEntity<LectureDto> create(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                             @Valid @RequestBody LectureReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(profId, req));
    }

    @Operation(summary = "내 분반 목록 (Read)")
    @GetMapping("/lectures")
    public List<LectureDto> myLectures(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId) {
        return service.myLectures(profId);
    }

    @Operation(summary = "분반 수정 (Update)", description = "정원과 시간만 바꿀 수 있다")
    @PutMapping("/lectures/{id}")
    public LectureDto update(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                             @PathVariable Long id, @Valid @RequestBody LectureUpdateReq req) {
        return service.update(profId, id, req);
    }

    @Operation(summary = "분반 삭제 (Delete)")
    @DeleteMapping("/lectures/{id}")
    public ResponseEntity<Void> delete(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                       @PathVariable Long id) {
        service.delete(profId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "분반 수강생 목록")
    @GetMapping("/lectures/{id}/students")
    public List<StudentDto> students(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long profId,
                                     @PathVariable Long id) {
        return service.students(profId, id);
    }
}
