package com.example.bibliotheque.repositories;

import com.example.bibliotheque.models.Administrator;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdministratorRepository extends JpaRepository<Administrator, Long> {
}

