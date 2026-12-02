package ifsuldeminas.edu.br.documentos.service;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.DisciplinaEntrada;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.RegistroAcademicoEntrada;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.RegistroAcademicoResposta;
import ifsuldeminas.edu.br.documentos.domain.Disciplina;
import ifsuldeminas.edu.br.documentos.domain.NaoEncontradoException;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.RegraNegocioException;
import ifsuldeminas.edu.br.documentos.repository.RegistroAcademicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/** Cadastro dos dados acadêmicos oficiais (feito pela secretaria). */
@Service
public class RegistroAcademicoService {
    private final RegistroAcademicoRepository repository;
    private final Clock clock;

    public RegistroAcademicoService(RegistroAcademicoRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public RegistroAcademicoResposta obter(String cpf) {
        return repository.findById(normalizar(cpf))
                .map(RegistroAcademicoResposta::de)
                .orElseThrow(() -> new NaoEncontradoException("Registro acadêmico não encontrado para este CPF."));
    }

    /** Cria ou substitui o registro do CPF (inclusive a lista de disciplinas). */
    @Transactional
    public RegistroAcademicoResposta salvar(String cpf, RegistroAcademicoEntrada e) {
        String c = normalizar(cpf);
        RegistroAcademico registro = repository.findById(c).orElseGet(() -> new RegistroAcademico(c));
        List<Disciplina> disciplinas = e.disciplinas() == null ? List.of() : e.disciplinas().stream()
                .map(RegistroAcademicoService::paraDisciplina).toList();
        registro.atualizar(e.matricula().trim(), e.curso().trim(), e.periodo().trim(), e.turno().trim(),
                e.email() == null || e.email().isBlank() ? null : e.email().trim(),
                e.situacao(), e.ira(), e.chTotalPrevista(), e.chTotalCumprida(),
                disciplinas, OffsetDateTime.now(clock));
        return RegistroAcademicoResposta.de(repository.save(registro));
    }

    private static Disciplina paraDisciplina(DisciplinaEntrada d) {
        return new Disciplina(d.periodo().trim(), d.codigo(), d.nome().trim(), d.ch(), d.nota(),
                d.frequencia(), d.situacao().trim());
    }

    private static String normalizar(String cpf) {
        String digitos = cpf == null ? "" : cpf.replaceAll("\\D", "");
        if (digitos.length() != 11) {
            throw new RegraNegocioException("O CPF deve ter 11 dígitos.");
        }
        return digitos;
    }
}
