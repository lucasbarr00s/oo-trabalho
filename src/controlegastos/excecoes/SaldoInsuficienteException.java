package controlegastos.excecoes;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SaldoInsuficienteException extends ControleGastosException {

	private static final long serialVersionUID = 1L;

	private BigDecimal saldoDisponivel;
	private BigDecimal valorPretendido;

	public SaldoInsuficienteException(BigDecimal saldoDisponivel, BigDecimal valorPretendido) {
		super("Saldo insuficiente. Saldo disponivel: R$ " + saldoDisponivel.setScale(2, RoundingMode.HALF_UP)
				+ ", valor pretendido: R$ " + valorPretendido.setScale(2, RoundingMode.HALF_UP) + ".");
		this.saldoDisponivel = saldoDisponivel;
		this.valorPretendido = valorPretendido;
	}

	public BigDecimal getSaldoDisponivel() {
		return saldoDisponivel;
	}

	public BigDecimal getValorPretendido() {
		return valorPretendido;
	}
}
