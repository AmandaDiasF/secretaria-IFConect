package ifsuldeminas.edu.br.documentos.service;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.NotificacaoResposta;
import ifsuldeminas.edu.br.documentos.domain.Notificacao;
import ifsuldeminas.edu.br.documentos.repository.NotificacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class NotificacaoService {
    private final NotificacaoRepository repository;
    private final Clock clock;

    public NotificacaoService(NotificacaoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /** Participa da transação de quem chama (abertura, análise, emissão). */
    @Transactional
    public void registrar(UUID usuarioId, String titulo, String categoria) {
        repository.save(new Notificacao(usuarioId, titulo, categoria, OffsetDateTime.now(clock)));
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResposta> listar(UUID usuarioId) {
        return repository.findTop50ByUsuarioIdOrderByCriadaEmDesc(usuarioId).stream()
                .map(NotificacaoResposta::de).toList();
    }

    @Transactional
    public int marcarTodasComoLidas(UUID usuarioId) {
        return repository.marcarTodasComoLidas(usuarioId);
    }
}
