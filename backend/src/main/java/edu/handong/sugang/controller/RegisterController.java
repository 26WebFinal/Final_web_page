package edu.handong.sugang.controller;

import edu.handong.sugang.dto.MyRegisterDto;
import edu.handong.sugang.dto.RegisterDto;
import edu.handong.sugang.dto.RegisterReq;
import edu.handong.sugang.service.RegisterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "수강신청 (학생)")
@RestController
@RequestMapping("/api/register")
public class RegisterController {

    private final RegisterService registerService;

    public RegisterController(RegisterService registerService) {
        this.registerService = registerService;
    }

    @Operation(summary = "수강신청")
    @PostMapping
    public ResponseEntity<RegisterDto> register(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId,
                                                @Valid @RequestBody RegisterReq req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registerService.register(studentId, req.lectureId()));
    }

    @Operation(summary = "내 신청 목록")
    @GetMapping
    public MyRegisterDto myList(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId) {
        return registerService.myList(studentId);
    }

    @Operation(summary = "신청 취소")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancel(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId,
                                       @PathVariable Long id) {
        registerService.cancel(studentId, id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "수강신청 확정")
    @PostMapping("/confirm")
    public MyRegisterDto confirm(@RequestHeader(value = "X-User-Id", defaultValue = "1") Long studentId) {
        return registerService.confirm(studentId);
    }
}
