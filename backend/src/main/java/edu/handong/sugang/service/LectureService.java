package edu.handong.sugang.service;

import edu.handong.sugang.domain.Day;
import edu.handong.sugang.domain.Lecture;
import edu.handong.sugang.dto.LectureDto;
import edu.handong.sugang.exception.ApiException;
import edu.handong.sugang.repository.LectureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class LectureService {

    private final LectureRepository lectureRepository;

    public LectureService(LectureRepository lectureRepository) {
        this.lectureRepository = lectureRepository;
    }

    // 검색어(과목명·교수명)는 Query Method로 찾고, 학과·요일은 결과에서 한 번 더 거른다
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

    public LectureDto get(Long id) {
        return LectureDto.from(find(id));
    }

    public Lecture find(Long id) {
        return lectureRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", "없는 분반입니다."));
    }
}
