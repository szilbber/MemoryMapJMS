package org.example.memorymapjms.service;

import lombok.RequiredArgsConstructor;
import org.example.memorymapjms.dto.BurialLocationDto;
import org.example.memorymapjms.entity.BurialLocation;
import org.example.memorymapjms.entity.ChangeOperation;
import org.example.memorymapjms.entity.Person;
import org.example.memorymapjms.repository.BurialLocationRepository;
import org.example.memorymapjms.repository.PersonRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BurialLocationService {

    private final BurialLocationRepository locationRepository;
    private final PersonRepository personRepository;
    private final ChangeNotifier changeNotifier;

    @Transactional(readOnly = true)
    public List<BurialLocationDto> findAll() {
        return locationRepository.findAllWithPerson().stream()
                .map(BurialLocationDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BurialLocationDto findById(Long id) {
        return BurialLocationDto.from(getEntity(id));
    }

    @Transactional
    public BurialLocationDto create(BurialLocationDto dto) {
        Set<Person> persons = getPersons(dto.personIds());
        checkPersonsAvailable(persons, null);
        BurialLocation location = new BurialLocation();
        dto.applyTo(location);
        locationRepository.save(location);
        for (Person person : persons) {
            person.setBurialLocation(location);
            location.getPersons().add(person);
        }

        BurialLocationDto result = BurialLocationDto.from(location);
        changeNotifier.notifyChange(ChangeOperation.CREATE, "BurialLocation", result.id(), result);
        return result;
    }

    @Transactional
    public BurialLocationDto update(Long id, BurialLocationDto dto) {
        BurialLocation location = getEntity(id);
        Set<Person> newPersons = getPersons(dto.personIds());
        checkPersonsAvailable(newPersons, location);
        dto.applyTo(location);

        // Отвязываем людей, которых больше нет в новом списке
        for (Person person : new HashSet<>(location.getPersons())) {
            if (!newPersons.contains(person)) {
                person.setBurialLocation(null);
                location.getPersons().remove(person);
            }
        }

        // Привязываем новых людей
        for (Person person : newPersons) {
            if (!location.getPersons().contains(person)) {
                person.setBurialLocation(location);
                location.getPersons().add(person);
            }
        }

        BurialLocationDto result = BurialLocationDto.from(location);
        changeNotifier.notifyChange(ChangeOperation.UPDATE, "BurialLocation", id, result);
        return result;
    }

    @Transactional
    public void delete(Long id) {
        BurialLocation location = getEntity(id);
        BurialLocationDto snapshot = BurialLocationDto.from(location);
        for (Person person : new HashSet<>(location.getPersons())) {
            person.setBurialLocation(null);
            location.getPersons().remove(person);
        }
        locationRepository.delete(location);
        changeNotifier.notifyChange(ChangeOperation.DELETE, "BurialLocation", id, snapshot);
    }

    private BurialLocation getEntity(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Место захоронения не найдено"));
    }

    private Set<Person> getPersons(List<Long> personIds) {
        if (personIds == null || personIds.isEmpty()) {
            return  new HashSet<>();
        }
        Set<Long> ids = new HashSet<>(personIds);
        List<Person> persons = personRepository.findAllById(ids);
        if (persons.size() != ids.size()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Один или несколько человек не найдены");
        }
        return new HashSet<>(persons);
    }

    private void checkPersonsAvailable(
            Set<Person> persons,
            BurialLocation targetLocation
    ) {
        for (Person person : persons) {
            BurialLocation currentLocation = person.getBurialLocation();

            if (currentLocation != null && (targetLocation == null
                    || !currentLocation.getId().equals(targetLocation.getId()))) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Человек " + person.getLastName() + " " + person.getFirstName() + " уже привязан к другому месту захоронения"
                );
            }
        }
    }
}