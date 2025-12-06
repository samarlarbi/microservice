package contracts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Should return a book by ID"
    request {
        method GET()
        url("/catalog/books/1")
    }
    response {
        status OK()
        headers {
            contentType(applicationJson())
        }
        body([
            id: 1,
            title: "Test Book",
            author: "Test Author",
            isbn: "1234567890",
            totalCopies: 5,
            availableCopies: 3,
            status: "AVAILABLE"
        ])
    }
}
