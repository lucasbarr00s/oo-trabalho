package controlegastos.excecoes;

public class NomeInvalidoOuNuloException extends ControleGastosException {

	private static final long serialVersionUID = 1L;

	public NomeInvalidoOuNuloException(String campo) {
		super("O campo '" + campo + "' nao pode ser nulo, vazio ou conter so espacos.");
	}
}
