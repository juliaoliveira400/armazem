package armazem.model;

import java.io.Serializable;

public class ItemPedido implements Serializable {
    private final Produto produto; // agregação
    private int quantidade;

    public ItemPedido(Produto produto, int quantidade) {
        if (produto == null) throw new ValidacaoException("Produto inválido.");
        this.produto = produto;
        setQuantidade(quantidade);
    }

    public Produto getProduto() { return produto; }
    public int getQuantidade() { return quantidade; }

    /** RN07: maior que zero e no máximo o estoque disponível. */
    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) throw new ValidacaoException("A quantidade deve ser maior que zero.");
        if (quantidade > produto.getQuantidade())
            throw new EstoqueInsuficienteException(produto.getNome(), produto.getQuantidade());
        this.quantidade = quantidade;
    }

    public void somarQuantidade(int extra) { setQuantidade(quantidade + extra); }

    /** Preço + manuseio + embalagem especial (via interface Fragil, RN06). */
    public double getValorUnitarioFinal() {
        double unitario = produto.getPreco() + produto.calcularTaxaManuseio();
        if (produto instanceof Fragil fragil) unitario += fragil.getTaxaEmbalagemEspecial();
        return unitario;
    }

    public double getValor() { return getValorUnitarioFinal() * quantidade; }

    public int getTempoSeparacao() { return produto.getTempoSeparacao() * quantidade; }
}
