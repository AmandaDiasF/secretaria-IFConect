package ifsuldeminas.edu.br.documentos.repository;

import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.Prioridade;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SolicitacaoRepository extends JpaRepository<Solicitacao, Long> {
    Optional<Solicitacao> findByProtocolo(String protocolo);

    Optional<Solicitacao> findByCodigoAutenticacao(String codigoAutenticacao);

    boolean existsByCodigoAutenticacao(String codigoAutenticacao);

    List<Solicitacao> findBySolicitanteIdOrderByCriadoEmDesc(UUID solicitanteId);

    Page<Solicitacao> findByStatusIn(Collection<StatusSolicitacao> status, Pageable pageable);

    long countByStatusIn(Collection<StatusSolicitacao> status);

    long countByStatusInAndPrioridade(Collection<StatusSolicitacao> status, Prioridade prioridade);

    long countByStatusInAndPrazoBefore(Collection<StatusSolicitacao> status, LocalDate data);

    long countByModoAndStatus(ModoEmissao modo, StatusSolicitacao status);

    List<Solicitacao> findTop200ByModoAndStatusOrderByEmitidoEmDesc(ModoEmissao modo, StatusSolicitacao status);

    @Query("select s.tipo, count(s) from Solicitacao s group by s.tipo")
    List<Object[]> contarPorTipo();
}
