package com.example.booktracker.service;

import com.example.booktracker.entity.Book;
import com.example.booktracker.repository.BookRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookRepository repo;

    public BookServiceImpl(BookRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<Book> findAll() {
        return repo.findAll();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return repo.findById(id);
    }

    @Override
    public Book create(Book book) {
        book.setId(null);
        return repo.save(book);
    }

    @Override
    public Optional<Book> update(Long id, Book book) {
        return repo.findById(id).map(existing -> {
            existing.setTitle(book.getTitle());
            existing.setAuthor(book.getAuthor());
            existing.setPublishedDate(book.getPublishedDate());
            existing.setGenre(book.getGenre());
            return repo.save(existing);
        });
    }

    @Override
    public boolean delete(Long id) {
        return repo.findById(id).map(book -> {
            repo.delete(book);
            return true;
        }).orElse(false);
    }
}