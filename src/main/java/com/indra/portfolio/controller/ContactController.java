package com.indra.portfolio.controller;

import com.indra.portfolio.dto.ApiResponse;
import com.indra.portfolio.dto.ContactRequestDTO;
import com.indra.portfolio.model.Contact;
import com.indra.portfolio.service.ContactService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contact")
@Tag(name = "Contact", description = "Contact form submission and admin inbox")
public class ContactController {

    private final ContactService contactService;

    public ContactController(ContactService contactService) {
        this.contactService = contactService;
    }

    @PostMapping
    @Operation(summary = "Submit the portfolio contact form")
    public ResponseEntity<ApiResponse<Contact>> submitContact(@Valid @RequestBody ContactRequestDTO dto) {
        Contact saved = contactService.saveContact(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Message sent successfully. Thank you for reaching out!", saved));
    }

    @GetMapping("/messages")
    @Operation(summary = "[Admin] Get all contact messages, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<List<Contact>>> getAllMessages() {
        List<Contact> contacts = contactService.getAllContacts();
        return ResponseEntity.ok(ApiResponse.success("Fetched successfully", contacts));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "[Admin] Mark a message as read, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable String id) {
        contactService.markAsRead(id);
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "[Admin] Delete a message, requires X-Admin-Key header")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(@PathVariable String id) {
        contactService.deleteContact(id);
        return ResponseEntity.ok(ApiResponse.success("Deleted successfully", null));
    }
}
