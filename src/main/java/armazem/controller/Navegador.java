package armazem.controller;

import armazem.model.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Controla a navegação entre as telas e o salvamento dos dados. */
public class Navegador {
    private final Stage stage;
    private final Sistema sistema;
    private final String arquivo;

    public Navegador(Stage stage, Sistema sistema, String arquivo) {
        this.stage = stage;
        this.sistema = sistema;
        this.arquivo = arquivo;
    }

    public Sistema getSistema() { return sistema; }

    private void exibir(Parent raiz, String titulo, double largura, double altura) {
        stage.setTitle(titulo);
        stage.setScene(new Scene(raiz, largura, altura));
        stage.centerOnScreen();
    }

    public void mostrarLogin() {
        exibir(new LoginController(this).construir(), "Login - Gestão de Armazém", 460, 420);
    }

    /** Roteia pelo tipo do usuário; o downcast só é usado para acessar o que é exclusivo de cada perfil. */
    public void mostrarTelaDo(Usuario usuario) {
        if (usuario instanceof GerenteArmazem gerente) {
            exibir(new GerenteController(this, gerente).construir(), "Gerente - " + gerente.getNome(), 1150, 700);
        } else if (usuario instanceof Cliente cliente) {
            exibir(new ClienteController(this, cliente).construir(), "Cliente - " + cliente.getNome(), 1100, 700);
        }
    }

    public void salvar() {
        try {
            sistema.salvar(arquivo);
        } catch (java.io.IOException e) {
            Util.erro("Não foi possível salvar os dados: " + e.getMessage());
        }
    }

    public void salvarComConfirmacao() {
        try {
            sistema.salvar(arquivo);
            Util.info("Alterações salvas com sucesso.");
        } catch (java.io.IOException e) {
            Util.erro("Não foi possível salvar os dados: " + e.getMessage());
        }
    }
}
