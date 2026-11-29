package armazem.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Armazem implements GerenciavelEstoque, Serializable {
    private String nome;
    private final Endereco endereco;                       // composição: criado pelo próprio Armazem
    private double capacidadeMaxima;                       // kg
    private final List<Produto> produtos = new ArrayList<>(); // agregação
    private int proximoCodigo = 1;                         // RN02

    public Armazem() {
        this.endereco = new Endereco();
    }

    public Armazem(String nome, String rua, int numero, String cidade, double capacidadeMaxima) {
        setNome(nome);
        this.endereco = new Endereco(rua, numero, cidade);
        setCapacidadeMaxima(capacidadeMaxima);
    }

    public String getNome() { return nome; }
    public Endereco getEndereco() { return endereco; }
    public double getCapacidadeMaxima() { return capacidadeMaxima; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3)
            throw new ValidacaoException("O nome do armazém deve ter no mínimo 3 caracteres.");
        this.nome = nome.trim();
    }

    /** A nova capacidade não pode ser menor que o peso já armazenado. */
    public void setCapacidadeMaxima(double capacidadeMaxima) {
        if (capacidadeMaxima <= 0)
            throw new ValidacaoException("A capacidade máxima deve ser maior que zero.");
        if (capacidadeMaxima < getPesoOcupado())
            throw new ValidacaoException(String.format(
                    "A capacidade não pode ser menor que o peso já armazenado (%.2f kg).", getPesoOcupado()));
        this.capacidadeMaxima = capacidadeMaxima;
    }

    // ---------- capacidade (RN03) ----------
    public double getPesoOcupado() {
        double total = 0;
        for (Produto p : produtos) total += p.getPesoTotal();
        return total;
    }

    public double getEspacoDisponivel() { return capacidadeMaxima - getPesoOcupado(); }

    private void validarCapacidade(double pesoAdicional) {
        if (pesoAdicional > getEspacoDisponivel() + 1e-9)
            throw new CapacidadeExcedidaException(Math.max(0, getEspacoDisponivel()));
    }

    // ---------- GerenciavelEstoque ----------
    @Override
    public void adicionarProduto(Produto produto) {
        validarCapacidade(produto.getPesoTotal());
        produto.setCodigo(proximoCodigo++);
        produtos.add(produto);
    }

    @Override
    public void atualizarProduto(int codigo, Produto atualizado) {
        Produto antigo = buscarProduto(codigo);
        if (antigo == null) throw new ValidacaoException("Produto não encontrado.");
        validarCapacidade(atualizado.getPesoTotal() - antigo.getPesoTotal());
        atualizado.setCodigo(codigo);
        produtos.set(produtos.indexOf(antigo), atualizado);
    }

    @Override
    public boolean removerProduto(int codigo) {
        Produto p = buscarProduto(codigo);
        return p != null && produtos.remove(p);
    }

    @Override
    public Produto buscarProduto(int codigo) {
        for (Produto p : produtos) if (p.getCodigo() == codigo) return p;
        return null;
    }

    @Override
    public List<Produto> getProdutos() { return new ArrayList<>(produtos); }

    // ---------- reabastecimento ----------
    /** Reabastece respeitando a capacidade; novaValidade é usada apenas por perecíveis. */
    public void reabastecer(int codigo, int quantidade, LocalDate novaValidade) {
        Produto p = buscarProduto(codigo);
        if (p == null) throw new ValidacaoException("Produto não encontrado.");
        if (quantidade <= 0) throw new ValidacaoException("A quantidade de reabastecimento deve ser maior que zero.");
        validarCapacidade(p.getPeso() * quantidade);
        if (p instanceof ProdutoPerecivel perecivel && novaValidade != null) {
            perecivel.reabastecer(quantidade, novaValidade);
        } else {
            p.reabastecer(quantidade);
        }
    }

    // ---------- consultas / alertas (RN04) ----------
    public List<Produto> getProdutosVencidos() {
        List<Produto> r = new ArrayList<>();
        for (Produto p : produtos) if (p.isVencido()) r.add(p);
        return r;
    }

    public List<Produto> getProdutosEstoqueBaixo() {
        List<Produto> r = new ArrayList<>();
        for (Produto p : produtos) if (!p.isVencido() && p.isEstoqueBaixo()) r.add(p);
        return r;
    }

    /** Produtos visíveis ao cliente: não vencidos e com estoque. */
    public List<Produto> getProdutosDisponiveis() {
        List<Produto> r = new ArrayList<>();
        for (Produto p : produtos) if (!p.isVencido() && p.getQuantidade() > 0) r.add(p);
        return r;
    }

    @Override
    public String toString() { return nome + " - " + endereco; }
}
