package com.example.bookrating.service;

import com.example.bookrating.dto.GutendexBook;
import com.example.bookrating.dto.GutendexResponse;
import com.example.bookrating.exception.BookNotFoundException;
import com.example.bookrating.exception.ExternalApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GutendexClientTest {

    private MockRestServiceServer mockServer;
    private GutendexClient gutendexClient;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        gutendexClient = new GutendexClient(restTemplate);
    }

    @Test
    void search_returnsBooks_whenGutendexRespondsSuccessfully() {
        mockServer.expect(requestTo(org.hamcrest.Matchers.containsString("search=frankenstein")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"count":1,"next":null,"previous":null,"results":[
                            {"id":84,"title":"Frankenstein","authors":[],"languages":["en"],"download_count":94000}
                        ]}
                        """, MediaType.APPLICATION_JSON));

        GutendexResponse response = gutendexClient.search("frankenstein", 1);

        assertThat(response.getCount()).isEqualTo(1);
        assertThat(response.getResults()).hasSize(1);
        assertThat(response.getResults().get(0).getTitle()).isEqualTo("Frankenstein");
        mockServer.verify();
    }

    @Test
    void search_encodesSpacesInTitle() {
        mockServer.expect(requestTo(org.hamcrest.Matchers.containsString("search=pride%20and%20prejudice")))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"count":0,"next":null,"previous":null,"results":[]}
                        """, MediaType.APPLICATION_JSON));

        gutendexClient.search("pride and prejudice", 1);

        mockServer.verify();
    }

    @Test
    void search_includesPageParameter() {
        mockServer.expect(requestTo(org.hamcrest.Matchers.allOf(
                        org.hamcrest.Matchers.containsString("search=shakespeare"),
                        org.hamcrest.Matchers.containsString("page=2"))))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"count":0,"next":null,"previous":null,"results":[]}
                        """, MediaType.APPLICATION_JSON));

        gutendexClient.search("shakespeare", 2);

        mockServer.verify();
    }

    @Test
    void search_throwsExternalApiException_whenGutendexReturnsServerError() {
        mockServer.expect(requestTo(org.hamcrest.Matchers.containsString("/books")))
                .andRespond(withServerError());

        assertThatThrownBy(() -> gutendexClient.search("frankenstein", 1))
                .isInstanceOf(ExternalApiException.class);

        mockServer.verify();
    }

    @Test
    void getBookById_returnsBook_whenFound() {
        mockServer.expect(requestTo("https://gutendex.com/books/84"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"id":84,"title":"Frankenstein","authors":[],"languages":["en"],"download_count":94000}
                        """, MediaType.APPLICATION_JSON));

        GutendexBook book = gutendexClient.getBookById(84);

        assertThat(book.getId()).isEqualTo(84);
        assertThat(book.getTitle()).isEqualTo("Frankenstein");
        mockServer.verify();
    }

    @Test
    void getBookById_throwsBookNotFoundException_whenGutendexReturns404() {
        mockServer.expect(requestTo("https://gutendex.com/books/9999"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> gutendexClient.getBookById(9999))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessageContaining("9999");

        mockServer.verify();
    }

    @Test
    void getBookById_throwsExternalApiException_whenGutendexReturnsServerError() {
        mockServer.expect(requestTo("https://gutendex.com/books/84"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withServerError());

        assertThatThrownBy(() -> gutendexClient.getBookById(84))
                .isInstanceOf(ExternalApiException.class);

        mockServer.verify();
    }
}
