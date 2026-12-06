package com.example.back.repository;

import com.example.back.model.profissional.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProfissionalRepository extends JpaRepository<Profissional, Long> {

    boolean existsByRegistroProfissionalIgnoreCase(String registroProfissional);

    boolean existsByRegistroProfissionalIgnoreCaseAndIdNot(String registroProfissional, Long id);

}