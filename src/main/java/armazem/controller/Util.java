package armazem.controller;

import armazem.model.ValidacaoException;
import java.text.NumberFormat;
import java.util.Locale;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/** Utilitários de interface: alertas, formatação e leitura de campos. */
final class Util {
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private Util() { }

    static String moeda(double valor) { return MOEDA.format(valor); }

    static void erro(String mensagem) { mostrar(Alert.AlertType.ERROR, "Erro", mensagem); }
    static void info(String mensagem) { mostrar(Alert.AlertType.INFORMATION, "Informação", mensagem); }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert a = new Alert(tipo, mensagem);
        a.setTitle(titulo);
        a.setHeaderText(null);
        a.showAndWait();
    }

    static boolean confirmar(String mensagem) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, mensagem, ButtonType.YES, ButtonType.NO);
        a.setTitle("Confirmação");
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Executa uma ação da tela exibindo em Alert qualquer erro de validação. */
    static void executar(Runnable acao) {
        try {
            acao.run();
        } catch (ValidacaoException e) {
            erro(e.getMessage());
        }
    }

    static double lerDouble(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser um número válido.");
        }
    }

    static int lerInt(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacaoException("O campo \"" + campo + "\" deve ser um número inteiro válido.");
        }
    }
}
