package com.elearning.service;

import com.elearning.dto.request.ExamSubmitRequest;
import com.elearning.dto.response.ExamTakeResponse;
import com.elearning.dto.response.ExamQuestionResponse;
import com.elearning.entity.*;
import com.elearning.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ExamSubmissionService {

    private final ExamStudentRepository examStudentRepository;
    private final ExamSubmissionRepository submissionRepository;
    private final ExamAnswerRepository answerRepository;

    @Value("${app.exam.grading-delay-minutes:60}")
    private long gradingDelayMinutes;

    public ExamTakeResponse getExamByToken(String token) {
        ExamStudent student = examStudentRepository.findByAccessToken(token)
            .orElseThrow(() -> new RuntimeException("Token d'accès invalide"));

        Exam exam = student.getExam();
        if (exam.getStatus() != ExamStatus.PUBLISHED) {
            throw new IllegalStateException("Cet examen n'est pas disponible");
        }

        List<ExamQuestionResponse> questions = exam.getQuestions().stream()
            .map(q -> ExamQuestionResponse.builder()
                .id(q.getId())
                .questionText(q.getQuestionText())
                .maxScore(q.getMaxScore())
                .orderIndex(q.getOrderIndex())
                .build())
            .toList();

        return ExamTakeResponse.builder()
            .examId(exam.getId())
            .examTitle(exam.getTitle())
            .examDescription(exam.getDescription())
            .studentName(student.getStudentName())
            .studentEmail(student.getStudentEmail())
            .status(student.getStatus().name())
            .questions(questions)
            .gradingDelayMinutes(gradingDelayMinutes)
            .build();
    }

    @Transactional
    public ExamTakeResponse startExam(String token) {
        ExamStudent student = examStudentRepository.findByAccessToken(token)
            .orElseThrow(() -> new RuntimeException("Token d'accès invalide"));

        if (student.getStatus() == StudentExamStatus.SUBMITTED || student.getStatus() == StudentExamStatus.GRADED) {
            throw new IllegalStateException("Vous avez déjà soumis cet examen");
        }

        student.setStatus(StudentExamStatus.STARTED);
        examStudentRepository.save(student);

        return getExamByToken(token);
    }

    @Transactional
    public void submitExam(String token, ExamSubmitRequest request) {
        ExamStudent student = examStudentRepository.findByAccessToken(token)
            .orElseThrow(() -> new RuntimeException("Token d'accès invalide"));

        if (student.getStatus() == StudentExamStatus.SUBMITTED || student.getStatus() == StudentExamStatus.GRADED) {
            throw new IllegalStateException("Vous avez déjà soumis cet examen");
        }

        if (student.getStatus() == StudentExamStatus.INVITED) {
            student.setStatus(StudentExamStatus.STARTED);
        }

        Exam exam = student.getExam();
        Map<Long, ExamQuestion> questionsById = exam.getQuestions().stream()
            .collect(Collectors.toMap(ExamQuestion::getId, q -> q));

        ExamSubmission submission = ExamSubmission.builder()
            .examStudent(student)
            .submittedAt(LocalDateTime.now())
            .isGraded(false)
            .build();

        List<ExamAnswer> answers = new ArrayList<>();
        for (var answerReq : request.getAnswers()) {
            ExamQuestion question = questionsById.get(answerReq.getQuestionId());
            if (question != null) {
                answers.add(ExamAnswer.builder()
                    .submission(submission)
                    .question(question)
                    .studentAnswer(answerReq.getAnswer())
                    .build());
            }
        }
        submission.setAnswers(answers);

        submissionRepository.save(submission);

        student.setStatus(StudentExamStatus.SUBMITTED);
        examStudentRepository.save(student);

        log.info("Examen soumis par {} à {}", student.getStudentEmail(), submission.getSubmittedAt());
    }
}
