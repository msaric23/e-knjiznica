package com.example.eknjiznica.controller;

import com.example.eknjiznica.entity.Book;
import com.example.eknjiznica.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BookRepository bookRepository;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
    }

    @Test
    void getAllBooks_empty() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void getAllBooks_returnsList() throws Exception {
        saveBook("Knjiga 1", "Autor 1");
        saveBook("Knjiga 2", "Autor 2");

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Knjiga 1")))
                .andExpect(jsonPath("$[1].title", is("Knjiga 2")));
    }

    @Test
    void getBook_found() throws Exception {
        Book book = saveBook("Test", "Autor");

        mockMvc.perform(get("/api/books/{id}", book.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Test")))
                .andExpect(jsonPath("$.author", is("Autor")));
    }

    @Test
    void getBook_notFound() throws Exception {
        mockMvc.perform(get("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createBook_withoutPdf() throws Exception {
        mockMvc.perform(multipart("/api/books")
                        .param("title", "Nova knjiga")
                        .param("author", "Novi autor")
                        .param("description", "Opis")
                        .param("isbn", "978-953-0-12345-6")
                        .param("publishedYear", "2020"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Nova knjiga")))
                .andExpect(jsonPath("$.hasPdf", is(false)));

        assertEquals(1, bookRepository.count());
    }

    @Test
    void createBook_withPdf() throws Exception {
        MockMultipartFile pdf = new MockMultipartFile(
                "pdf", "knjiga.pdf", "application/pdf", "%PDF-1.4 test".getBytes());

        mockMvc.perform(multipart("/api/books")
                        .file(pdf)
                        .param("title", "S PDF-om")
                        .param("author", "Autor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasPdf", is(true)))
                .andExpect(jsonPath("$.pdfFileName", is("knjiga.pdf")));
    }

    @Test
    void createBook_blankTitle_returns400() throws Exception {
        mockMvc.perform(multipart("/api/books")
                        .param("title", "  ")
                        .param("author", "Autor"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBook_blankAuthor_returns400() throws Exception {
        mockMvc.perform(multipart("/api/books")
                        .param("title", "Naslov")
                        .param("author", ""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createBook_nonPdfFile_returns400() throws Exception {
        MockMultipartFile exe = new MockMultipartFile(
                "pdf", "virus.exe", "application/octet-stream", "bad content".getBytes());

        mockMvc.perform(multipart("/api/books")
                        .file(exe)
                        .param("title", "Test")
                        .param("author", "Autor"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void downloadPdf_found() throws Exception {
        Book book = saveBookWithPdf("Test", "Autor", "test.pdf", "%PDF-1.4 content".getBytes());

        mockMvc.perform(get("/api/books/{id}/pdf", book.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"test.pdf\""))
                .andExpect(content().bytes("%PDF-1.4 content".getBytes()));
    }

    @Test
    void downloadPdf_noPdf_returns404() throws Exception {
        Book book = saveBook("Bez PDF-a", "Autor");

        mockMvc.perform(get("/api/books/{id}/pdf", book.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void downloadPdf_bookNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/books/999/pdf"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteBook_success() throws Exception {
        Book book = saveBook("Za brisanje", "Autor");

        mockMvc.perform(delete("/api/books/{id}", book.getId()))
                .andExpect(status().isNoContent());

        assertTrue(bookRepository.findById(book.getId()).isEmpty());
    }

    @Test
    void deleteBook_notFound() throws Exception {
        mockMvc.perform(delete("/api/books/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateBook_success() throws Exception {
        Book book = saveBook("Stari naslov", "Stari autor");

        mockMvc.perform(multipart("/api/books/{id}", book.getId())
                        .with(request -> { request.setMethod("PUT"); return request; })
                        .param("title", "Novi naslov")
                        .param("author", "Novi autor")
                        .param("description", "Novi opis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Novi naslov")))
                .andExpect(jsonPath("$.author", is("Novi autor")))
                .andExpect(jsonPath("$.description", is("Novi opis")));
    }

    @Test
    void updateBook_withNewPdf() throws Exception {
        Book book = saveBookWithPdf("Test", "Autor", "old.pdf", "old".getBytes());
        MockMultipartFile newPdf = new MockMultipartFile(
                "pdf", "new.pdf", "application/pdf", "new content".getBytes());

        mockMvc.perform(multipart("/api/books/{id}", book.getId())
                        .file(newPdf)
                        .with(request -> { request.setMethod("PUT"); return request; })
                        .param("title", "Test")
                        .param("author", "Autor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pdfFileName", is("new.pdf")));
    }

    @Test
    void updateBook_notFound() throws Exception {
        mockMvc.perform(multipart("/api/books/999")
                        .with(request -> { request.setMethod("PUT"); return request; })
                        .param("title", "Test")
                        .param("author", "Autor"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllBooks_doesNotExposePdfData() throws Exception {
        saveBookWithPdf("Test", "Autor", "file.pdf", "data".getBytes());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].pdfData").doesNotExist())
                .andExpect(jsonPath("$[0].hasPdf", is(true)));
    }

    @Test
    void searchBooks_byTitle() throws Exception {
        saveBook("Na Drini ćuprija", "Ivo Andrić");
        saveBook("Prosjaci i sinovi", "Ivan Raos");

        mockMvc.perform(get("/api/books/search").param("query", "drini"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Na Drini ćuprija")));
    }

    @Test
    void searchBooks_byAuthor() throws Exception {
        saveBook("Knjiga 1", "Miroslav Krleža");
        saveBook("Knjiga 2", "Ivo Andrić");

        mockMvc.perform(get("/api/books/search").param("query", "krleža"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].author", is("Miroslav Krleža")));
    }

    @Test
    void searchBooks_noResults() throws Exception {
        saveBook("Test", "Autor");

        mockMvc.perform(get("/api/books/search").param("query", "shakespeare"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void searchBooks_caseInsensitive() throws Exception {
        saveBook("Na Drini ćuprija", "Ivo Andrić");

        mockMvc.perform(get("/api/books/search").param("query", "DRINI"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    private Book saveBook(String title, String author) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        return bookRepository.save(book);
    }

    private Book saveBookWithPdf(String title, String author, String fileName, byte[] data) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPdfFileName(fileName);
        book.setPdfData(data);
        return bookRepository.save(book);
    }
}
