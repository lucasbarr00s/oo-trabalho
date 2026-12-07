package controlegastos.testes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import controlegastos.modelo.*;
import controlegastos.excecoes.*;
import static controlegastos.testes.Verificador.conferir;

// Testes independentes, sem JUnit ou outras bibliotecas externas.
public class TesteIntegracao {
    private static final LocalDate DATA = LocalDate.of(2026, 10, 1);
    private static int aprovados;
    private static int falhos;

    @FunctionalInterface
    private interface Caso { void executar() throws ControleGastosException; }

    private static BigDecimal valor(String v) { return new BigDecimal(v); }
    private static Receita receita(String nome, String descricao, String v, CategoriaTransacao c) throws ControleGastosException {
        return new Receita(nome, descricao, valor(v), DATA, c);
    }
    private static Despesa despesa(String nome, String descricao, String v, CategoriaTransacao c) throws ControleGastosException {
        return new Despesa(nome, descricao, valor(v), DATA, c);
    }
    private static Conta conta() { return new Conta(new Titular("Maria Souza")); }
    private static void saldo(Conta conta, String esperado) {
        conferir(conta.consultarSaldo().compareTo(valor(esperado)) == 0,
                "Saldo esperado: " + esperado + "; obtido: " + conta.consultarSaldo());
    }
    private static void teste(String nome, Caso caso) {
        try {
            caso.executar();
            aprovados++;
            System.out.println("OK    " + nome);
        } catch (ControleGastosException | RuntimeException | AssertionError e) {
            falhos++;
            System.out.println("FALHA " + nome + ": " + e);
        }
    }
    private static List<String> estado(Conta c) {
        List<String> resultado = new ArrayList<>();
        resultado.add(c.consultarSaldo().stripTrailingZeros().toPlainString());
        for (Transacao t : c.getTransacoes()) {
            resultado.add(t.getClass().getName() + "|" + t.getId() + "|" + t.getNome() + "|" + t.getDescricao()
                    + "|" + t.getValor() + "|" + t.getData() + "|" + t.getCategoria());
        }
        return resultado;
    }
    private static void esperarErro(Conta c, Class<? extends ControleGastosException> tipo, Caso caso) throws ControleGastosException {
        List<String> antes = estado(c);
        ControleGastosException capturada = null;
        try { caso.executar(); } catch (ControleGastosException e) { capturada = e; }
        conferir(antes.equals(estado(c)), "Operacao recusada alterou o estado da conta");
        conferir(capturada != null, "Excecao nao lancada: " + tipo.getSimpleName());
        conferir(tipo.isInstance(capturada), "Excecao esperada: " + tipo.getSimpleName() + "; obtida: " + capturada.getClass().getSimpleName());
        conferir(capturada.getMessage() != null && !capturada.getMessage().isBlank(), "Mensagem de excecao vazia");
    }
    private static class Cenario {
        Conta c = conta();
        Receita salario;
        Despesa luz;
        Despesa mercado;
        Receita honorarios;
        Despesa telefone;
        Cenario() throws ControleGastosException {
            salario = receita("Empresa Alfa Ltda.", "Salario", "3500.00", CategoriaTransacao.SALARIOS);
            luz = despesa("Companhia de Energia", "Luz", "180.50", CategoriaTransacao.LUZ);
            mercado = despesa("Supermercado Bom Preco", "Compras", "650.00", CategoriaTransacao.ALIMENTACAO);
            honorarios = receita("Joao Silva", "Servico", "800.00", CategoriaTransacao.HONORARIOS);
            telefone = despesa("Operadora Conecta", "Telefone", "119.90", CategoriaTransacao.COMUNICACOES);
            c.inserirTransacao(salario); saldo(c, "3500.00");
            c.inserirTransacao(luz); saldo(c, "3319.50");
            c.inserirTransacao(mercado); saldo(c, "2669.50");
            c.inserirTransacao(honorarios); saldo(c, "3469.50");
            c.inserirTransacao(telefone); saldo(c, "3349.60");
        }
        void atualizar() throws ControleGastosException {
            c.atualizarTransacao(mercado.getId(), new Despesa(mercado.getId(), mercado.getNome(), mercado.getDescricao(), valor("700.00"), DATA, mercado.getCategoria()));
            saldo(c, "3299.60");
        }
        void finalizar() throws ControleGastosException {
            atualizar(); c.removerTransacao(honorarios.getId()); saldo(c, "2499.60");
        }
    }
    public static void main(String[] args) {
        teste("Conta nova", () -> { Conta c = conta(); saldo(c, "0"); conferir(c.getTransacoes().isEmpty(), "Lista nao vazia"); });
        teste("4.1 - Cinco insercoes e saldos intermediarios", () -> { Cenario s = new Cenario(); conferir(s.c.getTransacoes().size() == 5, "Quantidade incorreta"); });
        teste("4.2 - Atualizacao preserva ID e posicao", () -> { Cenario s = new Cenario(); s.atualizar(); Transacao t = s.c.getTransacoes().get(2); conferir(t.getId() == s.mercado.getId() && t.getValor().compareTo(valor("700")) == 0, "Atualizacao incorreta"); });
        teste("4.2 - Remocao preserva ordem e saldo", () -> { Cenario s = new Cenario(); s.finalizar(); conferir(s.c.getTransacoes().stream().map(Transacao::getId).toList().equals(List.of(s.salario.getId(), s.luz.getId(), s.mercado.getId(), s.telefone.getId())), "IDs ou ordem incorretos"); });
        teste("E1 - Saldo insuficiente", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, SaldoInsuficienteException.class, () -> s.c.inserirTransacao(despesa("Concessionaria", "Transporte", "5000", CategoriaTransacao.TRANSPORTE))); });
        teste("E2 - Valor negativo", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, ValorInvalidoException.class, () -> s.c.inserirTransacao(despesa("Padaria", "Compra", "-50", CategoriaTransacao.ALIMENTACAO))); });
        teste("E3 - Nome vazio", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, NomeInvalidoOuNuloException.class, () -> s.c.inserirTransacao(despesa("", "Compra", "20", CategoriaTransacao.ALIMENTACAO))); });
        teste("E4 - Categoria nula", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, CategoriaNaoDefinidaException.class, () -> s.c.inserirTransacao(despesa("Farmacia", "Remedio", "40", null))); });
        teste("E5 - Categoria incompativel", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, CategoriaNaoDefinidaException.class, () -> s.c.inserirTransacao(receita("Empresa", "Pagamento", "100", CategoriaTransacao.LUZ))); });
        teste("E6 - Remocao recusada", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, SaldoInsuficienteException.class, () -> s.c.removerTransacao(s.salario.getId())); });
        teste("E7 - Atualizacao recusada", () -> { Cenario s = new Cenario(); s.finalizar(); esperarErro(s.c, SaldoInsuficienteException.class, () -> s.c.atualizarTransacao(s.luz.getId(), new Despesa(s.luz.getId(), s.luz.getNome(), s.luz.getDescricao(), valor("9000"), DATA, s.luz.getCategoria()))); });
        teste("Valor zero", () -> { Conta c = conta(); esperarErro(c, ValorInvalidoException.class, () -> c.inserirTransacao(receita("Empresa", "Salario", "0", CategoriaTransacao.SALARIOS))); });
        teste("Descricao com espacos", () -> { Conta c = conta(); esperarErro(c, NomeInvalidoOuNuloException.class, () -> c.inserirTransacao(receita("Empresa", "   ", "100", CategoriaTransacao.SALARIOS))); });
        teste("Ordem: nome antes de categoria e valor", () -> { Conta c = conta(); esperarErro(c, NomeInvalidoOuNuloException.class, () -> c.inserirTransacao(receita(null, "Salario", "-1", null))); });
        teste("Ordem: categoria antes de valor", () -> { Conta c = conta(); esperarErro(c, CategoriaNaoDefinidaException.class, () -> c.inserirTransacao(receita("Empresa", "Salario", "-1", null))); });
        teste("Ordem: valor antes de saldo", () -> { Conta c = conta(); esperarErro(c, ValorInvalidoException.class, () -> c.inserirTransacao(despesa("Loja", "Compra", "0", CategoriaTransacao.LAZER))); });
        teste("Remover despesa devolve valor", () -> { Cenario s = new Cenario(); s.c.removerTransacao(s.luz.getId()); saldo(s.c, "3530.10"); });
        teste("Saldo pode chegar a zero", () -> { Conta c = conta(); c.inserirTransacao(receita("Empresa", "Salario", "100", CategoriaTransacao.SALARIOS)); c.inserirTransacao(despesa("Loja", "Compra", "100", CategoriaTransacao.LAZER)); saldo(c, "0"); });
        teste("IDs nao reutilizados apos remocao", () -> { Cenario s = new Cenario(); s.finalizar(); Receita nova = receita("Empresa", "Pagamento", "10", CategoriaTransacao.SALARIOS); s.c.inserirTransacao(nova); conferir(nova.getId() > s.telefone.getId(), "ID reutilizado"); });
        teste("Lista retornada nao altera a conta", () -> { Cenario s = new Cenario(); List<Transacao> lista = s.c.getTransacoes(); try { lista.clear(); } catch (UnsupportedOperationException e) { /* Lista imutavel tambem e valida. */ } conferir(s.c.getTransacoes().size() == 5, "Lista interna exposta"); saldo(s.c, "3349.60"); });
        teste("Atualizacao invalida preserva conta", () -> { Cenario s = new Cenario(); esperarErro(s.c, ValorInvalidoException.class, () -> s.c.atualizarTransacao(s.luz.getId(), new Despesa(s.luz.getId(), s.luz.getNome(), s.luz.getDescricao(), valor("-1"), DATA, s.luz.getCategoria()))); });
        teste("Extrato completo: ordem, valores e saldos acumulados", () -> {
            Cenario s = new Cenario();
            String extrato = s.c.extrato();
            String[] nomes = {"Empresa Alfa Ltda.", "Companhia de Energia", "Supermercado Bom Preco", "Joao Silva", "Operadora Conecta"};
            String[] saldos = {"3.500,00", "3.319,50", "2.669,50", "3.469,50", "3.349,60"};
            List<String> linhas = extrato.lines().filter(l -> l.stripLeading().matches("[0-9]+ .*" )).toList();
            conferir(linhas.size() == 5, "Quantidade de linhas incorreta");
            for (int i = 0; i < nomes.length; i++) conferir(linhas.get(i).contains(nomes[i]) && linhas.get(i).stripTrailing().endsWith(saldos[i]), "Linha incorreta: " + linhas.get(i));
            conferir(extrato.endsWith("SALDO FINAL: R$ 3.349,60"), "Saldo final incorreto");
        });
        teste("Extrato apos atualizacao e remocao", () -> {
            Cenario s = new Cenario(); s.finalizar(); String e = s.c.extrato();
            conferir(!e.contains("Joao Silva") && e.contains("-700,00") && e.contains("2.619,50") && e.endsWith("SALDO FINAL: R$ 2.499,60"), "Extrato final incorreto");
        });
        teste("Extrato por categoria", () -> {
            Cenario s = new Cenario(); String e = s.c.extrato(CategoriaTransacao.LUZ);
            conferir(e.contains("Companhia de Energia") && !e.contains("Empresa Alfa") && !e.contains("Supermercado") && e.contains("3.319,50"), "Filtro por categoria incorreto");
        });
        teste("Extrato por periodo: limites inclusivos", () -> {
            Conta c = conta();
            c.inserirTransacao(new Receita("Inicio", "Teste", valor("100"), DATA, CategoriaTransacao.SALARIOS));
            c.inserirTransacao(new Despesa("Fim", "Teste", valor("10"), DATA.plusDays(1), CategoriaTransacao.LAZER));
            c.inserirTransacao(new Despesa("Fora", "Teste", valor("5"), DATA.plusDays(2), CategoriaTransacao.LAZER));
            String e = c.extrato(DATA, DATA.plusDays(1));
            conferir(e.contains("Inicio") && e.contains("Fim") && !e.contains("Fora"), "Filtro de periodo incorreto");
        });
        teste("Polimorfismo: sobrescrita e inclusao", () -> {
            Transacao r = receita("Empresa", "Pagamento", "100", CategoriaTransacao.SALARIOS);
            Transacao d = despesa("Loja", "Compra", "20", CategoriaTransacao.LAZER);
            conferir(r.efeitoNoSaldo().compareTo(valor("100")) == 0 && d.efeitoNoSaldo().compareTo(valor("-20")) == 0, "Despacho polimorfico incorreto");
            conferir(r.getTipo() == TipoTransacao.RECEITA && d.getTipo() == TipoTransacao.DESPESA, "Tipo incorreto");
        });
        teste("Polimorfismo: sobrecarga e coercao", () -> {
            Receita r = new Receita("Empresa", "Pagamento", 100, DATA, CategoriaTransacao.SALARIOS);
            conferir(r.getValor().compareTo(valor("100")) == 0, "Conversao int -> double incorreta");
            conferir(controlegastos.util.UtilFormatacao.moeda(100).equals("100,00"), "Sobrecarga de formatacao incorreta");
        });
        teste("Polimorfismo parametrico: filtro e relatorio", () -> {
            Cenario s = new Cenario(); RegistroTransacoes registro = s.c;
            Relatorio<Despesa> r = new Relatorio<>(registro.filtrarPorTipo(Despesa.class));
            conferir(r.quantidade() == 3 && r.total().compareTo(valor("950.40")) == 0 && r.maior().getId() == s.mercado.getId(), "Relatorio generico incorreto");
            Relatorio<Receita> receitas = new Relatorio<>(registro.filtrarPorTipo(Receita.class));
            conferir(receitas.quantidade() == 2 && receitas.total().compareTo(valor("4300")) == 0, "Filtro de receitas incorreto");
        });
        teste("Extrato de conta vazia", () -> conferir(conta().extrato().endsWith("SALDO FINAL: R$ 0,00"), "Extrato vazio incorreto"));
        teste("Centavos sem erro de arredondamento", () -> {
            Conta c = conta(); c.inserirTransacao(receita("A", "Teste", "0.10", CategoriaTransacao.SALARIOS)); c.inserirTransacao(receita("B", "Teste", "0.20", CategoriaTransacao.SALARIOS)); saldo(c, "0.30");
        });
        teste("ID da atualizacao deve corresponder ao ID solicitado", () -> {
            Cenario s = new Cenario(); int id = s.luz.getId(); List<String> antes = estado(s.c);
            Despesa nova = despesa("Nova", "Teste", "10", CategoriaTransacao.LUZ);
            try { s.c.atualizarTransacao(id, nova); } catch (ControleGastosException | IllegalArgumentException e) { /* Rejeitar divergencia tambem e valido. */ }
            conferir(antes.equals(estado(s.c)) || s.c.getTransacoes().get(1).getId() == id, "Atualizacao alterou identificador existente");
        });
        teste("Remover ID inexistente", () -> {
            Cenario s = new Cenario(); esperarErro(s.c, TransacaoNaoEncontradaException.class,
                    () -> s.c.removerTransacao(-1));
        });
        teste("Atualizar ID inexistente", () -> {
            Cenario s = new Cenario(); esperarErro(s.c, TransacaoNaoEncontradaException.class,
                    () -> s.c.atualizarTransacao(-1, new Despesa(-1, "Nova", "Teste", valor("10"), DATA, CategoriaTransacao.LUZ)));
        });
        teste("Insercao repetida nao pode duplicar ID", () -> {
            Cenario s = new Cenario(); List<String> antes = estado(s.c);
            try { s.c.inserirTransacao(s.salario); }
            catch (ControleGastosException | IllegalArgumentException e) { /* Rejeicao valida. */ }
            conferir(antes.equals(estado(s.c)), "Insercao repetida alterou a conta ou duplicou ID");
        });
        System.out.println("\nResultado: " + aprovados + " aprovados, " + falhos + " falhos.");
        if (falhos > 0) System.exit(1);
    }
}
