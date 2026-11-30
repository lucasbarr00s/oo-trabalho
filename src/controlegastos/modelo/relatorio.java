package controlegastos.modelo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Relatorio<T extends Transacao> {

    private final List<T> itens;

    public Relatorio(List<T> itens) {
        this.itens = new ArrayList<>(itens);
    }

    public BigDecimal total() {
        BigDecimal soma = BigDecimal.ZERO;
        for (T item : itens) {
            soma = soma.add(item.getValor());
        }
        return soma;
    }

    public T maior() {
        T maior = null;
        for (T item : itens) {
            if (maior == null || item.getValor().compareTo(maior.getValor()) > 0) {
                maior = item;
            }
        }
        return maior;
    }

    public int quantidade() {
        return itens.size();
    }
}