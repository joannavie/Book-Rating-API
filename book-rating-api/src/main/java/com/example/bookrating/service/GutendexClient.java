package com.example.bookrating.service;

import com.example.bookrating.dto.GutendexBook;
import com.example.bookrating.dto.GutendexResponse;
import com.example.bookrating.exception.BookNotFoundException;
import com.example.bookrating.exception.ExternalApiException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class GutendexClient {

    private static final String BASE_URL = "https://gutendex.com/books";

    private final RestTemplate restTemplate;

    public GutendexClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public GutendexResponse search(String title) {
        try {
            URI uri = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                    .queryParam("search", "{title}")
                    .buildAndExpand(title)
                    .toUri();
            GutendexResponse response = restTemplate.getForObject(uri, GutendexResponse.class);
            if (response == null) {
                throw new ExternalApiException("Empty response from Gutendex API");
            }
            return response;
        } catch (HttpStatusCodeException ex) {
            throw new ExternalApiException("Gutendex API returned an error: " + ex.getStatusCode());
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to reach Gutendex API");
        }
    }

    public GutendexBook getBookById(Integer id) {
        try {
            String url = BASE_URL + "/" + id;
            GutendexBook book = restTemplate.getForObject(url, GutendexBook.class);
            if (book == null || book.getId() == null) {
                throw new BookNotFoundException("Book not found with id " + id);
            }
            return book;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new BookNotFoundException("Book not found with id " + id);
        } catch (HttpStatusCodeException ex) {
            throw new ExternalApiException("Gutendex API returned an error: " + ex.getStatusCode());
        } catch (RestClientException ex) {
            throw new ExternalApiException("Failed to reach Gutendex API");
        }
    }
}
