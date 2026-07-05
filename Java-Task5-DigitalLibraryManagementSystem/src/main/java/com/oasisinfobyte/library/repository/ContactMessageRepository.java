package com.oasisinfobyte.library.repository;

import com.oasisinfobyte.library.model.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
}
