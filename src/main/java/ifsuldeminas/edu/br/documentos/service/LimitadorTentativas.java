package ifsuldeminas.edu.br.documentos.service;

import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/** Limita tentativas por chave (IP) numa janela de 1 minuto. Em memória: vale por instância. */
@Component
public class LimitadorTentativas {
    private static final int MAXIMO = 10;
    private static final long JANELA_MS = 60_000;
    private static final int LIMITE_PARA_LIMPEZA = 5_000;

    private final Clock clock;
    private final ConcurrentHashMap<String, Deque<Long>> acessos = new ConcurrentHashMap<>();

    public LimitadorTentativas(Clock clock) {
        this.clock = clock;
    }

    /** Devolve true se a tentativa é permitida (e a registra). */
    public boolean permitir(String chave) {
        long agora = clock.millis();
        if (acessos.size() > LIMITE_PARA_LIMPEZA) {
            limpar(agora);
        }
        Deque<Long> fila = acessos.computeIfAbsent(chave, k -> new ArrayDeque<>());
        synchronized (fila) {
            while (!fila.isEmpty() && agora - fila.peekFirst() > JANELA_MS) {
                fila.pollFirst();
            }
            if (fila.size() >= MAXIMO) {
                return false;
            }
            fila.addLast(agora);
            return true;
        }
    }

    private void limpar(long agora) {
        acessos.entrySet().removeIf(e -> {
            synchronized (e.getValue()) {
                Long ultimo = e.getValue().peekLast();
                return ultimo == null || agora - ultimo > JANELA_MS;
            }
        });
    }
}
