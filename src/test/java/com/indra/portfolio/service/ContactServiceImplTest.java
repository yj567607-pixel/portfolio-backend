package com.indra.portfolio.service;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.indra.portfolio.dto.ContactRequestDTO;
import com.indra.portfolio.exception.ResourceNotFoundException;
import com.indra.portfolio.model.Contact;
import com.indra.portfolio.repository.ContactRepository;

class ContactServiceImplTest {

    private ContactRepository contactRepository;
    private EmailService emailService;
    private ContactServiceImpl contactService;

    @BeforeEach
    void setUp() {
        contactRepository = mock(ContactRepository.class);
        emailService = mock(EmailService.class);
        contactService = new ContactServiceImpl(contactRepository, emailService);
    }

    @Test
    void saveContact_shouldPersistContactAndSendNotification() {
        ContactRequestDTO dto = new ContactRequestDTO();
        dto.setName("Ada");
        dto.setEmail("ada@example.com");
        dto.setSubject("Hello");
        dto.setMessage("Test message");

        Contact savedContact = new Contact();
        savedContact.setId("contact-1");
        when(contactRepository.save(any(Contact.class))).thenReturn(savedContact);

        Contact result = contactService.saveContact(dto);

        assertSame(savedContact, result);
        ArgumentCaptor<Contact> captor = ArgumentCaptor.forClass(Contact.class);
        verify(contactRepository).save(captor.capture());
        Contact persisted = captor.getValue();
        assertEquals("Ada", persisted.getName());
        assertEquals("ada@example.com", persisted.getEmail());
        assertEquals("Hello", persisted.getSubject());
        assertEquals("Test message", persisted.getMessage());
        assertNotNull(persisted.getCreatedAt());
        assertFalse(persisted.isRead());
        verify(emailService).sendContactNotification("Ada", "ada@example.com", "Hello", "Test message");
    }

    @Test
    void getAllContacts_shouldReturnAllContacts() {
        List<Contact> contacts = List.of(new Contact(), new Contact());
        when(contactRepository.findAll()).thenReturn(contacts);

        List<Contact> result = contactService.getAllContacts();

        assertSame(contacts, result);
        verify(contactRepository).findAll();
    }

    @Test
    void markAsRead_shouldMarkExistingContactAsRead() {
        Contact contact = new Contact();
        contact.setId("contact-1");
        contact.setRead(false);
        when(contactRepository.findById("contact-1")).thenReturn(Optional.of(contact));
        when(contactRepository.save(any(Contact.class))).thenAnswer(invocation -> invocation.getArgument(0));

        contactService.markAsRead("contact-1");

        assertTrue(contact.isRead());
        verify(contactRepository).save(contact);
    }

    @Test
    void markAsRead_shouldThrowWhenContactDoesNotExist() {
        when(contactRepository.findById("missing")).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> contactService.markAsRead("missing"));

        assertTrue(exception.getMessage().contains("missing"));
    }

    @Test
    void deleteContact_shouldDeleteWhenExists() {
        when(contactRepository.existsById("contact-1")).thenReturn(true);

        contactService.deleteContact("contact-1");

        verify(contactRepository).deleteById("contact-1");
    }

    @Test
    void deleteContact_shouldThrowWhenContactDoesNotExist() {
        when(contactRepository.existsById("contact-1")).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> contactService.deleteContact("contact-1"));

        assertTrue(exception.getMessage().contains("contact-1"));
        verify(contactRepository, never()).deleteById(anyString());
    }
}
