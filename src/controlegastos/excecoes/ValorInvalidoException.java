package controlegastos.excecoes;

import java.math.BigDecimal;

public class ValorInvalidoException extends ControleGastosException {

	private static final long serialVersionUID = 1L;

	public ValorInvalidoException(BigDecimal valor) {
		super("Valor invalido: " + valor + ". O valor deve ser maior que zero.");
	}
}
