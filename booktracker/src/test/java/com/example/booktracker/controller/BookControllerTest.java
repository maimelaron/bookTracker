package com.example.booktracker.controller;

import com.example.booktracker.entity.Book;
import com.example.booktracker.repository.BookRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class BookControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        bookRepository.deleteAll();
    }

    @Test
    void shouldGetAllBooks() throws Exception {
        Book book1 = new Book(null, "Book One", "Author One", LocalDate.of(2023, 1, 1), "Fiction");
        Book book2 = new Book(null, "Book Two", "Author Two", LocalDate.of(2023, 2, 1), "Science");
        bookRepository.save(book1);
        bookRepository.save(book2);

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Book One")))
                .andExpect(jsonPath("$[1].title", is("Book Two")));
    }

    @Test
    void shouldGetBookById() throws Exception {
        Book book = new Book(null, "Test Book", "Test Author", LocalDate.of(2023, 1, 1), "Fiction");
        Book saved = bookRepository.save(book);

        mockMvc.perform(get("/api/books/{id}", saved.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title", is("Test Book")))
                .andExpect(jsonPath("$.author", is("Test Author")))
                .andExpect(jsonPath("$.genre", is("Fiction")));
    }

    @Test
    void shouldReturnNotFoundForNonExistentBook() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldCreateNewBook() throws Exception {
        Book newBook = new Book(null, "New Book", "New Author", LocalDate.of(2023, 1, 1), "Drama");
        String bookJson = objectMapper.writeValueAsString(newBook);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.title", is("New Book")))
                .andExpect(jsonPath("$.author", is("New Author")))
                .andExpect(jsonPath("$.genre", is("Drama")));
    }

    @Test
    void shouldUpdateExistingBook() throws Exception {
        Book book = new Book(null, "Original Title", "Original Author", LocalDate.of(2023, 1, 1), "Fiction");
        Book saved = bookRepository.save(book);

        Book updatedBook = new Book(null, "Updated Title", "Updated Author", LocalDate.of(2023, 2, 1), "Mystery");
        String bookJson = objectMapper.writeValueAsString(updatedBook);

        mockMvc.perform(put("/api/books/{id}", saved.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title", is("Updated Title")))
                .andExpect(jsonPath("$.author", is("Updated Author")))
                .andExpect(jsonPath("$.genre", is("Mystery")));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonExistentBook() throws Exception {
        Book book = new Book(null, "Test Book", "Test Author", LocalDate.of(2023, 1, 1), "Fiction");
        String bookJson = objectMapper.writeValueAsString(book);

        mockMvc.perform(put("/api/books/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookJson))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteExistingBook() throws Exception {
        Book book = new Book(null, "Book to Delete", "Author", LocalDate.of(2023, 1, 1), "Fiction");
        Book saved = bookRepository.save(book);

        mockMvc.perform(delete("/api/books/{id}", saved.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/{id}", saved.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistentBook() throws Exception {
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound());
    }
}