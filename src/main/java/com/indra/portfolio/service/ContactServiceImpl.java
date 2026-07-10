package com.indra.portfolio.service;

import com.indra.portfolio.dto.ContactRequestDTO;
import com.indra.portfolio.exception.ResourceNotFoundException;
import com.indra.portfolio.model.Contact;
import com.indra.portfolio.repository.ContactRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final EmailService emailService;

    public ContactServiceImpl(ContactRepository contactRepository, EmailService emailService) {
        this.contactRepository = contactRepository;
        this.emailService = emailService;
    }

    @Override
    public Contact saveContact(ContactRequestDTO dto) {
        Contact contact = new Contact();
        contact.setName(dto.getName());
        contact.setEmail(dto.getEmail());
        contact.setSubject(dto.getSubject());
        contact.setMessage(dto.getMessage());
        contact.setCreatedAt(LocalDateTime.now());
        contact.setRead(false);

        Contact saved = contactRepository.save(contact);

        // Email is best-effort; failure here must never fail the API call
        emailService.sendContactNotification(dto.getName(), dto.getEmail(), dto.getSubject(), dto.getMessage());

        return saved;
    }

    @Override
    public List<Contact> getAllContacts() {
        return contactRepository.findAll();
    }

    @Override
    public void markAsRead(String id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact message not found with id: " + id));
        contact.setRead(true);
        contactRepository.save(contact);
    }

    @Override
    public void deleteContact(String id) {
        if (!contactRepository.existsById(id)) {
            throw new ResourceNotFoundException("Contact message not found with id: " + id);
        }
        contactRepository.deleteById(id);
    }
}
