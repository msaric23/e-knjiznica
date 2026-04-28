package com.example.eknjiznica.service;

import com.example.eknjiznica.entity.Book;
import com.example.eknjiznica.exception.BookNotFoundException;
import com.example.eknjiznica.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    public List<Book> search(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
    }

    public Book findById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    public Book create(String title, String author, String description,
                       String isbn, Integer publishedYear, MultipartFile pdf) throws IOException {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setDescription(description);
        book.setIsbn(isbn);
        book.setPublishedYear(publishedYear);
        if (pdf != null && !pdf.isEmpty()) {
            book.setPdfFileName(pdf.getOriginalFilename());
            book.setPdfData(pdf.getBytes());
        }
        return bookRepository.save(book);
    }

    public Book update(Long id, String title, String author, String description,
                       String isbn, Integer publishedYear, MultipartFile pdf) throws IOException {
        Book book = findById(id);
        book.setTitle(title);
        book.setAuthor(author);
        book.setDescription(description);
        book.setIsbn(isbn);
        book.setPublishedYear(publishedYear);
        if (pdf != null && !pdf.isEmpty()) {
            book.setPdfFileName(pdf.getOriginalFilename());
            book.setPdfData(pdf.getBytes());
        }
        return bookRepository.save(book);
    }

    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }
}
