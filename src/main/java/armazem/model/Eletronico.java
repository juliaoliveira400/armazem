package armazem.model;

/** Produto durável (sem validade) que também é Fragil. */
public class Eletronico extends Produto implements Fragil {
    private int voltagem;
    private int garantiaMeses;

    public Eletronico() { super(); }

    public Eletronico(String nome, String descricao, double preco, double peso, int quantidade,
                      int estoqueMinimo, int tempoSeparacao, int voltagem, int garantiaMeses) {
        super(nome, descricao, preco, peso, quantidade, estoqueMinimo, tempoSeparacao);
        setVoltagem(voltagem);
        setGarantiaMeses(garantiaMeses);
    }

    public int getVoltagem() { return voltagem; }
    public int getGarantiaMeses() { return garantiaMeses; }

    public void setVoltagem(int voltagem) {
        if (voltagem != 110 && voltagem != 220)
            throw new ValidacaoException("A voltagem deve ser 110 ou 220.");
        this.voltagem = voltagem;
    }

    public void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > 60)
            throw new ValidacaoException("A garantia deve estar entre 0 e 60 meses.");
        this.garantiaMeses = garantiaMeses;
    }

    @Override public String getTipo() { return "Eletrônico"; }

    @Override public double calcularTaxaManuseio() { return getPreco() * 0.05; } // RN05

    @Override public String getInstrucoesManuseio() {
        return "Frágil: não empilhar, proteger de umidade e de quedas.";
    }

    @Override
    public String exibirDetalhes() {
        return super.exibirDetalhes() + " | " + voltagem + " V | Garantia: " + garantiaMeses + " meses";
    }
}
