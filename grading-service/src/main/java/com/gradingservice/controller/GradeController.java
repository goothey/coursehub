package com.gradingservice.controller;

import com.gradingservice.dto.CourseSummary;
import com.gradingservice.dto.GradeRequest;
import com.gradingservice.model.Grade;
import com.gradingservice.service.GradeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/grades")
public class GradeController {

    private final GradeService gradeService;

    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    // GET /api/grades, or /api/grades?courseId=1&semester=Fall%202026
    @GetMapping
    public List<Grade> list(@RequestParam(required = false) Long courseId,
                            @RequestParam(required = false) String semester) {
        return gradeService.findAll(courseId, semester);
    }

    // GET /api/grades/summary: average score and pass rate per course
    @GetMapping("/summary")
    public List<CourseSummary> summary() {
        return gradeService.summaryByCourse();
    }

    @GetMapping("/{id}")
    public Grade get(@PathVariable Long id) {
        return gradeService.findById(id);
    }

    // POST returns 201 Created with a Location header
    @PostMapping
    public ResponseEntity<Grade> create(@Valid @RequestBody GradeRequest request) {
        Grade saved = gradeService.create(request);
        return ResponseEntity.created(URI.create("/api/grades/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public Grade update(@PathVariable Long id, @Valid @RequestBody GradeRequest request) {
        return gradeService.update(id, request);
    }

    // DELETE returns 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gradeService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
