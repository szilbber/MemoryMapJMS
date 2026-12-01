package org.example.memorymapjms.repository;

import org.example.memorymapjms.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PersonRepository extends JpaRepository<Person, Long> {}