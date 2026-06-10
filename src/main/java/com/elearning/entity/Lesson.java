package com.elearning.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "lessons")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Lesson {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String title;
    @Column(columnDefinition = "TEXT") private String description;
    private String videoUrl;
    private String pdfUrl;
    private Integer duration;
    private Integer orderIndex;
    @Enumerated(EnumType.STRING) private LessonType type;

   @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    public enum LessonType { VIDEO, PDF, QUIZ, CODE_EXERCISE }
}
