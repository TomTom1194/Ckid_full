package com.ckid;

import dao.IngredientsDAO;
import dao.NotificationDAO;
import model.Ingredients;
import model.NotiItem;
import javafx.collections.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Popup;

import javafx.scene.input.MouseEvent;

import javafx.geometry.Point2D;

import javafx.scene.layout.VBox;

import javafx.scene.layout.HBox;

import javafx.scene.layout.Region;

import javafx.scene.paint.Color;

import javafx.scene.shape.Circle;

import java.time.format.DateTimeFormatter;
import model.Employees;

public class IngredientsController implements Initializable {

    @FXML
    private TableView<Ingredients> tblIngredients;
    @FXML
    private TableColumn<Ingredients, String> colId;
    @FXML
    private TableColumn<Ingredients, String> colName;
    @FXML
    private TableColumn<Ingredients, String> colUnit;
    @FXML
    private TableColumn<Ingredients, Double> colPrice;
    @FXML
    private TableColumn<Ingredients, String> colSupplier;
    @FXML
    private TableColumn<Ingredients, LocalDate> colExpiry;
    @FXML
    private TableColumn<Ingredients, Integer> colSafety;
    @FXML
    private Button btnAdd;
    @FXML
    private TableColumn<Ingredients, Double> colStock;
    @FXML
    private TextField namesearchfield;
    @FXML
    private Button showallButton;

    // 🔔 Notification Bell
    @FXML
    private StackPane bellPane;
    @FXML
    private Label badgeLabel;
    @FXML
    private Button btnEdit;
    @FXML
    private Button btnImport;
    @FXML
    private Label btnNoti;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("ingredient_id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colUnit.setCellValueFactory(new PropertyValueFactory<>("unit"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("unit_price"));
        colSupplier.setCellValueFactory(new PropertyValueFactory<>("supplier"));
        colExpiry.setCellValueFactory(new PropertyValueFactory<>("expiry_date"));
        colSafety.setCellValueFactory(new PropertyValueFactory<>("safety_stock"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        loadData();
        showallButton.setDisable(true);

        loadTable();

        setupNotificationUI();
        refreshBadge();

        applyRolePermission();
    }

    private void loadTable() {
        IngredientsDAO dao = new IngredientsDAO();
        ObservableList<Ingredients> data
                = FXCollections.observableArrayList(dao.getAllIngredients());
        tblIngredients.setItems(data);
    }

    @FXML
    private void handleAdd() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredients_add.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(loader.load()));
        stage.showAndWait();
        loadTable();
        refreshBadge();
    }

    @FXML
    private void handleEdit() throws Exception {
        Ingredients i = tblIngredients.getSelectionModel().getSelectedItem();
        if (i == null) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredients_detail.fxml"));
        Parent root = loader.load();
        IngredientsDetailController c = loader.getController();
        c.setIngredient(i);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.showAndWait();
        loadTable();
        refreshBadge();
    }

    @FXML
    private void handleView() throws Exception {
        Ingredients i = tblIngredients.getSelectionModel().getSelectedItem();
        if (i == null) {
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredients_detail.fxml"));
        Parent root = loader.load();

        IngredientsDetailController c = loader.getController();
        c.setIngredient(i);
        c.setViewOnly(true);

        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.showAndWait();
    }

    @FXML
    private void handleImport() throws Exception {
        Ingredients i = tblIngredients.getSelectionModel().getSelectedItem();
        if (i == null) {
            alert("Vui lòng chọn 1 nguyên liệu trong bảng trước.");
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredient_import.fxml"));
        Parent root = loader.load();

        IngredientImportController c = loader.getController();
        c.setIngredient(i);

        Stage stage = new Stage();
        stage.initOwner(tblIngredients.getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Export Ingredient");
        stage.setScene(new Scene(root));
        stage.showAndWait();

        loadTable();
        refreshBadge();
    }

    @FXML
    private void handleExport() throws Exception {
        Ingredients i = tblIngredients.getSelectionModel().getSelectedItem();
        if (i == null) {
            alert("Vui lòng chọn 1 nguyên liệu trong bảng trước.");
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/ingredient_export.fxml"));
        Parent root = loader.load();

        IngredientExportController c = loader.getController();
        c.setIngredient(i);

        Stage stage = new Stage();
        stage.initOwner(tblIngredients.getScene().getWindow());
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Export Ingredient");
        stage.setScene(new Scene(root));
        stage.showAndWait();

        loadTable();
        refreshBadge();
    }

    @FXML
    private void handleHistory() throws Exception {
        Node node = tblIngredients.getScene().lookup("#contentPane");
        if (!(node instanceof StackPane)) {
            alert("Không tìm thấy contentPane (StackPane) trong layout hiện tại.");
            return;
        }
        StackPane contentPane = (StackPane) node;

        Parent root = FXMLLoader.load(getClass().getResource("/view/ingredients_history.fxml"));
        contentPane.getChildren().setAll(root);
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private final IngredientsDAO dao = new IngredientsDAO();
    private final ObservableList<Ingredients> masterList = FXCollections.observableArrayList();

    private void loadData() {
        masterList.setAll(dao.getAllIngredients());
        tblIngredients.setItems(masterList);
    }

    @FXML
    private void searchbyname(ActionEvent e) {
        String key = (namesearchfield.getText() == null)
                ? ""
                : namesearchfield.getText().trim();

        if (key.isEmpty()) {
            alert("Warning", "Please enter name to search", Alert.AlertType.WARNING);
            return;
        }

        tblIngredients.setItems(
                FXCollections.observableArrayList(
                        dao.searchbyname(key)
                )
        );

        showallButton.setDisable(false);
    }

    @FXML
    private void showallIngredient(ActionEvent e) {
        loadData();
        namesearchfield.clear();
        showallButton.setDisable(true);
    }

    private void alert(String title, String content, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(content);
        a.showAndWait();
    }

    // =============================
    // 🔔 NOTIFICATION BELL (Facebook style)
    // =============================
    private final Popup notiPopup = new Popup();
    private final ListView<NotiItem> notiListView = new ListView<>();
    private final DateTimeFormatter notiTimeFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private void setupNotificationUI() {
        notiPopup.setAutoHide(true);

        VBox box = new VBox();
        box.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-radius: 12;"
                + "-fx-border-color: #e5e5e5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.18), 18, 0.1, 0, 6);");
        box.setPrefSize(380, 450);

        HBox header = new HBox(10);
        header.setStyle("-fx-padding: 12;");
        Label title = new Label("Notifications");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button markAll = new Button("Mark all read");
        markAll.setStyle("-fx-background-color: transparent; -fx-text-fill: #1877f2; -fx-cursor: hand;");
        markAll.setOnAction(e -> {
            new NotificationDAO().markAllRead();
            loadNotifications();
            refreshBadge();
        });

        header.getChildren().addAll(title, spacer, markAll);

        notiListView.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        notiListView.setPrefSize(356, 390);

        notiListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(NotiItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                VBox v = new VBox(2);

                HBox top = new HBox(8);
                Label t = new Label(item.getTitle());
                t.setStyle("-fx-font-weight: bold; -fx-font-size: 13;");
                Region sp = new Region();
                HBox.setHgrow(sp, javafx.scene.layout.Priority.ALWAYS);

                Label time = new Label(item.getCreatedAt().format(notiTimeFmt));
                time.setStyle("-fx-text-fill: #7a7a7a; -fx-font-size: 11;");

                Circle dot = new Circle(4);
                dot.setFill(Color.web("#1877f2"));
                dot.setVisible(!item.isRead());

                top.getChildren().addAll(t, sp, time, dot);

                Label c = new Label(item.getContent());
                c.setWrapText(true);
                c.setStyle("-fx-text-fill: #222;");

                v.getChildren().addAll(top, c);

                setGraphic(v);

                if (item.isRead()) {
                    setOpacity(0.45);
                    setStyle("-fx-padding: 10; -fx-background-color: transparent;");
                } else {
                    setOpacity(1.0);
                    setStyle("-fx-padding: 10; -fx-background-color: #eef3ff; -fx-background-radius: 10;");
                }
            }
        });

        notiListView.setOnMouseClicked(e -> {
            NotiItem sel = notiListView.getSelectionModel().getSelectedItem();
            if (sel != null && !sel.isRead()) {
                new NotificationDAO().markRead(sel.getId());
                sel.setRead(true);
                notiListView.refresh();
                refreshBadge();
            }
        });

        VBox body = new VBox(notiListView);
        body.setStyle("-fx-padding: 0 12 12 12;");

        box.getChildren().addAll(header, body);
        notiPopup.getContent().setAll(box);
    }

    @FXML
    private void onBellClicked(MouseEvent e) {
        if (notiPopup.isShowing()) {
            notiPopup.hide();
            return;
        }
        loadNotifications();
        Point2D p = bellPane.localToScreen(0, bellPane.getBoundsInLocal().getHeight());
        notiPopup.show(bellPane, p.getX() - 330, p.getY() + 6);
    }

    private void loadNotifications() {
        ObservableList<NotiItem> items = FXCollections.observableArrayList(
                new NotificationDAO().getLatest(30)
        );
        notiListView.setItems(items);
    }

    private void refreshBadge() {
        int unread = new NotificationDAO().countUnread();
        badgeLabel.setText(String.valueOf(unread));
        badgeLabel.setVisible(unread > 0);
    }

    private void applyRolePermission() {
        Employees emp = SessionController.get();
        if (emp == null) {
            return;
        }

        String role = emp.getRole();
        role = role == null ? "" : role.trim().toUpperCase();

        if ("LEADER".equals(role) || "STAFF".equals(role)) {
            hideButton(btnAdd);
            hideButton(btnImport);
            hideButton(btnEdit);

            hideNode(badgeLabel);
            hideNode(btnNoti);
            hideNode(bellPane);
        }
    }

    private void hideButton(Button btn) {
        if (btn == null) {
            return;
        }
        btn.setVisible(false);
        btn.setManaged(false);
    }

    private void hideNode(Node node) {
        if (node == null) {
            return;
        }
        node.setVisible(false);
        node.setManaged(false);
    }

}
