package armazem.controller;

import armazem.model.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Tela de login e cadastro de usuário. */
class LoginController {
    private final Navegador nav;
    private final TextField txtNome = new TextField();
    private final TextField txtEmail = new TextField();
    private final PasswordField txtSenha = new PasswordField();
    private final ComboBox<String> cmbPerfil = new ComboBox<>();

    LoginController(Navegador nav) { this.nav = nav; }

    Parent construir() {
        Label titulo = new Label("Gestão de Armazém");
        titulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        cmbPerfil.getItems().addAll("Cliente", "Gerente do Armazém");
        cmbPerfil.getSelectionModel().selectFirst();
        txtNome.setPromptText("Nome (apenas no cadastro)");
        txtEmail.setPromptText("E-mail");
        txtSenha.setPromptText("Senha (mínimo 6 caracteres)");

        Button btnEntrar = new Button("Entrar");
        Button btnCadastrar = new Button("Cadastrar");
        btnEntrar.setDefaultButton(true);
        btnEntrar.setOnAction(e -> Util.executar(this::entrar));
        btnCadastrar.setOnAction(e -> Util.executar(this::cadastrar));

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.addRow(0, new Label("Perfil (cadastro):"), cmbPerfil);
        form.addRow(1, new Label("Nome:"), txtNome);
        form.addRow(2, new Label("E-mail:"), txtEmail);
        form.addRow(3, new Label("Senha:"), txtSenha);
        cmbPerfil.setMaxWidth(Double.MAX_VALUE);
        txtNome.setPrefWidth(260);

        HBox botoes = new HBox(10, btnEntrar, btnCadastrar);
        botoes.setAlignment(Pos.CENTER);

        VBox raiz = new VBox(18, titulo, form, botoes);
        raiz.setPadding(new Insets(30));
        raiz.setAlignment(Pos.CENTER);
        return raiz;
    }

    private void entrar() {
        Usuario u = nav.getSistema().autenticar(txtEmail.getText(), txtSenha.getText());
        nav.mostrarTelaDo(u);
    }

    private void cadastrar() {
        Usuario novo = "Cliente".equals(cmbPerfil.getValue())
                ? new Cliente(txtNome.getText(), txtEmail.getText(), txtSenha.getText())
                : new GerenteArmazem(txtNome.getText(), txtEmail.getText(), txtSenha.getText());
        nav.getSistema().cadastrarUsuario(novo);
        nav.salvar();
        Util.info("Cadastro realizado! Agora é só entrar com seu e-mail e senha.");
        txtSenha.clear();
    }
}
