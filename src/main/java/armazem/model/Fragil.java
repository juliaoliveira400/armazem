package armazem.model;

/** Contrato para produtos que exigem embalagem especial (RN06). */
public interface Fragil {
    double TAXA_EMBALAGEM = 4.00;

    default double getTaxaEmbalagemEspecial() {
        return TAXA_EMBALAGEM;
    }

    String getInstrucoesManuseio();
}
