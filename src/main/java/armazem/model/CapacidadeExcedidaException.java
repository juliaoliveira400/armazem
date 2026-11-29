package armazem.model;

/** Lançada quando uma operação ultrapassa a capacidade do armazém (RN03). */
public class CapacidadeExcedidaException extends ValidacaoException {
    public CapacidadeExcedidaException(double espacoDisponivel) {
        super(String.format("Capacidade do armazém excedida. Espaço disponível: %.2f kg.", espacoDisponivel));
    }
}
