package controlegastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.ValorInvalidoException;

public class Receita extends Transacao {

    public Receita(String nome, String descricao, BigDecimal valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        super(TipoTransacao.RECEITA, nome, descricao, valor, data, categoria);
    }

    public Receita(int idExistente, String nome, String descricao, BigDecimal valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        super(idExistente, TipoTransacao.RECEITA, nome, descricao, valor, data, categoria);
    }

    public Receita(String nome, String descricao, double valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        this(nome, descricao, BigDecimal.valueOf(valor), data, categoria);
    }

    @Override
    public BigDecimal efeitoNoSaldo() {
        return valor;
    }

    @Override
    public TipoTransacao getTipo() {
        return TipoTransacao.RECEITA;
    }
}
