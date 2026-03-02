package com.tuwindi.famouk_backend.controller;

import com.tuwindi.famouk_backend.entity.Contact;
import com.tuwindi.famouk_backend.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/contact")
public class ContactController {
    private final ContactService contactService;

    @PostMapping
    public ResponseEntity<Boolean> bookContact(@RequestBody Contact contact){
        return ResponseEntity.status(HttpStatus.CREATED).body(contactService.prendreContact(contact));
    }

    @GetMapping
    public ResponseEntity<List<Contact>> getAllContact(){
        return ResponseEntity.ok(contactService.getAllContact());
    }

    @GetMapping("{id}")
    public ResponseEntity<Contact> getContact(@PathVariable String id){
        return ResponseEntity.ok(contactService.afficherContact(id));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Boolean> delete(@PathVariable String id){
        return ResponseEntity.ok(contactService.SupprimerContact(id));
    }
}
