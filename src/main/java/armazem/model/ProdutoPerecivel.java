package armazem.model;

import java.time.LocalDate;

/** Nível intermediário da hierarquia: produtos com validade e temperatura de conservação. */
public abstract class ProdutoPerecivel extends Produto {
    private LocalDate dataValidade;
    private double temperaturaConservacao;

    public ProdutoPerecivel() { super(); }

    public ProdutoPerecivel(String nome, String descricao, double preco, double peso, int quantidade,
                            int estoqueMinimo, int tempoSeparacao,
                            LocalDate dataValidade, double temperaturaConservacao) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
        setDataValidade(dataValidade);
        setTemperaturaConservacao(temperaturaConservacao);
    }

    public LocalDate getDataValidade() { return dataValidade; }
    public double getTemperaturaConservacao() { return temperaturaConservacao; }

    /** RN04: não aceita validade no passado. */
    public void setDataValidade(LocalDate dataValidade) {
        if (dataValidade == null) throw new ValidacaoException("Informe a data de validade.");
        if (dataValidade.isBefore(LocalDate.now()))
            throw new ValidacaoException("A data de validade não pode estar no passado.");
        this.dataValidade = dataValidade;
    }

    public void setTemperaturaConservacao(double temperaturaConservacao) {
        this.temperaturaConservacao = temperaturaConservacao;
    }

    @Override
    public boolean isVencido() {
        return dataValidade != null && dataValidade.isBefore(LocalDate.now());
    }

    /** Sobrecarga do método da superclasse: o novo lote traz a sua validade. */
    public void reabastecer(int quantidade, LocalDate novaValidade) {
        if (quantidade <= 0) throw new ValidacaoException("A quantidade de reabastecimento deve ser maior que zero.");
        setDataValidade(novaValidade);
        super.reabastecer(quantidade);
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | Validade: " + dataValidade
                + " | Conservar a " + temperaturaConservacao + " °C";
    }
}
