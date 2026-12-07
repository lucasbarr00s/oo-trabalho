package controlegastos.app;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;
import controlegastos.modelo.*;
import controlegastos.excecoes.*;

public class Main {
    private static final LocalDate DATA = LocalDate.of(2026, 10, 1);
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    @FunctionalInterface
    private interface Operacao {
        void executar() throws ControleGastosException;
    }

    private static BigDecimal valor(String valor) {
        return new BigDecimal(valor);
    }

    private static Receita receita(String nome, String descricao, String valor, CategoriaTransacao categoria) throws ControleGastosException {
        return new Receita(nome, descricao, valor(valor), DATA, categoria);
    }

    private static Despesa despesa(String nome, String descricao, String valor, CategoriaTransacao categoria) throws ControleGastosException {
        return new Despesa(nome, descricao, valor(valor), DATA, categoria);
    }

    private static void mostrarEstado(RegistroTransacoes conta) {
        System.out.println(conta.extrato());
    }

    private static boolean demonstrarErro(RegistroTransacoes conta, String caso,
            Class<? extends ControleGastosException> esperado, Operacao operacao) {
        BigDecimal saldoAntes = conta.consultarSaldo();
        List<String> estadoAntes = estado(conta);
        try {
            operacao.executar();
            System.out.println(caso + " FALHOU: nenhuma excecao foi lancada.");
            return false;
        } catch (ControleGastosException e) {
            boolean correto = esperado.isInstance(e)
                    && saldoAntes.compareTo(conta.consultarSaldo()) == 0
                    && estadoAntes.equals(estado(conta));
            System.out.println(caso + (correto ? " OK: " : " FALHOU: ") + e.getClass().getSimpleName() + " - " + e.getMessage());
            return correto;
        } catch (RuntimeException e) {
            System.out.println(caso + " FALHOU: " + e);
            return false;
        }
    }

    private static List<String> estado(RegistroTransacoes conta) {
        return conta.getTransacoes().stream().map(t -> t.getId() + "|" + t.getTipo()
                + "|" + t.getNome() + "|" + t.getDescricao() + "|" + t.getValor()
                + "|" + t.getData() + "|" + t.getCategoria()).toList();
    }

    private static boolean demonstrar() throws ControleGastosException {
        RegistroTransacoes conta = new Conta(new Titular("Maria Souza"));
        Receita salario = receita("Empresa Alfa Ltda.", "Salario", "3500.00", CategoriaTransacao.SALARIOS);
        Despesa luz = despesa("Companhia de Energia", "Conta de luz", "180.50", CategoriaTransacao.LUZ);
        Despesa mercado = despesa("Supermercado Bom Preço", "Compras", "650.00", CategoriaTransacao.ALIMENTACAO);
        Receita honorarios = receita("João Silva (cliente)", "Servico", "800.00", CategoriaTransacao.HONORARIOS);
        Despesa telefone = despesa("Operadora Conecta", "Telefone", "119.90", CategoriaTransacao.COMUNICACOES);

        System.out.println("=== 4.1 - Insercoes ===");
        conta.inserirTransacao(salario);
        conta.inserirTransacao(luz);
        conta.inserirTransacao(mercado);
        conta.inserirTransacao(honorarios);
        conta.inserirTransacao(telefone);
        mostrarEstado(conta);
        boolean saldoInsercoes = conta.consultarSaldo().compareTo(valor("3349.60")) == 0;

        System.out.println("\n=== 4.2 - Atualizacao e remocao ===");
        conta.atualizarTransacao(mercado.getId(), new Despesa(mercado.getId(), mercado.getNome(),
                mercado.getDescricao(), valor("700.00"), mercado.getData(), mercado.getCategoria()));
        boolean saldoAtualizacao = conta.consultarSaldo().compareTo(valor("3299.60")) == 0;
        System.out.println("Saldo apos atualizacao: " + MOEDA.format(conta.consultarSaldo()));
        conta.removerTransacao(honorarios.getId());
        mostrarEstado(conta);

        System.out.println("\n=== 4.3 - Excecoes ===");
        int aprovados = 0;
        if (demonstrarErro(conta, "E1", SaldoInsuficienteException.class, () -> conta.inserirTransacao(despesa("Concessionaria Veloz", "Transporte", "5000.00", CategoriaTransacao.TRANSPORTE)))) aprovados++;
        if (demonstrarErro(conta, "E2", ValorInvalidoException.class, () -> conta.inserirTransacao(despesa("Padaria Pao Quente", "Compra", "-50.00", CategoriaTransacao.ALIMENTACAO)))) aprovados++;
        if (demonstrarErro(conta, "E3", NomeInvalidoOuNuloException.class, () -> conta.inserirTransacao(despesa("", "Compra", "20.00", CategoriaTransacao.ALIMENTACAO)))) aprovados++;
        if (demonstrarErro(conta, "E4", CategoriaNaoDefinidaException.class, () -> conta.inserirTransacao(despesa("Farmacia Vida", "Remedio", "40.00", null)))) aprovados++;
        if (demonstrarErro(conta, "E5", CategoriaNaoDefinidaException.class, () -> conta.inserirTransacao(receita("Empresa", "Pagamento", "100.00", CategoriaTransacao.LUZ)))) aprovados++;
        if (demonstrarErro(conta, "E6", SaldoInsuficienteException.class, () -> conta.removerTransacao(salario.getId()))) aprovados++;
        if (demonstrarErro(conta, "E7", SaldoInsuficienteException.class, () -> conta.atualizarTransacao(luz.getId(), new Despesa(luz.getId(), luz.getNome(), luz.getDescricao(), valor("9000.00"), luz.getData(), luz.getCategoria())))) aprovados++;
        System.out.println("\n=== Extras - polimorfismo e extratos filtrados ===");
        System.out.println(conta.extrato(CategoriaTransacao.ALIMENTACAO));
        System.out.println(conta.extrato(DATA, DATA));
        Relatorio<Despesa> despesas = new Relatorio<>(conta.filtrarPorTipo(Despesa.class));
        System.out.println("Despesas: " + despesas.quantidade() + "; total: " + MOEDA.format(despesas.total()));
        System.out.println("Maior despesa: " + despesas.maior());
        // Coercao implicita int -> double, usando a sobrecarga do utilitario.
        System.out.println("Exemplo de formatacao: " + controlegastos.util.UtilFormatacao.moeda(100));
        System.out.println("\nExcecoes corretas: " + aprovados + "/7");
        mostrarEstado(conta);
        boolean saldoCorreto = conta.consultarSaldo().compareTo(valor("2499.60")) == 0;
        System.out.println("Conferencia final: " + (saldoCorreto ? "OK" : "FALHOU") + " (esperado R$ 2.499,60)");
        return saldoInsercoes && saldoAtualizacao && saldoCorreto && aprovados == 7;
    }

    public static void main(String[] args) {
        try {
            if (!demonstrar()) System.exit(1);
        } catch (ControleGastosException e) {
            System.err.println("Erro inesperado no roteiro de demonstracao: " + e.getMessage());
            System.exit(1);
        }
    }
}
