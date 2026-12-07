package controlegastos.testes;

// Acesso de pacote: auxiliar interno dos testes, nao faz parte da API do sistema.
final class Verificador {
    private Verificador() { }

    // Sem modificador: reutilizavel pelas classes do mesmo pacote, nao por outros pacotes.
    static void conferir(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
    }
}
