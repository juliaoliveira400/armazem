package armazem.controller;

import armazem.model.*;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Tela do Cliente: armazéns, produtos, pedido, total, tempo de espera e finalização. */
class ClienteController {
    private final Navegador nav;
    private final Cliente cliente;
    private Armazem armazemAtual;
    private Pedido pedido;

    private final ListView<Armazem> listaArmazens = new ListView<>();
    private final TableView<Produto> tabelaProdutos = new TableView<>();
    private final TableView<ItemPedido> tabelaPedido = new TableView<>();
    private final Label lblArmazem = new Label("Nenhum armazém selecionado");
    private final Label lblDetalhes = new Label("Selecione um produto para ver os detalhes.");
    private final Label lblTotal = new Label();
    private final Label lblTempo = new Label();
    private final TextField txtQuantidade = new TextField("1");

    ClienteController(Navegador nav, Cliente cliente) {
        this.nav = nav;
        this.cliente = cliente;
    }

    Parent construir() {
        Label titulo = new Label("Olá, " + cliente.getNome());
        titulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        Button btnSair = new Button("Sair");
        btnSair.setOnAction(e -> {
            if (pedidoTemItens() && !Util.confirmar("Há itens no pedido em aberto. Deseja sair mesmo assim?")) return;
            nav.mostrarLogin();
        });
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, titulo, espaco, btnSair);
        topo.setPadding(new Insets(10));

        // ---- esquerda: armazéns ----
        listaArmazens.setItems(FXCollections.observableArrayList(nav.getSistema().getArmazens()));
        Button btnVer = new Button("Ver produtos do armazém");
        btnVer.setOnAction(e -> Util.executar(this::selecionarArmazem));
        VBox esquerda = new VBox(8, new Label("Armazéns cadastrados"), listaArmazens, btnVer);
        esquerda.setPadding(new Insets(10));
        esquerda.setPrefWidth(280);
        VBox.setVgrow(listaArmazens, Priority.ALWAYS);

        // ---- centro: produtos + pedido ----
        configurarTabelaProdutos();
        configurarTabelaPedido();
        lblDetalhes.setWrapText(true);
        txtQuantidade.setPrefWidth(70);

        Button btnAdd = new Button("Adicionar ao pedido");
        btnAdd.setOnAction(e -> Util.executar(this::adicionarAoPedido));
        HBox addBox = new HBox(8, new Label("Quantidade:"), txtQuantidade, btnAdd);

        Button btnRemover = new Button("Remover item selecionado");
        btnRemover.setOnAction(e -> Util.executar(this::removerItem));
        Button btnFinalizar = new Button("Finalizar pedido");
        btnFinalizar.setStyle("-fx-font-weight: bold;");
        btnFinalizar.setOnAction(e -> Util.executar(this::finalizar));
        lblTotal.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        lblTempo.setStyle("-fx-font-size: 14px;");
        HBox pedidoBox = new HBox(15, btnRemover, lblTotal, lblTempo, btnFinalizar);

        lblArmazem.setStyle("-fx-font-weight: bold;");
        VBox centro = new VBox(8, lblArmazem, tabelaProdutos, lblDetalhes, addBox,
                new Separator(), new Label("Seu pedido"), tabelaPedido, pedidoBox);
        centro.setPadding(new Insets(10));
        VBox.setVgrow(tabelaProdutos, Priority.ALWAYS);
        VBox.setVgrow(tabelaPedido, Priority.ALWAYS);

        atualizarPedido();

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setLeft(esquerda);
        raiz.setCenter(centro);
        return raiz;
    }

    private boolean pedidoTemItens() { return pedido != null && !pedido.getItens().isEmpty(); }

    private void configurarTabelaProdutos() {
        tabelaProdutos.getColumns().add(colunaProduto("Cód.", p -> String.valueOf(p.getCodigo()), 50));
        tabelaProdutos.getColumns().add(colunaProduto("Tipo", Produto::getTipo, 90));
        tabelaProdutos.getColumns().add(colunaProduto("Produto", Produto::getNome, 180));
        tabelaProdutos.getColumns().add(colunaProduto("Preço", p -> Util.moeda(p.getPreco()), 100));
        tabelaProdutos.getColumns().add(colunaProduto("Disponível", p -> String.valueOf(p.getQuantidade()), 80));
        tabelaProdutos.getColumns().add(colunaProduto("Separação (min/un)", p -> String.valueOf(p.getTempoSeparacao()), 120));
        tabelaProdutos.getSelectionModel().selectedItemProperty().addListener((o, a, p) -> {
            if (p != null) lblDetalhes.setText(detalhesParaCliente(p));
        });
    }

    /** Polimorfismo (exibirDetalhes) + interface Fragil para mostrar a taxa de embalagem. */
    private String detalhesParaCliente(Produto p) {
        String texto = p.exibirDetalhes();
        if (p instanceof Fragil f)
            texto += "\n" + f.getInstrucoesManuseio() + " (embalagem especial: " + Util.moeda(f.getTaxaEmbalagemEspecial()) + "/un)";
        return texto;
    }

    private void configurarTabelaPedido() {
        TableColumn<ItemPedido, String> c1 = new TableColumn<>("Produto");
        c1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getProduto().getNome()));
        c1.setPrefWidth(200);
        TableColumn<ItemPedido, String> c2 = new TableColumn<>("Qtd.");
        c2.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getQuantidade())));
        TableColumn<ItemPedido, String> c3 = new TableColumn<>("Unitário c/ taxas");
        c3.setCellValueFactory(d -> new SimpleStringProperty(Util.moeda(d.getValue().getValorUnitarioFinal())));
        c3.setPrefWidth(140);
        TableColumn<ItemPedido, String> c4 = new TableColumn<>("Valor do item");
        c4.setCellValueFactory(d -> new SimpleStringProperty(Util.moeda(d.getValue().getValor())));
        c4.setPrefWidth(130);
        TableColumn<ItemPedido, String> c5 = new TableColumn<>("Tempo (min)");
        c5.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTempoSeparacao())));
        tabelaPedido.getColumns().addAll(c1, c2, c3, c4, c5);
        tabelaPedido.setPlaceholder(new Label("Nenhum item no pedido."));
    }

    private TableColumn<Produto, String> colunaProduto(String titulo, Function<Produto, String> f, double largura) {
        TableColumn<Produto, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(d -> new SimpleStringProperty(f.apply(d.getValue())));
        c.setPrefWidth(largura);
        return c;
    }

    // ---------- ações ----------
    private void selecionarArmazem() {
        Armazem escolhido = listaArmazens.getSelectionModel().getSelectedItem();
        if (escolhido == null) throw new ValidacaoException("Selecione um armazém na lista.");
        if (escolhido != armazemAtual && pedidoTemItens()
                && !Util.confirmar("Trocar de armazém descarta os itens do pedido atual. Continuar?")) return;
        if (escolhido != armazemAtual) {
            armazemAtual = escolhido;
            pedido = new Pedido(cliente, armazemAtual);
        }
        lblArmazem.setText("Produtos de: " + armazemAtual.getNome());
        atualizarProdutos();
        atualizarPedido();
    }

    private void adicionarAoPedido() {
        if (pedido == null) throw new ValidacaoException("Escolha um armazém antes de adicionar produtos.");
        Produto sel = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (sel == null) throw new ValidacaoException("Selecione um produto na tabela.");
        pedido.adicionarItem(sel, Util.lerInt(txtQuantidade.getText(), "Quantidade"));
        atualizarPedido();
    }

    private void removerItem() {
        ItemPedido item = tabelaPedido.getSelectionModel().getSelectedItem();
        if (item == null) throw new ValidacaoException("Selecione um item do pedido para remover.");
        pedido.removerItem(item.getProduto());
        atualizarPedido();
    }

    private void finalizar() {
        if (pedido == null) throw new ValidacaoException("Escolha um armazém e adicione produtos ao pedido.");
        double total = pedido.getTotal();
        int tempo = pedido.getTempoEspera();
        pedido.finalizar();
        nav.getSistema().registrarPedido(pedido);
        nav.salvar();
        Util.info(String.format("Pedido finalizado!\nTotal: %s\nTempo estimado de espera: %d minutos.",
                Util.moeda(total), tempo));
        pedido = new Pedido(cliente, armazemAtual);
        atualizarProdutos();
        atualizarPedido();
    }

    // ---------- atualização da tela ----------
    private void atualizarProdutos() {
        // RN04: produtos vencidos não são exibidos ao cliente
        tabelaProdutos.setItems(FXCollections.observableArrayList(armazemAtual.getProdutosDisponiveis()));
        tabelaProdutos.refresh();
    }

    private void atualizarPedido() {
        if (pedido == null) {
            tabelaPedido.getItems().clear();
            lblTotal.setText("Total: " + Util.moeda(0));
            lblTempo.setText("Tempo de espera: 0 min");
            return;
        }
        tabelaPedido.setItems(FXCollections.observableArrayList(pedido.getItens()));
        lblTotal.setText("Total: " + Util.moeda(pedido.getTotal()));
        lblTempo.setText("Tempo de espera: " + pedido.getTempoEspera() + " min");
    }
}
