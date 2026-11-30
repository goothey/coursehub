package com.coursehub.controller;

import com.coursehub.repository.CourseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

// Runs as a logged-in instructor, because only instructors and admins can add courses
@WebMvcTest(CourseController.class)
@WithMockUser(roles = "INSTRUCTOR")
class CourseValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourseRepository courseRepository;

    @Test
    void emptySubmissionShowsErrorsAndDoesNotSave() throws Exception {
        mockMvc.perform(post("/courses").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/add-course"))
                .andExpect(model().attributeHasFieldErrors("course", "title", "category", "difficulty", "durationHours", "price"))
                .andExpect(content().string(containsString("Title is required")));

        verify(courseRepository, never()).save(any());
    }

    @Test
    void badValuesShowClearMessagesAndDoNotSave() throws Exception {
        mockMvc.perform(post("/courses").with(csrf())
                        .param("title", "Hi")
                        .param("category", "PROGRAMMING")
                        .param("difficulty", "BEGINNER")
                        .param("durationHours", "500")
                        .param("price", "-5"))
                .andExpect(status().isOk())
                .andExpect(view().name("courses/add-course"))
                .andExpect(model().attributeHasFieldErrors("course", "title", "durationHours", "price"))
                .andExpect(content().string(containsString("Title must be between 5 and 100 characters")))
                .andExpect(content().string(containsString("Duration must be between 1 and 200 hours")))
                .andExpect(content().string(containsString("Price cannot be negative")));

        verify(courseRepository, never()).save(any());
    }

    @Test
    void validSubmissionSavesAndRedirectsToDetailPage() throws Exception {
        when(courseRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/courses").with(csrf())
                        .param("title", "Valid Test Course")
                        .param("category", "MATH")
                        .param("difficulty", "ADVANCED")
                        .param("durationHours", "30")
                        .param("price", "99.00")
                        .param("description", "A course used in the validation test."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/courses/*"));

        verify(courseRepository).save(any());
    }
}
