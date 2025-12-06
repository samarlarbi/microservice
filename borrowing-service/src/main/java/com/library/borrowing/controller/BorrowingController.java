package com.library.borrowing.controller;

import com.library.borrowing.dto.BorrowingDTO;
import com.library.borrowing.dto.BorrowingRequest;
import com.library.borrowing.service.BorrowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/borrowing")
public class BorrowingController {

    @Autowired
    private BorrowingService borrowingService;

    @PostMapping("/borrow")
    public ResponseEntity<BorrowingDTO> borrowBook(@RequestBody BorrowingRequest request) {
        return ResponseEntity.ok(borrowingService.borrowBook(request));
    }

    @PostMapping("/return/{id}")
    public ResponseEntity<BorrowingDTO> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(borrowingService.returnBook(id));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<BorrowingDTO>> getBorrowingsByUser(@PathVariable String username) {
        return ResponseEntity.ok(borrowingService.getBorrowingsByUser(username));
    }

    @GetMapping("/all")
    public ResponseEntity<List<BorrowingDTO>> getAllBorrowings() {
        return ResponseEntity.ok(borrowingService.getAllBorrowings());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BorrowingDTO> getBorrowingById(@PathVariable Long id) {
        return ResponseEntity.ok(borrowingService.getBorrowingById(id));
    }
}
