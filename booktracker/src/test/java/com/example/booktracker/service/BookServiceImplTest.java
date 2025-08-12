package com.example.booktracker.service;

import com.example.booktracker.entity.Book;
import com.example.booktracker.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book(1L, "Test Book", "Test Author", LocalDate.of(2023, 1, 1), "Fiction");
    }

    @Test
    void shouldFindAllBooks() {
        Book book1 = new Book(1L, "Book One", "Author One", LocalDate.of(2023, 1, 1), "Fiction");
        Book book2 = new Book(2L, "Book Two", "Author Two", LocalDate.of(2023, 2, 1), "Science");
        List<Book> books = Arrays.asList(book1, book2);

        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = bookService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(book1, book2);
        verify(bookRepository).findAll();
    }

    @Test
    void shouldFindBookById() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        Optional<Book> result = bookService.findById(1L);

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testBook);
        verify(bookRepository).findById(1L);
    }

    @Test
    void shouldReturnEmptyWhenBookNotFound() {
        when(bookRepository.findById(anyLong())).thenReturn(Optional.empty());

        Optional<Book> result = bookService.findById(999L);

        assertThat(result).isEmpty();
        verify(bookRepository).findById(999L);
    }

    @Test
    void shouldCreateBook() {
        Book newBook = new Book(null, "New Book", "New Author", LocalDate.of(2023, 1, 1), "Drama");
        Book savedBook = new Book(1L, "New Book", "New Author", LocalDate.of(2023, 1, 1), "Drama");

        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        Book result = bookService.create(newBook);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("New Book");

        verify(bookRepository).save(argThat(book -> book.getId() == null)); // Ensure ID is cleared
    }

    @Test
    void shouldUpdateExistingBook() {
        Book existingBook = new Book(1L, "Original Title", "Original Author", LocalDate.of(2023, 1, 1), "Fiction");
        Book updateData = new Book(null, "Updated Title", "Updated Author", LocalDate.of(2023, 2, 1), "Mystery");
        Book updatedBook = new Book(1L, "Updated Title", "Updated Author", LocalDate.of(2023, 2, 1), "Mystery");

        when(bookRepository.findById(1L)).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        Optional<Book> result = bookService.update(1L, updateData);

        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Updated Title");
        assertThat(result.get().getAuthor()).isEqualTo("Updated Author");
        assertThat(result.get().getGenre()).isEqualTo("Mystery");

        verify(bookRepository).findById(1L);
        verify(bookRepository).save(existingBook);
    }

    @Test
    void shouldReturnEmptyWhenUpdatingNonExistentBook() {
        Book updateData = new Book(null, "Updated Title", "Updated Author", LocalDate.of(2023, 2, 1), "Mystery");
        when(bookRepository.findById(anyLong())).thenReturn(Optional.empty());

        Optional<Book> result = bookService.update(999L, updateData);

        assertThat(result).isEmpty();
        verify(bookRepository).findById(999L);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void shouldDeleteExistingBook() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(testBook));

        boolean result = bookService.delete(1L);

        assertThat(result).isTrue();
        verify(bookRepository).findById(1L);
        verify(bookRepository).delete(testBook);
    }

    @Test
    void shouldReturnFalseWhenDeletingNonExistentBook() {
        when(bookRepository.findById(anyLong())).thenReturn(Optional.empty());

        boolean result = bookService.delete(999L);

        assertThat(result).isFalse();
        verify(bookRepository).findById(999L);
        verify(bookRepository, never()).delete(any());
    }
}