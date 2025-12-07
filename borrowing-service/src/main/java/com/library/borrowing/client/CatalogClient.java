package com.library.borrowing.client;

import com.library.borrowing.dto.BookDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @GetMapping("/books/{id}")
    BookDTO getBookById(@PathVariable Long id);

    @GetMapping("/books/{id}/available")
    Boolean isBookAvailable(@PathVariable Long id);

    @PostMapping("/books/{id}/decrement")
    void decrementAvailableCopies(@PathVariable Long id);

    @PostMapping("/books/{id}/increment")
    void incrementAvailableCopies(@PathVariable Long id);
}
