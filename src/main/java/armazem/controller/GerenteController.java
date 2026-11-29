package armazem.controller;

import armazem.model.*;
import java.time.LocalDate;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Tela do Gerente: cadastro do armazém, produtos, alertas e salvamento. */
class GerenteController {
    private static final String ALIMENTO = "Alimento";
    private static final String BEBIDA = "Bebida";
    private static final String ELETRONICO = "Eletrônico";

    private final Navegador nav;
    private final GerenteArmazem gerente;

    // aba Armazém
    private final TextField txtArmNome = new TextField();
    private final TextField txtArmRua = new TextField();
    private final TextField txtArmNumero = new TextField();
    private final TextField txtArmCidade = new TextField();
    private final TextField txtArmCapacidade = new TextField();
    private final Button btnArmazem = new Button();
    private final Label lblOcupacao = new Label();

    // aba Produtos
    private final TableView<Produto> tabela = new TableView<>();
    private final Label lblVencidos = new Label();
    private final Label lblEstoqueBaixo = new Label();
    private final Label lblDetalhes = new Label("Selecione um produto para ver os detalhes.");
    private final ComboBox<String> cmbTipo = new ComboBox<>();
    private final TextField txtNome = new TextField();
    private final TextField txtDescricao = new TextField();
    private final TextField txtPreco = new TextField();
    private final TextField txtPeso = new TextField();
    private final TextField txtQuantidade = new TextField();
    private final TextField txtEstoqueMin = new TextField();
    private final TextField txtTempoSep = new TextField();
    private final DatePicker dtValidade = new DatePicker();
    private final TextField txtTemperatura = new TextField();
    private final TextField txtCategoria = new TextField();
    private final CheckBox chkOrganico = new CheckBox("Orgânico");
    private final TextField txtVolume = new TextField();
    private final CheckBox chkAlcoolica = new CheckBox("Alcoólica");
    private final ComboBox<Integer> cmbVoltagem = new ComboBox<>();
    private final TextField txtGarantia = new TextField();
    private TabPane abas;
    private Tab abaProdutos;

    GerenteController(Navegador nav, GerenteArmazem gerente) {
        this.nav = nav;
        this.gerente = gerente;
    }

    private Armazem armazem() { return gerente.getArmazem(); }

    Parent construir() {
        Label titulo = new Label("Olá, " + gerente.getNome());
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button btnSalvar = new Button("Salvar alterações");
        btnSalvar.setOnAction(e -> nav.salvarComConfirmacao());
        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> { nav.salvar(); nav.mostrarLogin(); });
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, titulo, espaco, btnSalvar, btnSair);
        topo.setPadding(new Insets(10));

        Tab abaArmazem = new Tab("Armazém", construirAbaArmazem());
        abaArmazem.setClosable(false);
        abaProdutos = new Tab("Produtos", construirAbaProdutos());
        abaProdutos.setClosable(false);
        abas = new TabPane(abaArmazem, abaProdutos);

        atualizarArmazemNaTela();
        atualizarProdutos();

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setCenter(abas);
        return raiz;
    }

    // =============== ABA ARMAZÉM ===============
    private Parent construirAbaArmazem() {
        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(20));
        g.addRow(0, new Label("Nome:"), txtArmNome);
        g.addRow(1, new Label("Rua:"), txtArmRua);
        g.addRow(2, new Label("Número:"), txtArmNumero);
        g.addRow(3, new Label("Cidade:"), txtArmCidade);
        g.addRow(4, new Label("Capacidade máxima (kg):"), txtArmCapacidade);
        g.add(btnArmazem, 1, 5);
        g.add(lblOcupacao, 1, 6);
        txtArmNome.setPrefWidth(320);
        btnArmazem.setOnAction(e -> Util.executar(this::salvarArmazem));
        return g;
    }

    private void atualizarArmazemNaTela() {
        Armazem a = armazem();
        if (a == null) {
            btnArmazem.setText("Cadastrar armazém");
            lblOcupacao.setText("Cadastre o armazém para liberar o cadastro de produtos.");
            abaProdutos.setDisable(true);
            return;
        }
        txtArmNome.setText(a.getNome());
        txtArmRua.setText(a.getEndereco().getRua());
        txtArmNumero.setText(String.valueOf(a.getEndereco().getNumero()));
        txtArmCidade.setText(a.getEndereco().getCidade());
        txtArmCapacidade.setText(String.valueOf(a.getCapacidadeMaxima()));
        btnArmazem.setText("Atualizar dados do armazém");
        lblOcupacao.setText(String.format("Ocupação: %.2f kg de %.2f kg (disponível: %.2f kg)",
                a.getPesoOcupado(), a.getCapacidadeMaxima(), a.getEspacoDisponivel()));
        abaProdutos.setDisable(false);
    }

    private void salvarArmazem() {
        int numero = Util.lerInt(txtArmNumero.getText(), "Número");
        double capacidade = Util.lerDouble(txtArmCapacidade.getText(), "Capacidade máxima");
        if (armazem() == null) {
            nav.getSistema().cadastrarArmazem(gerente, txtArmNome.getText(), txtArmRua.getText(),
                    numero, txtArmCidade.getText(), capacidade);
            Util.info("Armazém cadastrado! Agora você pode cadastrar produtos.");
        } else {
            Armazem a = armazem();
            a.setNome(txtArmNome.getText());
            a.getEndereco().setRua(txtArmRua.getText());
            a.getEndereco().setNumero(numero);
            a.getEndereco().setCidade(txtArmCidade.getText());
            a.setCapacidadeMaxima(capacidade);
            Util.info("Dados do armazém atualizados.");
        }
        atualizarArmazemNaTela();
    }

    // =============== ABA PRODUTOS ===============
    private Parent construirAbaProdutos() {
        configurarTabela();

        lblVencidos.setStyle("-fx-text-fill: #b71c1c; -fx-font-weight: bold;");
        lblEstoqueBaixo.setStyle("-fx-text-fill: #e65100; -fx-font-weight: bold;");
        lblVencidos.setWrapText(true);
        lblEstoqueBaixo.setWrapText(true);
        lblDetalhes.setWrapText(true);

        Button btnRemover = new Button("Remover");
        btnRemover.setOnAction(e -> Util.executar(this::remover));
        Button btnReabastecer = new Button("Reabastecer");
        btnReabastecer.setOnAction(e -> Util.executar(this::reabastecer));
        HBox acoes = new HBox(10, btnReabastecer, btnRemover);

        VBox esquerda = new VBox(8, new Label("Alertas"), lblVencidos, lblEstoqueBaixo, tabela, lblDetalhes, acoes);
        esquerda.setPadding(new Insets(10));
        VBox.setVgrow(tabela, Priority.ALWAYS);

        BorderPane painel = new BorderPane();
        painel.setCenter(esquerda);
        painel.setRight(construirFormulario());
        return painel;
    }

    private void configurarTabela() {
        tabela.getColumns().add(coluna("Cód.", p -> String.valueOf(p.getCodigo()), 50));
        tabela.getColumns().add(coluna("Tipo", Produto::getTipo, 85));
        tabela.getColumns().add(coluna("Nome", Produto::getNome, 160));
        tabela.getColumns().add(coluna("Preço", p -> Util.moeda(p.getPreco()), 90));
        tabela.getColumns().add(coluna("Peso (kg)", p -> String.format("%.2f", p.getPeso()), 75));
        tabela.getColumns().add(coluna("Qtd.", p -> String.valueOf(p.getQuantidade()), 55));
        tabela.getColumns().add(coluna("Mín.", p -> String.valueOf(p.getEstoqueMinimo()), 50));
        tabela.getColumns().add(coluna("Situação", Produto::getAlerta, 110));

        // linhas destacadas: vermelho = vencido, amarelo = estoque baixo
        tabela.setRowFactory(tv -> {
            TableRow<Produto> linha = new TableRow<>() {
                @Override protected void updateItem(Produto p, boolean vazio) {
                    super.updateItem(p, vazio);
                    estilizar(this);
                }
            };
            linha.selectedProperty().addListener((o, a, b) -> estilizar(linha));
            return linha;
        });

        tabela.getSelectionModel().selectedItemProperty().addListener((o, antigo, p) -> {
            if (p != null) {
                lblDetalhes.setText(p.exibirDetalhes());
                preencherFormulario(p);
            }
        });
    }

    private void estilizar(TableRow<Produto> linha) {
        Produto p = linha.getItem();
        if (p == null || linha.isSelected()) { linha.setStyle(""); return; }
        if (p.isVencido()) linha.setStyle("-fx-background-color: #ffcdd2;");
        else if (p.isEstoqueBaixo()) linha.setStyle("-fx-background-color: #fff3c4;");
        else linha.setStyle("");
    }

    private TableColumn<Produto, String> coluna(String titulo, java.util.function.Function<Produto, String> f, double largura) {
        TableColumn<Produto, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        c.setPrefWidth(largura);
        return c;
    }

    private Parent construirFormulario() {
        cmbTipo.getItems().addAll(ALIMENTO, BEBIDA, ELETRONICO);
        cmbTipo.getSelectionModel().selectFirst();
        cmbVoltagem.getItems().addAll(110, 220);
        cmbVoltagem.getSelectionModel().selectFirst();

        GridPane comum = new GridPane();
        comum.setHgap(8);
        comum.setVgap(6);
        comum.addRow(0, new Label("Tipo:"), cmbTipo);
        comum.addRow(1, new Label("Nome:"), txtNome);
        comum.addRow(2, new Label("Descrição:"), txtDescricao);
        comum.addRow(3, new Label("Preço (R$):"), txtPreco);
        comum.addRow(4, new Label("Peso (kg):"), txtPeso);
        comum.addRow(5, new Label("Quantidade:"), txtQuantidade);
        comum.addRow(6, new Label("Estoque mínimo:"), txtEstoqueMin);
        comum.addRow(7, new Label("Separação (min/un):"), txtTempoSep);

        // campos específicos: aparecem conforme o tipo escolhido
        GridPane perecivel = new GridPane();
        perecivel.setHgap(8);
        perecivel.setVgap(6);
        perecivel.addRow(0, new Label("Validade:"), dtValidade);
        perecivel.addRow(1, new Label("Temperatura (°C):"), txtTemperatura);

        GridPane alimento = new GridPane();
        alimento.setHgap(8);
        alimento.setVgap(6);
        alimento.addRow(0, new Label("Categoria:"), txtCategoria);
        alimento.add(chkOrganico, 1, 1);

        GridPane bebida = new GridPane();
        bebida.setHgap(8);
        bebida.setVgap(6);
        bebida.addRow(0, new Label("Volume (ml):"), txtVolume);
        bebida.add(chkAlcoolica, 1, 1);

        GridPane eletronico = new GridPane();
        eletronico.setHgap(8);
        eletronico.setVgap(6);
        eletronico.addRow(0, new Label("Voltagem:"), cmbVoltagem);
        eletronico.addRow(1, new Label("Garantia (meses):"), txtGarantia);

        mostrarSe(perecivel, () -> !ELETRONICO.equals(cmbTipo.getValue()));
        mostrarSe(alimento, () -> ALIMENTO.equals(cmbTipo.getValue()));
        mostrarSe(bebida, () -> BEBIDA.equals(cmbTipo.getValue()));
        mostrarSe(eletronico, () -> ELETRONICO.equals(cmbTipo.getValue()));
        cmbTipo.valueProperty().addListener((o, a, b) -> {
            mostrarSe(perecivel, () -> !ELETRONICO.equals(b));
            mostrarSe(alimento, () -> ALIMENTO.equals(b));
            mostrarSe(bebida, () -> BEBIDA.equals(b));
            mostrarSe(eletronico, () -> ELETRONICO.equals(b));
        });

        Button btnAdicionar = new Button("Adicionar");
        btnAdicionar.setOnAction(e -> Util.executar(this::adicionar));
        Button btnAtualizar = new Button("Atualizar selecionado");
        btnAtualizar.setOnAction(e -> Util.executar(this::atualizar));
        Button btnLimpar = new Button("Limpar");
        btnLimpar.setOnAction(e -> limparFormulario());

        Label t = new Label("Cadastro / edição de produto");
        t.setStyle("-fx-font-weight: bold;");
        VBox form = new VBox(10, t, comum, perecivel, alimento, bebida, eletronico,
                new HBox(8, btnAdicionar, btnAtualizar, btnLimpar));
        form.setPadding(new Insets(10));
        form.setPrefWidth(330);
        return form;
    }

    private void mostrarSe(Region r, java.util.function.BooleanSupplier condicao) {
        boolean v = condicao.getAsBoolean();
        r.setVisible(v);
        r.setManaged(v);
    }

    // ---------- ações ----------
    private Produto criarProdutoDoFormulario() {
        String nome = txtNome.getText();
        String desc = txtDescricao.getText();
        double preco = Util.lerDouble(txtPreco.getText(), "Preço");
        double peso = Util.lerDouble(txtPeso.getText(), "Peso");
        int qtd = Util.lerInt(txtQuantidade.getText(), "Quantidade");
        int min = Util.lerInt(txtEstoqueMin.getText(), "Estoque mínimo");
        int tempo = Util.lerInt(txtTempoSep.getText(), "Tempo de separação");

        switch (cmbTipo.getValue()) {
            case ALIMENTO:
                return new Alimento(nome, desc, preco, peso, qtd, min, tempo, dtValidade.getValue(),
                        Util.lerDouble(txtTemperatura.getText(), "Temperatura"),
                        txtCategoria.getText(), chkOrganico.isSelected());
            case BEBIDA:
                return new Bebida(nome, desc, preco, peso, qtd, min, tempo, dtValidade.getValue(),
                        Util.lerDouble(txtTemperatura.getText(), "Temperatura"),
                        Util.lerInt(txtVolume.getText(), "Volume"), chkAlcoolica.isSelected());
            default:
                return new Eletronico(nome, desc, preco, peso, qtd, min, tempo,
                        cmbVoltagem.getValue(), Util.lerInt(txtGarantia.getText(), "Garantia"));
        }
    }

    private void adicionar() {
        armazem().adicionarProduto(criarProdutoDoFormulario());
        limparFormulario();
        atualizarProdutos();
        atualizarArmazemNaTela();
        Util.info("Produto cadastrado com sucesso.");
    }

    private void atualizar() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) throw new ValidacaoException("Selecione um produto na tabela para atualizar.");
        armazem().atualizarProduto(sel.getCodigo(), criarProdutoDoFormulario());
        atualizarProdutos();
        atualizarArmazemNaTela();
        Util.info("Produto atualizado com sucesso.");
    }

    private void remover() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) throw new ValidacaoException("Selecione um produto na tabela para remover.");
        if (Util.confirmar("Remover o produto \"" + sel.getNome() + "\"?")) {
            armazem().removerProduto(sel.getCodigo());
            limparFormulario();
            atualizarProdutos();
            atualizarArmazemNaTela();
        }
    }

    private void reabastecer() {
        Produto sel = tabela.getSelectionModel().getSelectedItem();
        if (sel == null) throw new ValidacaoException("Selecione um produto na tabela para reabastecer.");

        TextField txtQtd = new TextField();
        DatePicker dtNova = new DatePicker();
        boolean perecivel = sel instanceof ProdutoPerecivel; // recurso exclusivo de perecíveis
        dtNova.setDisable(!perecivel);

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(10);
        g.setPadding(new Insets(10));
        g.addRow(0, new Label("Quantidade a adicionar:"), txtQtd);
        g.addRow(1, new Label("Validade do novo lote:"), dtNova);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Reabastecer " + sel.getNome());
        dialogo.getDialogPane().setContent(g);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        if (dialogo.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            int qtd = Util.lerInt(txtQtd.getText(), "Quantidade");
            LocalDate nova = dtNova.getValue();
            if (perecivel && nova == null)
                throw new ValidacaoException("Informe a validade do novo lote.");
            armazem().reabastecer(sel.getCodigo(), qtd, nova);
            atualizarProdutos();
            atualizarArmazemNaTela();
            Util.info("Estoque reabastecido com sucesso.");
        }
    }

    // ---------- atualização da tela ----------
    private void atualizarProdutos() {
        if (armazem() == null) return;
        tabela.setItems(FXCollections.observableArrayList(armazem().getProdutos()));
        tabela.refresh();

        String vencidos = nomes(armazem().getProdutosVencidos());
        String baixos = nomes(armazem().getProdutosEstoqueBaixo());
        lblVencidos.setText(vencidos.isEmpty() ? "" : "⚠ Produtos VENCIDOS: " + vencidos);
        lblEstoqueBaixo.setText(baixos.isEmpty() ? "" : "⚠ Estoque baixo: " + baixos);
        lblVencidos.setManaged(!vencidos.isEmpty());
        lblEstoqueBaixo.setManaged(!baixos.isEmpty());
    }

    private String nomes(java.util.List<Produto> lista) {
        StringBuilder sb = new StringBuilder();
        for (Produto p : lista) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(p.getNome());
        }
        return sb.toString();
    }

    private void preencherFormulario(Produto p) {
        cmbTipo.setValue(p.getTipo());
        txtNome.setText(p.getNome());
        txtDescricao.setText(p.getDescricao());
        txtPreco.setText(String.valueOf(p.getPreco()));
        txtPeso.setText(String.valueOf(p.getPeso()));
        txtQuantidade.setText(String.valueOf(p.getQuantidade()));
        txtEstoqueMin.setText(String.valueOf(p.getEstoqueMinimo()));
        txtTempoSep.setText(String.valueOf(p.getTempoSeparacao()));

        // downcasts apenas para ler campos exclusivos de cada tipo
        if (p instanceof ProdutoPerecivel pp) {
            dtValidade.setValue(pp.getDataValidade());
            txtTemperatura.setText(String.valueOf(pp.getTemperaturaConservacao()));
        }
        if (p instanceof Alimento a) {
            txtCategoria.setText(a.getCategoria());
            chkOrganico.setSelected(a.isOrganico());
        } else if (p instanceof Bebida b) {
            txtVolume.setText(String.valueOf(b.getVolumeMl()));
            chkAlcoolica.setSelected(b.isAlcoolica());
        } else if (p instanceof Eletronico el) {
            cmbVoltagem.setValue(el.getVoltagem());
            txtGarantia.setText(String.valueOf(el.getGarantiaMeses()));
        }
    }

    private void limparFormulario() {
        tabela.getSelectionModel().clearSelection();
        for (TextField t : new TextField[]{txtNome, txtDescricao, txtPreco, txtPeso, txtQuantidade,
                txtEstoqueMin, txtTempoSep, txtTemperatura, txtCategoria, txtVolume, txtGarantia})
            t.clear();
        dtValidade.setValue(null);
        chkOrganico.setSelected(false);
        chkAlcoolica.setSelected(false);
        cmbVoltagem.getSelectionModel().selectFirst();
        lblDetalhes.setText("Selecione um produto para ver os detalhes.");
    }
}
