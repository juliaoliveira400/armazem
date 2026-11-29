package armazem.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido implements Serializable {
    private final Cliente cliente;                          // agregação
    private final Armazem armazem;                          // agregação
    private final List<ItemPedido> itens = new ArrayList<>(); // composição
    private StatusPedido status = StatusPedido.ABERTO;
    private LocalDateTime dataFinalizacao;

    public Pedido(Cliente cliente, Armazem armazem) {
        if (cliente == null || armazem == null) throw new ValidacaoException("Cliente e armazém são obrigatórios.");
        this.cliente = cliente;
        this.armazem = armazem;
    }

    public Cliente getCliente() { return cliente; }
    public Armazem getArmazem() { return armazem; }
    public StatusPedido getStatus() { return status; }
    public LocalDateTime getDataFinalizacao() { return dataFinalizacao; }
    public List<ItemPedido> getItens() { return new ArrayList<>(itens); }

    private void exigirAberto() {
        if (status == StatusPedido.FINALIZADO)
            throw new ValidacaoException("Pedido finalizado não pode mais ser alterado.");
    }

    /** RN07: se o produto já está no pedido, soma a quantidade ao item existente. */
    public void adicionarItem(Produto produto, int quantidade) {
        exigirAberto();
        for (ItemPedido item : itens) {
            if (item.getProduto() == produto) {
                item.somarQuantidade(quantidade);
                return;
            }
        }
        itens.add(new ItemPedido(produto, quantidade));
    }

    public void removerItem(Produto produto) {
        exigirAberto();
        itens.removeIf(i -> i.getProduto() == produto);
    }

    /** RN08 */
    public double getTotal() {
        double total = 0;
        for (ItemPedido i : itens) total += i.getValor();
        return total;
    }

    /** RN08: tempo estimado de espera em minutos. */
    public int getTempoEspera() {
        int minutos = 0;
        for (ItemPedido i : itens) minutos += i.getTempoSeparacao();
        return minutos;
    }

    /** RN09: confere todos os itens antes de baixar qualquer estoque. */
    public void finalizar() {
        exigirAberto();
        if (itens.isEmpty()) throw new ValidacaoException("Adicione pelo menos um item ao pedido.");
        for (ItemPedido i : itens) {
            Produto p = i.getProduto();
            if (p.isVencido())
                throw new ValidacaoException("O produto \"" + p.getNome() + "\" está vencido.");
            if (i.getQuantidade() > p.getQuantidade())
                throw new EstoqueInsuficienteException(p.getNome(), p.getQuantidade());
        }
        for (ItemPedido i : itens) i.getProduto().baixarEstoque(i.getQuantidade());
        status = StatusPedido.FINALIZADO;
        dataFinalizacao = LocalDateTime.now();
    }
}
