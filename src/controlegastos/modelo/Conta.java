package controlegastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import controlegastos.util.UtilFormatacao;  
import controlegastos.excecoes.SaldoInsuficienteException;
import controlegastos.excecoes.TransacaoNaoEncontradaException;

public class Conta implements RegistroTransacoes {
    private Titular titular;
    private List<Transacao> transacoes;
    private BigDecimal saldo;

    public Conta(Titular titular) {
        this.titular = titular;
        this.transacoes = new ArrayList<>();
        this.saldo = BigDecimal.ZERO;
    }

    @Override
    public List<Transacao> getTransacoes() {
        List<Transacao> copia = new ArrayList<>(transacoes);
        return copia;
    }

    public Titular getTitular() {
        return titular;
    }

    @Override
    public BigDecimal consultarSaldo() {
        return saldo;
    }

    private int buscarIndice(int id) {
        for (int i = 0; i < transacoes.size(); i++) {
            if (transacoes.get(i).getId() == id) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void inserirTransacao(Transacao transacao) throws SaldoInsuficienteException {  
        if (transacao == null) {
            throw new IllegalArgumentException("A transacao nao pode ser nula.");
        }
        if (buscarIndice(transacao.getId()) >= 0) {
            throw new IllegalArgumentException(
                    "Ja existe uma transacao com id " + transacao.getId() + " nessa conta.");
        }
        BigDecimal novoSaldo = saldo.add(transacao.efeitoNoSaldo());
        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException(this.consultarSaldo(), transacao.getValor());  
        }
        transacoes.add(transacao);
        this.saldo = novoSaldo;
    }

    @Override
    public void atualizarTransacao(int id, Transacao transacao) throws TransacaoNaoEncontradaException, SaldoInsuficienteException {  
        if (transacao == null) {
            throw new IllegalArgumentException("A transacao nao pode ser nula.");
        }
        int indice = buscarIndice(id);
        if (indice < 0) {
            throw new TransacaoNaoEncontradaException(id);  
        }
        if (transacao.getId() != id) {
            throw new IllegalArgumentException("A transacao atualizada deve manter o id " + id + ", crie com o construtor que recebe idExistente.");
        }
        Transacao antiga = transacoes.get(indice);
        BigDecimal novoSaldo = saldo
                .subtract(antiga.efeitoNoSaldo())
                .add(transacao.efeitoNoSaldo());
        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException(this.consultarSaldo(), transacao.getValor());  
        }
        transacoes.set(indice, transacao);
        this.saldo = novoSaldo;
    }

    @Override
    public void removerTransacao(int id) throws TransacaoNaoEncontradaException, SaldoInsuficienteException {  
        int indice = buscarIndice(id);
        if (indice < 0) {
            throw new TransacaoNaoEncontradaException(id);
        }
        Transacao removida = transacoes.get(indice);
        BigDecimal novoSaldo = saldo.subtract(removida.efeitoNoSaldo());
        if (novoSaldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new SaldoInsuficienteException(this.consultarSaldo(), removida.getValor());  
        }
        transacoes.remove(indice);
        this.saldo = novoSaldo;
    }

    @Override
    public String extrato() {
        return montarExtrato(t -> true, "completo");
    }

    @Override
    public String extrato(CategoriaTransacao categoria) {
        return montarExtrato(t -> t.getCategoria() == categoria,
                "categoria " + categoria);
    }

    @Override
    public String extrato(LocalDate inicio, LocalDate fim) {
        return montarExtrato(
                t -> !t.getData().isBefore(inicio) && !t.getData().isAfter(fim),
                inicio + " a " + fim);
    }

    private String montarExtrato(Predicate<Transacao> filtro, String titulo) {
        StringBuilder sb = new StringBuilder();
        sb.append("==================== EXTRATO (").append(titulo).append(") - ")
          .append(titular.getNome()).append(" ====================\n");

        BigDecimal acumulado = BigDecimal.ZERO;
        for (Transacao t : transacoes) {
            acumulado = acumulado.add(t.efeitoNoSaldo());
            if (filtro.test(t)) {
                sb.append(t.linhaDeExtrato())
                  .append(String.format(" %14s", UtilFormatacao.moeda(acumulado)))
                  .append('\n');
            }
        }
        sb.append("---------------------------------------------------------------\n");
        sb.append("SALDO FINAL: R$ ").append(UtilFormatacao.moeda(saldo));
        return sb.toString();
    }

    @Override
    public <T extends Transacao> List<T> filtrarPorTipo(Class<T> tipo) {
        List<T> resultado = new ArrayList<>();
        for (Transacao t : transacoes) {
            if (tipo.isInstance(t)) {
                resultado.add(tipo.cast(t));
            }
        }
        return resultado;
    }
}