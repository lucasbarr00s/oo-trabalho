package controlegastos.validacao;

import java.math.BigDecimal;

import controlegastos.excecoes.CategoriaNaoDefinidaException;
import controlegastos.excecoes.NomeInvalidoOuNuloException;
import controlegastos.excecoes.ValorInvalidoException;
import controlegastos.modelo.CategoriaTransacao;
import controlegastos.modelo.TipoTransacao;

public class ValidadorTransacao {

	private ValidadorTransacao() {
	}

	public static void validar(
			TipoTransacao tipo,
			String nome,
			String descricao,
			BigDecimal valor,
			CategoriaTransacao categoria
	) throws NomeInvalidoOuNuloException, CategoriaNaoDefinidaException, ValorInvalidoException {

		if (nome == null || nome.trim().isEmpty()) {
			throw new NomeInvalidoOuNuloException("nome");
		}
		if (descricao == null || descricao.trim().isEmpty()) {
			throw new NomeInvalidoOuNuloException("descricao");
		}

		if (categoria == null) {
			throw new CategoriaNaoDefinidaException(
					"A transacao precisa ter uma categoria do tipo " + tipo + ".");
		}
		if (categoria.getTipo() != tipo) {
			throw new CategoriaNaoDefinidaException(
					"A categoria " + categoria + " e de " + categoria.getTipo()
					+ " e nao pode ser usada em uma " + tipo + ".");
		}

		if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ValorInvalidoException(valor);
		}
	}
}
