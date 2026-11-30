package edu.handong.sugang.controller;

import edu.handong.sugang.dto.TimetableDto;
import edu.handong.sugang.service.ProfLectureService;
import edu.handong.sugang.service.RegisterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "시간표")
@RestController
@RequestMapping("/api/timetable")
public class TimetableController {

    private final RegisterService registerService;
    private final ProfLectureService profLectureService;

    public TimetableController(RegisterService registerService, ProfLectureService profLectureService) {
        this.registerService = registerService;
        this.profLectureService = profLectureService;
    }

    @Operation(summary = "내 시간표", description = "학생이면 신청한 분반, 교수면 개설한 분반")
    @GetMapping
    public List<TimetableDto> timetable(@RequestHeader(value = "X-User-Role", defaultValue = "STUDENT") String role,
                                        @RequestHeader(value = "X-User-Id", defaultValue = "1") Long id) {
        if ("PROFESSOR".equals(role)) {
            return profLectureService.timetable(id);
        }
        return registerService.studentTimetable(id);
    }
}
