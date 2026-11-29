package controlegastos.excecoes;

public class TransacaoNaoEncontradaException extends ControleGastosException {

	private static final long serialVersionUID = 1L;

	public TransacaoNaoEncontradaException(int id) {
		super("Transacao com id " + id + " nao encontrada.");
	}
}
