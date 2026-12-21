package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Candidate;
import com.pluralsight.demo.internship.service.CandidateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidateController.class)
class CandidateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CandidateService mockCandidateService;

    @Test
    void getAllCandidates_shouldReturnListOfCandidates() throws Exception {
        // ARRANGE: Set up test data
        Candidate testCandidateOne = new Candidate("Test Name One", "testNameOne@example.com", "Computer Science");
        testCandidateOne.setId(1L);
        testCandidateOne.setRegisteredAt(LocalDateTime.now());
        testCandidateOne.setVisible(true);

        Candidate testCandidateTwo = new Candidate("Test Name Two", "testNameTwo@example.com", "Computer Science");
        testCandidateTwo.setId(2L);
        testCandidateTwo.setRegisteredAt(LocalDateTime.now());
        testCandidateTwo.setVisible(false);

        List<Candidate> testCandidates = Arrays.asList(testCandidateOne, testCandidateTwo);

        when(mockCandidateService.getAllCandidates()).thenReturn(testCandidates);


        // Act & Assert
        mockMvc.perform(get("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Test Name One"))
                .andExpect(jsonPath("$[0].email").value("testNameOne@example.com"))
                .andExpect(jsonPath("$[0].fieldOfStudy").value("Computer Science"))
                .andExpect(jsonPath("$[1].name").value("Test Name Two"))
                .andExpect(jsonPath("$[1].email").value("testNameTwo@example.com"))
                .andExpect(jsonPath("$[1].fieldOfStudy").value("Computer Science"))
                .andExpect(jsonPath("$.length()").value(2));

    }

}