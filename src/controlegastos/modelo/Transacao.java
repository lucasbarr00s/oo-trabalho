package controlegastos.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.ValorInvalidoException;
import controlegastos.util.UtilFormatacao;
import controlegastos.validacao.ValidadorTransacao;

public abstract class Transacao {
    private static int proximoId = 1;

    private final int id;

    protected String nome;
    protected String descricao;
    protected BigDecimal valor;
    protected LocalDate data;
    protected CategoriaTransacao categoria;

    protected Transacao(
            TipoTransacao tipo,
            String nome,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            CategoriaTransacao categoria
    ) throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
             ValorInvalidoException {

        ValidadorTransacao.validar(tipo, nome, descricao, valor, categoria);
        this.id = proximoId++;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
    }

    protected Transacao(
            int idExistente,
            TipoTransacao tipo,
            String nome,
            String descricao,
            BigDecimal valor,
            LocalDate data,
            CategoriaTransacao categoria
    ) throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException,
             ValorInvalidoException {

        ValidadorTransacao.validar(tipo, nome, descricao, valor, categoria);
        this.id = idExistente;
        this.nome = nome;
        this.descricao = descricao;
        this.valor = valor;
        this.data = data;
        this.categoria = categoria;
    }

    public abstract BigDecimal efeitoNoSaldo();

    public abstract TipoTransacao getTipo();

    public String linhaDeExtrato() {
        return String.format("%3d  %-8s %-26s %-16s %14s",
                id, getTipo(), nome, categoria,
                UtilFormatacao.comSinal(efeitoNoSaldo()));
    }

    @Override
    public String toString() {
        return "#" + id + " " + getTipo() + " " + nome;
    }

    public String getNome() { return nome; }

    public String getDescricao() { return descricao; }

    public BigDecimal getValor() { return valor; }

    public CategoriaTransacao getCategoria() { return categoria; }

    public LocalDate getData() { return data; }

    public int getId() { return id; }
}