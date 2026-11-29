package armazem.model;

import java.time.LocalDate;

/** Ramo perecível da hierarquia que também é Fragil (interface). */
public class Bebida extends ProdutoPerecivel implements Fragil {
    private int volumeMl;
    private boolean alcoolica;

    public Bebida() { super(); }

    public Bebida(String nome, String descricao, double preco, double peso, int quantidade,
                  int estoqueMinimo, int tempoSeparacao, LocalDate dataValidade,
                  double temperaturaConservacao, int volumeMl, boolean alcoolica) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao,
                dataValidade, temperaturaConservacao);
        setVolumeMl(volumeMl);
        this.alcoolica = alcoolica;
    }

    public int getVolumeMl() { return volumeMl; }
    public boolean isAlcoolica() { return alcoolica; }
    public void setAlcoolica(boolean alcoolica) { this.alcoolica = alcoolica; }

    public void setVolumeMl(int volumeMl) {
        if (volumeMl <= 0) throw new ValidacaoException("O volume da bebida deve ser maior que zero.");
        this.volumeMl = volumeMl;
    }

    @Override public String getTipo() { return "Bebida"; }

    @Override public double calcularTaxaManuseio() { return getPreco() * 0.03; } // RN05

    @Override public String getInstrucoesManuseio() {
        return "Frágil: transportar na vertical, evitar impactos e variações de temperatura.";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | " + volumeMl + " ml | " + (alcoolica ? "Alcoólica" : "Não alcoólica");
    }
}
