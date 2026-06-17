package br.com.gerenciamento.repository;

import br.com.gerenciamento.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventoRepository extends JpaRepository<Evento, Long> {
}