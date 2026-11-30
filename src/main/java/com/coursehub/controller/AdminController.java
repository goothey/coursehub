package com.coursehub.controller;

import com.coursehub.model.AppUser;
import com.coursehub.model.Category;
import com.coursehub.model.Course;
import com.coursehub.model.Difficulty;
import com.coursehub.model.Role;
import com.coursehub.repository.CourseRepository;
import com.coursehub.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// Every URL here is restricted to ADMIN in SecurityConfig
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public AdminController(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("courses", courseRepository.findAll(Sort.by("title")));
        model.addAttribute("users", userRepository.findAll(Sort.by("username")));
        model.addAttribute("pendingRequests", userRepository.findByInstructorRequestedTrue());
        model.addAttribute("roles", Role.values());
        return "admin/dashboard";
    }

    // ----- Courses -----

    @GetMapping("/courses/{id:\\d+}/edit")
    public String editCourseForm(@PathVariable Long id, Model model) {
        model.addAttribute("course", findCourse(id));
        addCourseFormOptions(model, id);
        return "courses/add-course";
    }

    @PostMapping("/courses/{id:\\d+}")
    public String updateCourse(@PathVariable Long id,
                               @Valid @ModelAttribute("course") Course submitted,
                               BindingResult bindingResult,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            addCourseFormOptions(model, id);
            return "courses/add-course";
        }
        // Copy the new values onto the saved record so createdAt is kept
        Course existing = findCourse(id);
        existing.setTitle(submitted.getTitle());
        existing.setCategory(submitted.getCategory());
        existing.setDifficulty(submitted.getDifficulty());
        existing.setDurationHours(submitted.getDurationHours());
        existing.setPrice(submitted.getPrice());
        existing.setDescription(submitted.getDescription());
        courseRepository.save(existing);

        redirectAttributes.addFlashAttribute("successMessage", "Course updated.");
        return "redirect:/admin";
    }

    @PostMapping("/courses/{id:\\d+}/delete")
    public String deleteCourse(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseRepository.delete(findCourse(id));
        redirectAttributes.addFlashAttribute("successMessage", "Course deleted.");
        return "redirect:/admin";
    }

    // ----- Instructor requests -----

    @PostMapping("/users/{id:\\d+}/approve-instructor")
    public String approveInstructor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AppUser user = findUser(id);
        user.setRole(Role.INSTRUCTOR);
        user.setInstructorRequested(false);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Approved " + user.getUsername() + " as an instructor.");
        return "redirect:/admin";
    }

    @PostMapping("/users/{id:\\d+}/reject-instructor")
    public String rejectInstructor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        AppUser user = findUser(id);
        user.setInstructorRequested(false);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Instructor request from " + user.getUsername() + " was rejected.");
        return "redirect:/admin";
    }

    // ----- Users -----

    @PostMapping("/users/{id:\\d+}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             RedirectAttributes redirectAttributes) {
        AppUser user = findUser(id);
        user.setRole(role);
        user.setInstructorRequested(false);
        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage",
                "Updated " + user.getUsername() + " to " + role + ".");
        return "redirect:/admin";
    }

    @PostMapping("/users/{id:\\d+}/delete")
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes redirectAttributes) {
        AppUser user = findUser(id);
        if (user.getUsername().equals(authentication.getName())) {
            redirectAttributes.addFlashAttribute("errorMessage", "You cannot delete your own account.");
        } else {
            userRepository.delete(user);
            redirectAttributes.addFlashAttribute("successMessage", "User deleted.");
        }
        return "redirect:/admin";
    }

    // ----- Helpers -----

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found: " + id));
    }

    private AppUser findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    private void addCourseFormOptions(Model model, Long id) {
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("formAction", "/admin/courses/" + id);
        model.addAttribute("pageTitle", "Edit Course");
    }
}
