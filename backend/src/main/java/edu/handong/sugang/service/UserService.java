package edu.handong.sugang.service;

import edu.handong.sugang.domain.Professor;
import edu.handong.sugang.domain.Student;
import edu.handong.sugang.dto.UserDto;
import edu.handong.sugang.exception.ApiException;
import edu.handong.sugang.repository.ProfessorRepository;
import edu.handong.sugang.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;

    @Value("${google.client-id}")
    private String googleClientId;

    public UserService(StudentRepository studentRepository, ProfessorRepository professorRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
    }

    public Student getStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "등록된 학생이 아닙니다."));
    }

    public Professor getProfessor(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", "교수만 사용할 수 있습니다."));
    }

    public UserDto me(String role, Long id) {
        if ("PROFESSOR".equals(role)) {
            Professor p = getProfessor(id);
            return new UserDto(p.getId(), p.getName(), p.getEmail(), "PROFESSOR", p.getMajor());
        }
        Student s = getStudent(id);
        return new UserDto(s.getId(), s.getName(), s.getEmail(), "STUDENT", s.getMajor());
    }

    // 구글이 준 ID 토큰을 구글에 다시 물어봐서 검증하고, 그 이메일의 학생을 찾아(없으면 만들어) 돌려준다.
    // ponytail: 토큰 검증을 구글 tokeninfo API 호출로 처리. 로그인이 많아지면 google-api-client로 서버에서 직접 서명 검증.
    @Transactional
    public UserDto googleLogin(String credential) {
        Map<?, ?> info;
        try {
            info = RestClient.create().get()
                    .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", credential)
                    .retrieve()
                    .body(Map.class);
        } catch (RestClientException e) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "구글 로그인에 실패했습니다.");
        }
        // aud = 이 토큰이 발급된 대상. 우리 사이트용 토큰이 아니면 거절한다.
        if (info == null || googleClientId.isBlank() || !googleClientId.equals(info.get("aud"))
                || !"true".equals(String.valueOf(info.get("email_verified")))) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "구글 로그인에 실패했습니다.");
        }
        String email = (String) info.get("email");
        String name = info.get("name") != null ? (String) info.get("name") : email;
        // ponytail: 처음 로그인하면 자동 가입, 학번은 구글 고유번호(sub)로 대체. 실제 학번이 필요해지면 입력 화면 추가.
        Student s = studentRepository.findByEmail(email)
                .orElseGet(() -> studentRepository.save(new Student((String) info.get("sub"), name, email, null)));
        return new UserDto(s.getId(), s.getName(), s.getEmail(), "STUDENT", s.getMajor());
    }
}
