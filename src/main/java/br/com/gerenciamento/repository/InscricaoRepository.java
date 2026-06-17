package br.com.gerenciamento.repository;

import br.com.gerenciamento.model.Inscricao;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.gerenciamento.model.Usuario;
import java.util.List;

public interface InscricaoRepository extends JpaRepository<Inscricao, Long> {
    List<Inscricao> findByUsuario(Usuario usuario);
    List<Inscricao> findByEventoId(Long id);
}