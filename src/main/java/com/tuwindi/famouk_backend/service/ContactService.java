package com.tuwindi.famouk_backend.service;

import com.tuwindi.famouk_backend.entity.Contact;
import com.tuwindi.famouk_backend.repository.ContactRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ContactService {
    private final ContactRepository contactRepository;

    public boolean prendreContact (Contact contact) {
        Contact contact1 = contactRepository.save(contact);
        return true;
    }

    public Contact afficherContact(String id){
        Contact contact = contactRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Contact introuvable"));
        return contact;
    }

    public List<Contact> getAllContact () {
        List<Contact> contacts = contactRepository.findAll();
        return contacts;
    }

    public boolean SupprimerContact (String id) {
        Contact contact = contactRepository.findById(id).orElseThrow(()-> new EntityNotFoundException("Contact introuvable"));
        contactRepository.delete(contact);
        return true;
    }
}
