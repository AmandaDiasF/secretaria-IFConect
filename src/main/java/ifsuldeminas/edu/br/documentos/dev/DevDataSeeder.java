package ifsuldeminas.edu.br.documentos.dev;

import ifsuldeminas.edu.br.documentos.domain.Disciplina;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.SituacaoAluno;
import ifsuldeminas.edu.br.documentos.repository.RegistroAcademicoRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;

/** SOMENTE perfil "dev": cadastra dois alunos fictícios para testar o fluxo. */
@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {
    private final RegistroAcademicoRepository registros;
    private final Clock clock;

    public DevDataSeeder(RegistroAcademicoRepository registros, Clock clock) {
        this.registros = registros;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (registros.count() > 0) return;
        List<Disciplina> grade = List.of(
                new Disciplina("1º", "SIN101", "Algoritmos e Programação", new BigDecimal("80.0"), new BigDecimal("8.5"), 95, "Aprovado"),
                new Disciplina("1º", "SIN102", "Matemática Discreta", new BigDecimal("60.0"), new BigDecimal("7.0"), 90, "Aprovado"),
                new Disciplina("2º", "SIN201", "Estruturas de Dados", new BigDecimal("80.0"), new BigDecimal("9.0"), 98, "Aprovado"),
                new Disciplina("2º", "SIN202", "Banco de Dados I", new BigDecimal("60.0"), new BigDecimal("8.2"), 92, "Aprovado"),
                new Disciplina("3º", "SIN301", "Engenharia de Software", new BigDecimal("60.0"), new BigDecimal("8.8"), 96, "Aprovado"));
        OffsetDateTime agora = OffsetDateTime.now(clock);

        RegistroAcademico mariana = new RegistroAcademico("11111111111");
        mariana.atualizar("20241940088", "Bacharelado em Sistemas de Informação", "6º período", "Matutino",
                "mariana.demo@ifsuldeminas.edu.br", SituacaoAluno.CURSANDO, new BigDecimal("8.38"), 3025, 1840, grade, agora);
        registros.save(mariana);

        RegistroAcademico lucas = new RegistroAcademico("33333333333");
        lucas.atualizar("20201940012", "Bacharelado em Sistemas de Informação", "Concluído", "Noturno",
                "lucas.demo@ifsuldeminas.edu.br", SituacaoAluno.CONCLUIDO, new BigDecimal("8.10"), 3025, 3025, grade, agora);
        registros.save(lucas);
    }
}
