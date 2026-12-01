package org.example.memorymapjms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.memorymapjms.dto.PersonDto;
import org.example.memorymapjms.dto.PersonListDto;
import org.example.memorymapjms.service.PersonService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonRestController {

    private final PersonService personService;

    @GetMapping
    public PersonListDto getAll() {

        return new PersonListDto(personService.findAll());
    }

    @GetMapping("/{id}")
    public PersonDto getById(@PathVariable Long id) {
        return personService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonDto create(@Valid @RequestBody PersonDto dto) {
        return personService.create(dto);
    }

    @PutMapping("/{id}")
    public PersonDto update(@PathVariable Long id, @Valid @RequestBody PersonDto dto) {
        return personService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        personService.delete(id);
    }
}