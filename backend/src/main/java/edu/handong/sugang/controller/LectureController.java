package edu.handong.sugang.controller;

import edu.handong.sugang.domain.Day;
import edu.handong.sugang.dto.LectureDto;
import edu.handong.sugang.service.LectureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "분반 검색")
@RestController
@RequestMapping("/api/lectures")
public class LectureController {

    private final LectureService lectureService;

    public LectureController(LectureService lectureService) {
        this.lectureService = lectureService;
    }

    @Operation(summary = "분반 검색", description = "keyword는 과목명 또는 교수명, major는 학과, day는 요일(MON~FRI)")
    @GetMapping
    public List<LectureDto> search(@RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) String major,
                                   @RequestParam(required = false) Day day) {
        return lectureService.search(keyword, major, day);
    }

    @Operation(summary = "분반 상세")
    @GetMapping("/{id}")
    public LectureDto get(@PathVariable Long id) {
        return lectureService.get(id);
    }
}
