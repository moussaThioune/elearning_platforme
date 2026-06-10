package com.elearning.config;

import com.elearning.entity.*;
import com.elearning.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) return;
        log.info("Initializing demo data...");

        // Admin
        User admin = User.builder()
            .firstName("Admin").lastName("ELearning")
            .email("admin@elearning.com")
            .password(passwordEncoder.encode("Admin@2024"))
            .role(Role.ROLE_ADMIN).enabled(true).build();
        userRepository.save(admin);

        // Teacher
        User teacher = User.builder()
            .firstName("Moussa").lastName("Diallo")
            .email("teacher@elearning.com")
            .password(passwordEncoder.encode("Teacher@2024"))
            .role(Role.ROLE_TEACHER).enabled(true)
            .bio("Développeur senior passionné par l'enseignement avec 10 ans d'expérience").build();
        userRepository.save(teacher);

        // Student
        User student = User.builder()
            .firstName("Ibrahima").lastName("Sow")
            .email("student@elearning.com")
            .password(passwordEncoder.encode("Student@2024"))
            .role(Role.ROLE_STUDENT).enabled(true).build();
        userRepository.save(student);

        // Courses
        createCourse("Introduction à Java", "Apprenez les bases de la programmation orientée objet avec Java", "java", "BEGINNER", teacher);
        createCourse("Python pour la Data Science", "Maîtrisez Python pour l'analyse de données et le Machine Learning", "python", "INTERMEDIATE", teacher);
        createCourse("Angular 17 - Guide complet", "Construisez des applications web modernes avec Angular", "angular", "INTERMEDIATE", teacher);
        createCourse("Spring Boot & REST API", "Développez des APIs REST robustes avec Spring Boot", "springboot", "INTERMEDIATE", teacher);
        createCourse("SQL & Bases de données", "Maîtrisez SQL de zéro à avancé avec des exercices pratiques", "sql", "BEGINNER", teacher);
        createCourse("JavaScript Moderne ES2024", "Du JavaScript classique aux dernières fonctionnalités ES2024", "javascript", "BEGINNER", teacher);
        createCourse("Algorithmes & Structures de données", "Les fondamentaux de l'algorithmique pour tout développeur", "algorithms", "INTERMEDIATE", teacher);

        log.info("Demo data initialized. Accounts: admin@elearning.com / teacher@elearning.com / student@elearning.com (password: *@2024)");
    }

    private void createCourse(String title, String description, String category, String level, User teacher) {
        Course course = Course.builder()
            .title(title).description(description)
            .category(category).level(level)
            .teacher(teacher).published(true).build();
        Course saved = courseRepository.save(course);

        // Add sample lessons
        List<String> lessonTitles = List.of(
            "Introduction et installation de l'environnement",
            "Variables, types de données et opérateurs",
            "Structures de contrôle : if/else, switch",
            "Boucles : for, while, do-while",
            "Fonctions et méthodes",
            "Collections et tableaux",
            "Programmation orientée objet",
            "Gestion des exceptions",
            "Projet final : Mini application"
        );

        for (int i = 0; i < lessonTitles.size(); i++) {
            Lesson lesson = Lesson.builder()
                .title(lessonTitles.get(i))
                .description("Leçon " + (i+1) + " du cours " + title)
                .type(i % 3 == 0 ? Lesson.LessonType.VIDEO : i % 3 == 1 ? Lesson.LessonType.PDF : Lesson.LessonType.CODE_EXERCISE)
                .duration(20 + (i * 5))
                .orderIndex(i)
                .course(saved).build();
            saved.getLessons().add(lesson);
        }
        courseRepository.save(saved);
    }
}
