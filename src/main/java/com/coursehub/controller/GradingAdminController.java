package com.coursehub.controller;

import com.coursehub.dto.GradeSubmission;
import com.coursehub.model.Course;
import com.coursehub.repository.CourseRepository;
import com.coursehub.service.GradingServiceClient;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

// Admin pages that use the Grading Service. /admin/** is already restricted to ADMIN.
@Controller
@RequestMapping("/admin/grades")
public class GradingAdminController {

    private final CourseRepository courseRepository;
    private final GradingServiceClient gradingClient;

    public GradingAdminController(CourseRepository courseRepository, GradingServiceClient gradingClient) {
        this.courseRepository = courseRepository;
        this.gradingClient = gradingClient;
    }

    // Shows the live summary from port 8081, or a banner if that service is offline
    @GetMapping
    public String gradesPage(Model model) {
        model.addAttribute("courses", courseRepository.findAll(Sort.by("title")));
        try {
            model.addAttribute("summary", gradingClient.fetchSummary());
            model.addAttribute("gradingOnline", true);
        } catch (RestClientException ex) {
            model.addAttribute("summary", List.of());
            model.addAttribute("gradingOnline", false);
        }
        return "admin/grades";
    }

    // Sends a new grade to the Grading Service. The course title comes from CourseHub's own database.
    @PostMapping
    public String recordGrade(@RequestParam Long courseId,
                              @RequestParam String studentName,
                              @RequestParam Integer score,
                              @RequestParam String semester,
                              RedirectAttributes redirectAttributes) {
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Choose a course from the list.");
            return "redirect:/admin/grades";
        }

        String name = studentName.trim();
        String term = semester.trim();
        if (name.length() < 2 || name.length() > 60) {
            redirectAttributes.addFlashAttribute("errorMessage", "Student name must be 2 to 60 characters.");
            return "redirect:/admin/grades";
        }
        if (score < 0 || score > 100) {
            redirectAttributes.addFlashAttribute("errorMessage", "Score must be between 0 and 100.");
            return "redirect:/admin/grades";
        }
        if (term.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Semester is required.");
            return "redirect:/admin/grades";
        }

        try {
            gradingClient.createGrade(new GradeSubmission(name, courseId, course.getTitle(), score, term));
            redirectAttributes.addFlashAttribute("successMessage",
                    "Grade recorded for " + name + " in " + course.getTitle() + ".");
        } catch (RestClientException ex) {
            // The app keeps running. The admin gets a clear message instead of an error page.
            redirectAttributes.addFlashAttribute("errorMessage",
                    "The Grading Service could not be reached, so the grade was not saved. "
                            + "Make sure it is running on port 8081.");
        }
        return "redirect:/admin/grades";
    }
}
