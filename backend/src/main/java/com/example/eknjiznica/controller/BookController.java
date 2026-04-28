package com.example.eknjiznica.controller;

import com.example.eknjiznica.entity.Book;
import com.example.eknjiznica.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Validated
@Tag(name = "Books", description = "E-knjižnica book management API")
public class BookController {

    private final BookService bookService;

    @Operation(summary = "Get all books", description = "Returns a list of all books without PDF binary data")
    @GetMapping
    public List<BookResponse> getAllBooks() {
        return bookService.findAll().stream()
                .map(BookResponse::from)
                .toList();
    }

    @Operation(summary = "Search books", description = "Search books by title or author")
    @GetMapping("/search")
    public List<BookResponse> searchBooks(@RequestParam String query) {
        return bookService.search(query).stream()
                .map(BookResponse::from)
                .toList();
    }

    @Operation(summary = "Get book by ID")
    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return BookResponse.from(bookService.findById(id));
    }

    @Operation(summary = "Create a new book", description = "Upload book metadata and optionally a PDF file")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookResponse createBook(
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String author,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Integer publishedYear,
            @RequestParam(required = false) MultipartFile pdf) throws IOException {
        if (pdf != null && !pdf.isEmpty()
                && !"application/pdf".equals(pdf.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
        Book book = bookService.create(title, author, description, isbn, publishedYear, pdf);
        return BookResponse.from(book);
    }

    @Operation(summary = "Update a book", description = "Update book metadata and optionally replace the PDF file")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BookResponse updateBook(
            @PathVariable Long id,
            @RequestParam @NotBlank String title,
            @RequestParam @NotBlank String author,
            @RequestParam(required = false) String description,
            @RequestParam(required = false) String isbn,
            @RequestParam(required = false) Integer publishedYear,
            @RequestParam(required = false) MultipartFile pdf) throws IOException {
        if (pdf != null && !pdf.isEmpty()
                && !"application/pdf".equals(pdf.getContentType())) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }
        Book book = bookService.update(id, title, author, description, isbn, publishedYear, pdf);
        return BookResponse.from(book);
    }

    @Operation(summary = "Download PDF", description = "Download the PDF file for a specific book")
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        Book book = bookService.findById(id);
        if (book.getPdfData() == null) {
            return ResponseEntity.notFound().build();
        }
        String safeName = book.getPdfFileName().replaceAll("[^a-zA-Z0-9.\\-_ ]", "");
        if (safeName.isBlank()) {
            safeName = "download.pdf";
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + safeName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(book.getPdfData());
    }

    @Operation(summary = "Delete a book", description = "Delete a book and its PDF file")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * DTO that excludes pdfData from list/detail responses.
     */
    record BookResponse(Long id, String title, String author, String description,
                        String isbn, Integer publishedYear, String pdfFileName, boolean hasPdf) {
        static BookResponse from(Book book) {
            return new BookResponse(
                    book.getId(), book.getTitle(), book.getAuthor(), book.getDescription(),
                    book.getIsbn(), book.getPublishedYear(), book.getPdfFileName(),
                    book.getPdfFileName() != null);
        }
    }
}
