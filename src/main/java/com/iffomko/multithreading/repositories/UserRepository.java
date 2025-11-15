package com.iffomko.multithreading.repositories;

import com.iffomko.multithreading.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    long count();
}
