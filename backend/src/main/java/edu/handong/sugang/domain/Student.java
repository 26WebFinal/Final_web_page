package edu.handong.sugang.domain;

import jakarta.persistence.*;

@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String studentNum;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String major;

    protected Student() {
    }

    public Student(String studentNum, String name, String email, String major) {
        this.studentNum = studentNum;
        this.name = name;
        this.email = email;
        this.major = major;
    }

    public Long getId() { return id; }
    public String getStudentNum() { return studentNum; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMajor() { return major; }
}
