package com.indra.portfolio.service;

import com.indra.portfolio.dto.ContactRequestDTO;
import com.indra.portfolio.model.Contact;

import java.util.List;

public interface ContactService {
    Contact saveContact(ContactRequestDTO dto);
    List<Contact> getAllContacts();
    void markAsRead(String id);
    void deleteContact(String id);
}
