package com.devsuperior.bds02.services;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsuperior.bds02.dto.CityDTO;
import com.devsuperior.bds02.entities.City;
import com.devsuperior.bds02.repositories.CityRepository;
import com.devsuperior.bds02.repositories.EventRepository;
import com.devsuperior.bds02.services.exceptions.DatabaseException;
import com.devsuperior.bds02.services.exceptions.ResourceNotFoundException;

@Service
public class CityService {

    private final CityRepository cityRepository;
    private final EventRepository eventRepository;

    public CityService(
            CityRepository cityRepository,
            EventRepository eventRepository) {

        this.cityRepository = cityRepository;
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<CityDTO> findAll() {

        List<City> cities = cityRepository.findAll(
                Sort.by(Sort.Direction.ASC, "name")
        );

        return cities.stream()
                .map(CityDTO::new)
                .toList();
    }

    @Transactional
    public CityDTO insert(CityDTO dto) {

        City entity = new City();

        entity.setName(dto.getName());

        entity = cityRepository.save(entity);

        return new CityDTO(entity);
    }

    @Transactional
    public void delete(Long id) {

        if (!cityRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Cidade não encontrada. ID: " + id
            );
        }

        if (eventRepository.existsByCityId(id)) {
            throw new DatabaseException(
                    "A cidade possui eventos associados"
            );
        }

        try {
            cityRepository.deleteById(id);
            cityRepository.flush();
        }
        catch (DataIntegrityViolationException e) {
            throw new DatabaseException(
                    "Violação de integridade referencial"
            );
        }
    }
}