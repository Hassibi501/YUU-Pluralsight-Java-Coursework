package com.pluralsight.demo.internship.controller;

import com.pluralsight.demo.internship.model.Internship;
import com.pluralsight.demo.internship.service.InternshipService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@WebMvcTest(InternshipController.class)
class InternshipControllerTest {

    @Autowired
    private MockMvc mockMvc;  // Simulates HTTP requests

    @MockitoBean
    private InternshipService mockInternshipService;  // Fake service

    @Test
    void getAllInternships_shouldReturnListOfInternships() throws Exception {
        // ARRANGE: Set up test data
        Internship testInternship1 = new Internship("Java Developer", "Tech Corp",
                "Build apps", "Amsterdam");
        testInternship1.setId(1L);
        testInternship1.setPublished(true);

        Internship testInternship2 = new Internship("Data Analyst", "Data Inc",
                "Analyze data", "Rotterdam");
        testInternship2.setId(2L);
        testInternship2.setPublished(true);

        List<Internship> testInternships = Arrays.asList(testInternship1, testInternship2);

        // Tell mock service what to return
        when(mockInternshipService.getAllInternships()).thenReturn(testInternships);

        // ACT & ASSERT: Make request and verify response
        // mockMvc tiny fake insomnia built into the test
        // does not start Tomcat or send real network requests
        // it simulates an Http request into InternshipController in memory
        mockMvc.perform(get("/api/internships") // get("/api/internships") test equivalent of GET /api/internships in Insomnia.
                        .contentType(MediaType.APPLICATION_JSON)) // just like the header and specifying working with JSON
                // Spring auto-converts the returned Java list into JSON text here.
                // "$" is the root of that JSON response (not the Java variable name).
                .andExpect(status().isOk())  // 200 OK
                .andExpect(jsonPath("$[0].title").value("Java Developer"))
                .andExpect(jsonPath("$[0].company").value("Tech Corp"))
                .andExpect(jsonPath("$[1].title").value("Data Analyst"))
                .andExpect(jsonPath("$[1].company").value("Data Inc"))
                .andExpect(jsonPath("$.length()").value(2));  // 2 items
    }

    @Test
    void createInternship_shouldReturnCreatedInternship() throws Exception {
        // ARRANGE
        // Unused leftover variable from the starter code.
        // You could have converted this to JSON or tried passing it to when(...),
        // but when(...) would fail to match because Spring builds a brand-new Internship
        // object from the JSON body below — so any(Internship.class) is cleaner and safer.
        Internship inputInternship = new Internship("New Internship", "New Company",
                "Description", "Location");

        // Fake "after saving" object that pretends MySQL generated id=10
        // and the service set published=false.
        Internship savedInternship = new Internship("New Internship", "New Company",
                "Description", "Location");
        savedInternship.setId(10L);
        savedInternship.setPublished(false);

        // Tell the mock service: when createInternship is called with ANY Internship object,
        // hand back our fake savedInternship instead of touching a real database.
        when(mockInternshipService.createInternship(any(Internship.class)))
                .thenReturn(savedInternship);

        // ACT & ASSERT
        // Simulate a POST request in Insomnia with a JSON body (no "id" sent in, since DB creates it)
        mockMvc.perform(post("/api/internships")
                        .contentType(MediaType.APPLICATION_JSON)
                        // .content() is equivalent of picking POST in Insomnia and pasting JSON into the Body tab.
                        .content("""
                                {
                                  "title": "New Internship",
                                  "company": "New Company",
                                  "description": "Description",
                                  "location": "Location"
                                }
                                """))
                .andExpect(status().isOk())  // REST standard is 201 Created, but our controller returns 200 OK
                // Spring auto-converts savedInternship into a single JSON object { ... } here.
                // "$" is that whole JSON object (no [0] because it's one object, not a list).
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.title").value("New Internship"))
                .andExpect(jsonPath("$.published").value(false));
    }

    @Test
    void deleteInternship_shouldReturnNoContent() throws Exception {
        // ARRANGE
        Long id = 5L;
        // deleteInternship() is a void method (returns nothing), so we can't use when(...).thenReturn(...).
        // doNothing().when(...) is Mockito's syntax for stubbing a void method.
        doNothing().when(mockInternshipService).deleteInternship(id);

        // ACT & ASSERT
        // Plugs id (5) into {id} to simulate: DELETE /api/internships/5
        // No JSON body in or out, so we only check the 204 No Content status code.
        mockMvc.perform(delete("/api/internships/{id}", id))
                .andExpect(status().isNoContent());  // 204

        // Double-check that the controller actually told the mock service to delete id 5 (exactly once).
        verify(mockInternshipService, times(1)).deleteInternship(id);
    }
}