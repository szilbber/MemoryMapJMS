package org.example.memorymapjms.service;

import lombok.RequiredArgsConstructor;
import org.example.memorymapjms.dto.PersonDto;
import org.example.memorymapjms.entity.ChangeOperation;
import org.example.memorymapjms.entity.Person;
import org.example.memorymapjms.repository.PersonRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PersonService {

    private final PersonRepository personRepository;
    private final ChangeNotifier changeNotifier;

    @Transactional(readOnly = true)
    public List<PersonDto> findAll() {
        return personRepository.findAll(Sort.by("id")).stream()
                .map(PersonDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public PersonDto findById(Long id) {
        return PersonDto.from(getEntity(id));
    }

    @Transactional
    public PersonDto create(PersonDto dto) {
        Person person = new Person();
        dto.applyTo(person);
        PersonDto result = PersonDto.from(personRepository.save(person));
        changeNotifier.notifyChange(ChangeOperation.CREATE, "Person", result.id(), result);
        return result;
    }

    @Transactional
    public PersonDto update(Long id, PersonDto dto) {
        Person person = getEntity(id);
        dto.applyTo(person);
        PersonDto result = PersonDto.from(personRepository.save(person));
        changeNotifier.notifyChange(ChangeOperation.UPDATE, "Person", result.id(), result);
        return result;
    }

    @Transactional
    public void delete(Long id) {
        Person person = getEntity(id);
        PersonDto snapshot = PersonDto.from(person);
        personRepository.delete(person);
        changeNotifier.notifyChange(ChangeOperation.DELETE, "Person", id, snapshot);
    }

    private Person getEntity(Long id) {
        return personRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Человек не найден"));
    }
}