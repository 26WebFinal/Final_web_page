package edu.handong.sugang.domain;

import jakarta.persistence.*;

@Entity
public class Professor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String major;

    protected Professor() {
    }

    public Professor(String name, String email, String major) {
        this.name = name;
        this.email = email;
        this.major = major;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getMajor() { return major; }
}
