package com.library.catalog.controller;

import com.library.catalog.dto.BookDTO;
import com.library.catalog.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/catalog")
public class BookController {

    @Autowired
    private BookService bookService;

    @GetMapping("/books")
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/books/isbn/{isbn}")
    public ResponseEntity<BookDTO> getBookByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(bookService.getBookByIsbn(isbn));
    }

    @GetMapping("/books/search/title")
    public ResponseEntity<List<BookDTO>> searchByTitle(@RequestParam String title) {
        return ResponseEntity.ok(bookService.searchBooksByTitle(title));
    }

    @GetMapping("/books/search/author")
    public ResponseEntity<List<BookDTO>> searchByAuthor(@RequestParam String author) {
        return ResponseEntity.ok(bookService.searchBooksByAuthor(author));
    }

    @PostMapping("/books")
    public ResponseEntity<BookDTO> createBook(@RequestBody BookDTO bookDTO) {
        return ResponseEntity.ok(bookService.createBook(bookDTO));
    }

    @GetMapping("/books/{id}/available")
    public ResponseEntity<Boolean> isBookAvailable(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.isBookAvailable(id));
    }

    @PostMapping("/books/{id}/decrement")
    public ResponseEntity<Void> decrementAvailableCopies(@PathVariable Long id) {
        bookService.decrementAvailableCopies(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/books/{id}/increment")
    public ResponseEntity<Void> incrementAvailableCopies(@PathVariable Long id) {
        bookService.incrementAvailableCopies(id);
        return ResponseEntity.ok().build();
    }
}
