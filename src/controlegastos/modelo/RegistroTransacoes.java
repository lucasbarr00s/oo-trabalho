package controlegastos.modelo;

import java.math.BigDecimal;
import java.util.List;
import java.time.LocalDate;
import controlegastos.excecoes.SaldoInsuficienteException;
import controlegastos.excecoes.TransacaoNaoEncontradaException;  

public interface RegistroTransacoes {
    void inserirTransacao(Transacao transacao) throws SaldoInsuficienteException;  
    void atualizarTransacao(int id, Transacao transacao) throws TransacaoNaoEncontradaException, SaldoInsuficienteException;  
    void removerTransacao(int id) throws TransacaoNaoEncontradaException, SaldoInsuficienteException;  
    BigDecimal consultarSaldo();
    List<Transacao> getTransacoes();
    String extrato();
    String extrato(CategoriaTransacao categoria);
    String extrato(LocalDate inicio, LocalDate fim);

    <T extends Transacao> List<T> filtrarPorTipo(Class<T> tipo);
}
