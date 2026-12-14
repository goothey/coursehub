package com.gradingservice.service;

import com.gradingservice.dto.CourseSummary;
import com.gradingservice.dto.GradeRequest;
import com.gradingservice.exception.GradeNotFoundException;
import com.gradingservice.model.Grade;
import com.gradingservice.repository.GradeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class GradeService {

    private final GradeRepository gradeRepository;

    public GradeService(GradeRepository gradeRepository) {
        this.gradeRepository = gradeRepository;
    }

    public List<Grade> findAll(Long courseId, String semester) {
        List<Specification<Grade>> filters = new ArrayList<>();
        if (courseId != null) {
            filters.add((root, query, cb) -> cb.equal(root.get("courseId"), courseId));
        }
        if (semester != null && !semester.isBlank()) {
            filters.add((root, query, cb) -> cb.equal(root.get("semester"), semester));
        }
        return gradeRepository.findAll(Specification.allOf(filters), Sort.by("id"));
    }

    public Grade findById(Long id) {
        return gradeRepository.findById(id).orElseThrow(() -> new GradeNotFoundException(id));
    }

    public Grade create(GradeRequest request) {
        Grade grade = new Grade();
        copyFields(grade, request);
        return gradeRepository.save(grade);
    }

    public Grade update(Long id, GradeRequest request) {
        Grade grade = findById(id);
        copyFields(grade, request);
        return gradeRepository.save(grade);
    }

    public void delete(Long id) {
        gradeRepository.delete(findById(id));
    }

    // Custom endpoint logic: group grades by course and calculate averages and pass rates
    public List<CourseSummary> summaryByCourse() {
        Map<Long, List<Grade>> grouped = gradeRepository.findAll().stream()
                .collect(Collectors.groupingBy(Grade::getCourseId, TreeMap::new, Collectors.toList()));

        return grouped.entrySet().stream()
                .map(entry -> {
                    List<Grade> grades = entry.getValue();
                    double average = grades.stream().mapToInt(Grade::getScore).average().orElse(0);
                    long passed = grades.stream().filter(Grade::isPassing).count();
                    double passRate = passed * 100.0 / grades.size();
                    return new CourseSummary(
                            entry.getKey(),
                            grades.get(0).getCourseTitle(),
                            grades.size(),
                            round(average),
                            round(passRate));
                })
                .toList();
    }

    private void copyFields(Grade grade, GradeRequest request) {
        grade.setStudentName(request.studentName().trim());
        grade.setCourseId(request.courseId());
        grade.setCourseTitle(request.courseTitle().trim());
        grade.setScore(request.score());
        grade.setSemester(request.semester().trim());
    }

    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}
