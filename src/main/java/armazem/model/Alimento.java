package armazem.model;

import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel {
    private String categoria;
    private boolean organico;

    public Alimento() { super(); }

    public Alimento(String nome, String descricao, double preco, double peso, int quantidade,
                    int estoqueMinimo, int tempoSeparacao, LocalDate dataValidade,
                    double temperaturaConservacao, String categoria, boolean organico) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setCategoria(categoria);
        this.organico = organico;
    }

    public String getCategoria() { return categoria; }
    public boolean isOrganico() { return organico; }
    public void setOrganico(boolean organico) { this.organico = organico; }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().length() < 3)
            throw new ValidacaoException("A categoria deve ter no mínimo 3 caracteres.");
        this.categoria = categoria.trim();
    }

    @Override public String getTipo() { return "Alimento"; }

    @Override public double calcularTaxaManuseio() { return getPreco() * 0.02; } // RN05

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Categoria: " + categoria + " | " + (organico ? "Orgânico" : "Convencional");
    }
}
