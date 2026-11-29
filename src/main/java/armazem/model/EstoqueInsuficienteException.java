package armazem.model;

/** Lançada quando um produto não tem estoque suficiente para o pedido (RN07, RN09). */
public class EstoqueInsuficienteException extends ValidacaoException {
    public EstoqueInsuficienteException(String produto, int disponivel) {
        super("Estoque insuficiente para \"" + produto + "\". Disponível: " + disponivel + ".");
    }
}
