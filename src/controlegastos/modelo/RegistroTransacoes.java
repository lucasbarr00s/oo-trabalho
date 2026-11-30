package controlegastos.modelo;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;

public interface RegistroTransacoes {
    void inserirTransacao(Transacao transacao);
    void atualizarTransacao(int id, Transacao transacao);
    void removerTransacao(int id);
    BigDecimal consultarSaldo();
    List<Transacao> getTransacoes();
    String extrato();
    String extrato(CategoriaTransacao categoria);
    String extrato(LocalDate inicio, LocalDate fim);

    <T extends Transacao> List<T> filtrarPorTipo(Class<T> tipo);
}
