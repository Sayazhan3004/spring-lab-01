package kz.iitu.springlab.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(ReviewController.class)
@WithMockUser(roles = {"USER", "ADMIN"})
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReviewService service;

    @Test
    void existingReviewReturns200() throws Exception {

        when(service.byId(1L))
                .thenReturn(new Review(
                        1L, "Reader1", "Good book", 5));

        mockMvc.perform(get("/api/reviews/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reader")
                        .value("Reader1"))
                .andExpect(jsonPath("$.rating").value(5));

        System.out.println("GET EXISTING REVIEW: 200 OK");
    }

    @Test
    void missingReviewReturns404() throws Exception {

        when(service.byId(99L))
                .thenThrow(
                        new ReviewNotFoundException(99L));

        mockMvc.perform(get("/api/reviews/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").exists());

        System.out.println("GET MISSING REVIEW: 404 NOT FOUND");
    }

    @Test
    void invalidReviewReturns400() throws Exception {

        String body = """
                {
                    "bookId": 1,
                    "reader": "",
                    "comment": "",
                    "rating": 9
                }
                """;

        mockMvc.perform(
                        post("/api/reviews")
                                .with(csrf())
                                .contentType(
                                        MediaType.APPLICATION_JSON)
                                .content(body))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);

        System.out.println("INVALID REVIEW: 400 BAD REQUEST");
    }
}