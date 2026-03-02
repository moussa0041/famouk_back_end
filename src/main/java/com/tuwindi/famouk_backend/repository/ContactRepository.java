package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact,String> {
}
