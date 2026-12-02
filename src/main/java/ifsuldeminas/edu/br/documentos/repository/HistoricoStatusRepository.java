package ifsuldeminas.edu.br.documentos.repository;

import ifsuldeminas.edu.br.documentos.domain.HistoricoStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoStatusRepository extends JpaRepository<HistoricoStatus, Long> {
    List<HistoricoStatus> findBySolicitacaoIdOrderByEmAsc(Long solicitacaoId);
}
