package ifsuldeminas.edu.br.documentos.api;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

import ifsuldeminas.edu.br.documentos.domain.Disciplina;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.SituacaoAluno;
import ifsuldeminas.edu.br.documentos.repository.RegistroAcademicoRepository;

@SpringBootTest
@ActiveProfiles("test")
class SolicitacaoApiTest {
    private static final String CPF_ALUNO = "11111111111";

    @Autowired
    WebApplicationContext contexto;
    @Autowired
    RegistroAcademicoRepository registros;

    MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        RegistroAcademico r = new RegistroAcademico(CPF_ALUNO);
        r.atualizar("20241940088", "Sistemas de Informação", "6º período", "Matutino", "m@ifsuldeminas.edu.br",
                SituacaoAluno.CURSANDO, new BigDecimal("8.38"), 3025, 1840,
                List.of(new Disciplina("1º", "SIN101", "Algoritmos", new BigDecimal("80.0"),
                        new BigDecimal("8.5"), 95, "Aprovado")), OffsetDateTime.now());
        registros.save(r);
    }

    private static RequestPostProcessor usuario(String cpf, String nome, String perfil) {
        UUID sub = UUID.nameUUIDFromBytes(("teste-" + cpf).getBytes());
        return jwt().jwt(j -> j.subject(sub.toString()).claim("cpf", cpf).claim("nome", nome).claim("perfil", perfil))
                .authorities(new SimpleGrantedAuthority("ROLE_" + perfil));
    }

    private RequestPostProcessor aluno() { return usuario(CPF_ALUNO, "Mariana Souza Mendes", "ALUNO"); }
    private RequestPostProcessor secretaria() { return usuario("22222222222", "Secretaria Campus", "SERVIDOR"); }
    private RequestPostProcessor administrador() { return usuario("44444444444", "Admin Campus", "ADMINISTRADOR"); }

    private String pedir(String tipo, String finalidade, String obs) throws Exception {
        String corpo = "{\"tipo\":\"" + tipo + "\",\"finalidade\":\"" + finalidade + "\",\"observacoes\":\"" + obs + "\"}";
        return mvc.perform(post("/solicitacoes").with(aluno()).contentType(MediaType.APPLICATION_JSON).content(corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
    }

    @Test
    void semTokenRetorna401EmJson() throws Exception {
        mvc.perform(get("/solicitacoes/minhas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void healthEPublico() throws Exception {
        mvc.perform(get("/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void servidorNaoPodeSolicitarDocumento() throws Exception {
        mvc.perform(post("/solicitacoes").with(secretaria()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"DECLARACAO_MATRICULA\",\"finalidade\":\"USO_PESSOAL\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void alunoNaoAcessaAtendimento() throws Exception {
        mvc.perform(get("/atendimento/fila").with(aluno())).andExpect(status().isForbidden());
    }

    @Test
    void administradorTemPermissoesDeServidor() throws Exception {
        mvc.perform(get("/atendimento/fila").with(administrador()))
                .andExpect(status().isOk());
        mvc.perform(get("/atendimento/indicadores").with(administrador()))
                .andExpect(status().isOk());
    }

    @Test
    void preflightCorsOrigemVercelAceito() throws Exception {
        mvc.perform(options("/solicitacoes/minhas")
                        .header("Origin", "https://frontend-documentos-academicos-ifco.vercel.app")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin",
                        "https://frontend-documentos-academicos-ifco.vercel.app"));
    }

    @Test
    void alunoSemRegistroAcademicoEAutoCadastrado() throws Exception {
        mvc.perform(post("/solicitacoes").with(usuario("99999999999", "Sem Registro", "ALUNO"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"tipo\":\"DECLARACAO_MATRICULA\",\"finalidade\":\"USO_PESSOAL\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    void corpoInvalidoRetorna400() throws Exception {
        mvc.perform(post("/solicitacoes").with(aluno()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void documentoImediatoSaiProntoEPodeSerValidadoPublicamente() throws Exception {
        String resposta = pedir("DECLARACAO_MATRICULA", "USO_PESSOAL", "");
        String protocolo = JsonPath.read(resposta, "$.protocolo");
        org.junit.jupiter.api.Assertions.assertTrue(protocolo.matches("DOC-\\d{4}-\\d{4}"));
        org.junit.jupiter.api.Assertions.assertEquals("FINALIZADA", JsonPath.<String>read(resposta, "$.status"));

        String documento = mvc.perform(get("/solicitacoes/" + protocolo + "/documento").with(aluno()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titular.matricula").value("20241940088"))
                .andExpect(jsonPath("$.titular.cpf").value("111.111.111-11"))
                .andReturn().getResponse().getContentAsString();
        String codigo = JsonPath.read(documento, "$.codigoAutenticacao");

        mvc.perform(get("/public/validar/" + codigo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.titular").value("Mariana S. M."))
                .andExpect(jsonPath("$.matricula").value("********088"));
    }

    @Test
    void codigoInexistenteNaoValida() throws Exception {
        mvc.perform(get("/public/validar/ABCD-2345-EFGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(false));
    }

    @Test
    void outroAlunoNaoVeOPedidoDeterceiros() throws Exception {
        String protocolo = JsonPath.read(pedir("DECLARACAO_MATRICULA", "USO_PESSOAL", ""), "$.protocolo");
        mvc.perform(get("/solicitacoes/" + protocolo).with(usuario("33333333333", "Outro Aluno", "ALUNO")))
                .andExpect(status().isNotFound());
    }

    @Test
    void fluxoManualPassaPelaSecretaria() throws Exception {
        String resposta = pedir("DECLARACAO_ESTAGIO", "EMPRESA_ESTAGIO_TRABALHO", "urgente");
        String protocolo = JsonPath.read(resposta, "$.protocolo");
        org.junit.jupiter.api.Assertions.assertEquals("AGUARDANDO_VALIDACAO", JsonPath.<String>read(resposta, "$.status"));
        org.junit.jupiter.api.Assertions.assertEquals("ALTA", JsonPath.<String>read(resposta, "$.prioridade"));

        mvc.perform(get("/solicitacoes/" + protocolo + "/documento").with(aluno()))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(post("/atendimento/" + protocolo + "/emitir").with(secretaria()))
                .andExpect(status().isConflict());

        mvc.perform(post("/atendimento/" + protocolo + "/iniciar-analise").with(secretaria()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("EM_ANALISE"));
        mvc.perform(post("/atendimento/" + protocolo + "/pedir-correcao").with(secretaria())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motivo\":\"Anexe o comprovante\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CORRECAO_SOLICITADA"));
        mvc.perform(post("/atendimento/" + protocolo + "/iniciar-analise").with(secretaria()))
                .andExpect(status().isOk());
        mvc.perform(post("/atendimento/" + protocolo + "/emitir").with(secretaria()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("FINALIZADA"));

        mvc.perform(get("/solicitacoes/" + protocolo + "/documento").with(aluno()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tipo").value("DECLARACAO_ESTAGIO"));
        mvc.perform(get("/notificacoes").with(aluno()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").exists());
        mvc.perform(get("/atendimento/indicadores").with(secretaria()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.naFila").exists());
    }
}