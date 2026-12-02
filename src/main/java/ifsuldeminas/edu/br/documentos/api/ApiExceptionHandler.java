package ifsuldeminas.edu.br.documentos.api;

import ifsuldeminas.edu.br.documentos.domain.LimiteExcedidoException;
import ifsuldeminas.edu.br.documentos.domain.NaoEncontradoException;
import ifsuldeminas.edu.br.documentos.domain.RegraNegocioException;
import ifsuldeminas.edu.br.documentos.domain.TransicaoInvalidaException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/** Erros no mesmo formato do ifsistem-auth: {"status": 400, "erro": "mensagem"}. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(NaoEncontradoException.class)
    ResponseEntity<Map<String, Object>> naoEncontrado(NaoEncontradoException e) {
        return erro(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(TransicaoInvalidaException.class)
    ResponseEntity<Map<String, Object>> transicaoInvalida(TransicaoInvalidaException e) {
        return erro(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    ResponseEntity<Map<String, Object>> regraNegocio(RegraNegocioException e) {
        return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(LimiteExcedidoException.class)
    ResponseEntity<Map<String, Object>> limite(LimiteExcedidoException e) {
        return erro(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    ResponseEntity<Map<String, Object>> semPermissao(AccessDeniedException e) {
        return erro(HttpStatus.FORBIDDEN, "Seu perfil não tem acesso a esta ação.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<Map<String, Object>> invalido(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(f -> f.getDefaultMessage())
                .orElse("Dados inválidos.");
        return erro(HttpStatus.BAD_REQUEST, mensagem);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Map<String, Object>> corpoInvalido(Exception e) {
        return erro(HttpStatus.BAD_REQUEST, "Requisição inválida. Confira os campos enviados.");
    }

    @ExceptionHandler({ObjectOptimisticLockingFailureException.class, DataIntegrityViolationException.class})
    ResponseEntity<Map<String, Object>> conflito(Exception e) {
        return erro(HttpStatus.CONFLICT, "O pedido foi alterado por outra pessoa. Atualize a tela e tente de novo.");
    }

    private static ResponseEntity<Map<String, Object>> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "erro", mensagem));
    }
}
