package controlegastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.ValorInvalidoException;

public class Despesa extends Transacao {

    public Despesa(String nome, String descricao, BigDecimal valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        super(TipoTransacao.DESPESA, nome, descricao, valor, data, categoria);
    }

    public Despesa(int idExistente, String nome, String descricao, BigDecimal valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        super(idExistente, TipoTransacao.DESPESA, nome, descricao, valor, data, categoria);
    }

    public Despesa(String nome, String descricao, double valor,
                   LocalDate data, CategoriaTransacao categoria)
            throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
                   ValorInvalidoException {
        this(nome, descricao, BigDecimal.valueOf(valor), data, categoria);
    }

    @Override
    public BigDecimal efeitoNoSaldo() {
        return valor.negate();
    }

    @Override
    public TipoTransacao getTipo() {
        return TipoTransacao.DESPESA;
    }
}

