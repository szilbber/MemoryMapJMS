package org.example.memorymapjms.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.memorymapjms.dto.BurialLocationDto;
import org.example.memorymapjms.dto.BurialLocationListDto;
import org.example.memorymapjms.service.BurialLocationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/burial-locations")
@RequiredArgsConstructor
public class BurialLocationRestController {

    private final BurialLocationService burialLocationService;

    @GetMapping
    public BurialLocationListDto getAll() {

        return new BurialLocationListDto(burialLocationService.findAll());
    }

    @GetMapping("/{id}")
    public BurialLocationDto getById(@PathVariable Long id) {
        return burialLocationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BurialLocationDto create(@Valid @RequestBody BurialLocationDto dto) {
        return burialLocationService.create(dto);
    }

    @PutMapping("/{id}")
    public BurialLocationDto update(@PathVariable Long id,
                                    @Valid @RequestBody BurialLocationDto dto) {
        return burialLocationService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        burialLocationService.delete(id);
    }
}