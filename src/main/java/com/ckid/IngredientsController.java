package com.ckid;

import dao.IngredientsDAO;
import model.Ingredients;
import javafx.collections.*;
import javafx.fxml.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;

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
    private TableColumn<Ingredients,Double> colStock;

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


        loadTable();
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

//    @FXML
//    private void handleDelete() {
//        Ingredients i = tblIngredients.getSelectionModel().getSelectedItem();
//        if (i == null) {
//            return;
//        }
//
//        new IngredientsDAO().deleteIngredient(i.getIngredient_id());
//        loadTable();
//    }

    // =============================
    // ✅ NEW: IMPORT / EXPORT POPUP
    // =============================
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
    }

    // =============================
    // ✅ NEW: HISTORY (STACKPANE)
    // =============================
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
}
