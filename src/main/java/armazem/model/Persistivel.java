package armazem.model;

import java.io.IOException;

/** Contrato para objetos que podem ser gravados em arquivo (RN10). */
public interface Persistivel {
    void salvar(String caminho) throws IOException;
}
