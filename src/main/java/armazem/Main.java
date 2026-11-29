package armazem;

import armazem.controller.Navegador;
import armazem.model.Sistema;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    public static final String ARQUIVO_DADOS = "dados_armazem.ser";
    private Sistema sistema;

    @Override
    public void start(Stage stage) {
        sistema = Sistema.carregar(ARQUIVO_DADOS);   // RN10: recarrega ao iniciar
        stage.setTitle("Sistema de Gestão de Armazém");
        new Navegador(stage, sistema, ARQUIVO_DADOS).mostrarLogin();
        stage.show();
    }

    @Override
    public void stop() {
        try {
            sistema.salvar(ARQUIVO_DADOS);           // grava ao fechar a janela
        } catch (Exception e) {
            System.err.println("Não foi possível salvar: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
