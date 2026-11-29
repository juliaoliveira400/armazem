package armazem.model;

/** Erro de validação de dados ou de regra de negócio (RN01 a RN09). */
public class ValidacaoException extends RuntimeException {
    public ValidacaoException(String mensagem) {
        super(mensagem);
    }
}
