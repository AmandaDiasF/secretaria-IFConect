package ifsuldeminas.edu.br.documentos.service;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.ValidacaoResposta;
import ifsuldeminas.edu.br.documentos.domain.LimiteExcedidoException;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import ifsuldeminas.edu.br.documentos.factory.CodigoAutenticacao;
import ifsuldeminas.edu.br.documentos.factory.Mascaras;
import ifsuldeminas.edu.br.documentos.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Confere um código/QR Code sem login. Mostra o mínimo (nome e matrícula mascarados). */
@Service
public class ValidacaoPublicaService {
    private final SolicitacaoRepository solicitacoes;
    private final LimitadorTentativas limitador;

    public ValidacaoPublicaService(SolicitacaoRepository solicitacoes, LimitadorTentativas limitador) {
        this.solicitacoes = solicitacoes;
        this.limitador = limitador;
    }

    @Transactional(readOnly = true)
    public ValidacaoResposta validar(String codigoDigitado, String origem) {
        if (!limitador.permitir(origem)) {
            throw new LimiteExcedidoException("Muitas tentativas seguidas. Aguarde um minuto e tente de novo.");
        }
        String codigo = CodigoAutenticacao.normalizar(codigoDigitado);
        if (codigo == null) {
            return ValidacaoResposta.invalido();
        }
        return solicitacoes.findByCodigoAutenticacao(codigo)
                .filter(s -> s.getStatus() == StatusSolicitacao.FINALIZADA)
                .map(s -> new ValidacaoResposta(true, s.getTipo().nome(),
                        Mascaras.nome(s.getSolicitanteNome()), Mascaras.matricula(s.getMatricula()),
                        s.getEmitidoEm().toLocalDate(), s.getProtocolo()))
                .orElseGet(ValidacaoResposta::invalido);
    }
}
