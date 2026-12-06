
package com.example.back.repository;

import com.example.back.enums.StatusInternacao;
import com.example.back.model.internacao.Internacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InternacaoRepository extends JpaRepository<Internacao, Long> {

    boolean existsByPaciente_IdAndStatus(Long pacienteId, StatusInternacao status);

    boolean existsByPaciente_Id(Long pacienteId);

    boolean existsByProfissionalResponsavel_Id(Long profissionalId);

    boolean existsByQuarto_Id(Long quartoId);
}
