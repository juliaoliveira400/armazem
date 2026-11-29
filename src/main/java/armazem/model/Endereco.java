package armazem.model;

import java.io.Serializable;

public class Endereco implements Serializable {
    private String rua;
    private int numero;
    private String cidade;

    public Endereco() { }

    public Endereco(String rua, int numero, String cidade) {
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() { return rua; }
    public int getNumero() { return numero; }
    public String getCidade() { return cidade; }

    public void setRua(String rua) {
        if (rua == null || rua.trim().length() < 3)
            throw new ValidacaoException("A rua deve ter no mínimo 3 caracteres.");
        this.rua = rua.trim();
    }

    public void setNumero(int numero) {
        if (numero <= 0) throw new ValidacaoException("O número do endereço deve ser maior que zero.");
        this.numero = numero;
    }

    public void setCidade(String cidade) {
        if (cidade == null || cidade.trim().length() < 3)
            throw new ValidacaoException("A cidade deve ter no mínimo 3 caracteres.");
        this.cidade = cidade.trim();
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade;
    }
}
