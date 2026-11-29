package armazem.model;

import java.util.List;

/** Contrato de gerenciamento dos produtos de um estoque. */
public interface GerenciavelEstoque {
    void adicionarProduto(Produto produto);

    /** Substitui o produto de código informado pelos dados do produto atualizado. */
    void atualizarProduto(int codigo, Produto atualizado);

    boolean removerProduto(int codigo);

    Produto buscarProduto(int codigo);

    List<Produto> getProdutos();
}
