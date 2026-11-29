package armazem.model;

import java.io.Serializable;
import java.util.Locale;

/** Superclasse abstrata de todos os produtos do armazém. */
public abstract class Produto implements Serializable {
    private int codigo;
    private String nome;
    private String descricao;
    private double preco;
    private double peso;
    private int quantidade;
    private int estoqueMinimo;
    private int tempoSeparacao; // minutos por unidade

    public Produto() { }

    public Produto(String nome, String descricao, double preco, double peso,
                   int quantidade, int estoqueMinimo, int tempoSeparacao) {
        setNome(nome);
        setDescricao(descricao);
        setPreco(preco);
        setPeso(peso);
        setQuantidade(quantidade);
        setEstoqueMinimo(estoqueMinimo);
        setTempoSeparacao(tempoSeparacao);
    }

    // ---------- getters ----------
    public int getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public double getPreco() { return preco; }
    public double getPeso() { return peso; }
    public int getQuantidade() { return quantidade; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public int getTempoSeparacao() { return tempoSeparacao; }

    // ---------- setters com validação (RN01) ----------
    /** Somente o Armazem atribui o código (RN02). */
    void setCodigo(int codigo) { this.codigo = codigo; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3)
            throw new ValidacaoException("O nome do produto deve ter no mínimo 3 caracteres.");
        this.nome = nome.trim();
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao == null ? "" : descricao.trim();
    }

    public void setPreco(double preco) {
        if (preco <= 0) throw new ValidacaoException("O preço unitário deve ser maior que zero.");
        this.preco = preco;
    }

    public void setPeso(double peso) {
        if (peso <= 0) throw new ValidacaoException("O peso deve ser maior que zero.");
        this.peso = peso;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade < 0) throw new ValidacaoException("A quantidade em estoque não pode ser negativa.");
        this.quantidade = quantidade;
    }

    public void setEstoqueMinimo(int estoqueMinimo) {
        if (estoqueMinimo < 0) throw new ValidacaoException("O estoque mínimo não pode ser negativo.");
        this.estoqueMinimo = estoqueMinimo;
    }

    public void setTempoSeparacao(int tempoSeparacao) {
        if (tempoSeparacao <= 0)
            throw new ValidacaoException("O tempo de separação deve ser maior que zero.");
        this.tempoSeparacao = tempoSeparacao;
    }

    // ---------- comportamento ----------
    /** Entrada de novas unidades no estoque. */
    public void reabastecer(int quantidade) {
        if (quantidade <= 0) throw new ValidacaoException("A quantidade de reabastecimento deve ser maior que zero.");
        this.quantidade += quantidade;
    }

    /** Baixa de estoque (usada ao finalizar um pedido). */
    public void baixarEstoque(int quantidade) {
        if (quantidade <= 0 || quantidade > this.quantidade)
            throw new EstoqueInsuficienteException(nome, this.quantidade);
        this.quantidade -= quantidade;
    }

    public double getPesoTotal() { return peso * quantidade; }

    public boolean isEstoqueBaixo() { return quantidade <= estoqueMinimo; }

    /** Produtos duráveis nunca vencem; os perecíveis sobrescrevem este método. */
    public boolean isVencido() { return false; }

    public String getAlerta() {
        if (isVencido()) return "VENCIDO";
        if (isEstoqueBaixo()) return "ESTOQUE BAIXO";
        return "OK";
    }

    public abstract String getTipo();

    /** Taxa de manuseio por unidade (RN05). */
    public abstract double calcularTaxaManuseio();

    public String exibirDetalhes() {
        return String.format(Locale.of("pt", "BR"), "[%d] %s - R$ %.2f | Peso: %.2f kg | Estoque: %d (mín. %d) | Separação: %d min/un",
                codigo, nome, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
    }

    @Override
    public String toString() { return nome; }
}
