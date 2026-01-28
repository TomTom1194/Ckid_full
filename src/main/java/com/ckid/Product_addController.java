package com.ckid;

import dao.ProductDAO;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Product;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;

public class Product_addController implements Initializable {

    @FXML
    private ImageView productImage;
    @FXML
    private Button btnUploadImage;

//    @FXML
//    private TextField proID;
    @FXML
    private TextField nameproduct;
//    private TextField category;
    @FXML
    private TextArea desc;
    @FXML
    private TextField priceM;
    @FXML
    private TextField priceL;

    @FXML
    private Button btnSave;
    @FXML
    private Button btnCancel;

    private final ProductDAO productDAO = new ProductDAO();

    private File selectedImageFile; // file người dùng chọn
    @FXML
    private ComboBox<String> cbCategory;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbCategory.setItems(FXCollections.observableArrayList(
                "MILK TEA", "COFFEE", "JUICE", "SMOOTHIE", "CAKE", "SNACK"
        ));
        cbCategory.setEditable(false);
    }

    @FXML
    private void onUploadImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose image");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );

        Stage stage = (Stage) btnUploadImage.getScene().getWindow();
        File f = fc.showOpenDialog(stage);
        if (f == null) {
            return;
        }

        selectedImageFile = f;

        try {
            productImage.setImage(new Image(f.toURI().toString(), true)); // preview
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(AlertType.ERROR, "Cannot preview this image!").show();
        }
    }

    @FXML
    private void onSave(ActionEvent event) {

        // 1) Validate category bắt buộc
        String cate = cbCategory.getValue() == null ? "" : cbCategory.getValue().trim();
        if (cate.isEmpty()) {
            new Alert(AlertType.WARNING, "Please choose a category!").show();
            return;
        }

        // 2) Validate name/desc/price như bạn đang làm
        String name = nameproduct.getText() == null ? "" : nameproduct.getText().trim();

        String des = desc.getText() == null ? "" : desc.getText().trim();

        if (name.isEmpty()) {
            new Alert(AlertType.WARNING, "Name cannot be empty").show();
            return;
        }

        if (productDAO.existsByName(name)) {
            new Alert(Alert.AlertType.WARNING, "Product name already exists! Please choose another name.").show();
            return;
        }

        BigDecimal m, l;
        try {
            String mTxt = priceM.getText() == null ? "" : priceM.getText().trim();
            String lTxt = priceL.getText() == null ? "" : priceL.getText().trim();

            if (mTxt.isEmpty() || lTxt.isEmpty()) {
                new Alert(AlertType.WARNING, "Please enter price for size (M and L)").show();
                return;
            }

            m = new BigDecimal(mTxt);
            l = new BigDecimal(lTxt);

            if (m.signum() <= 0 || l.signum() <= 0) {
                throw new NumberFormatException();
            }

        } catch (Exception e) {
            new Alert(AlertType.ERROR, "Price must be a number greater than 0.").show();
            return;
        }

        String prefix = categoryPrefix(cate);
        if (prefix.isEmpty()) {
            new Alert(AlertType.ERROR, "Category prefix not configured!").show();
            return;
        }

        int next = productDAO.getNextProductNumber(prefix);
        String id = prefix + String.format("%03d", next);   // MI001, CO014...

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirm");
        confirm.setHeaderText("Add product?");
        confirm.setContentText(id + " - " + name + " (" + cate + ")");

        Optional<ButtonType> rs = confirm.showAndWait();
        if (rs.isEmpty() || rs.get() != ButtonType.OK) {
            return;
        }

        Product p = new Product(id, name, null, cate, des);

        if (selectedImageFile != null && selectedImageFile.exists()) {
            p.setImage(selectedImageFile.getAbsolutePath()); 
        }

        // 6) Insert product + size
        boolean ok = productDAO.addProduct(p);
        if (!ok) {
            new Alert(AlertType.ERROR, "Add product failed!").show();
            return;
        }

        boolean okSize = true;
        okSize &= productDAO.upsertProductSize(id, Product.Size.M, m);
        okSize &= productDAO.upsertProductSize(id, Product.Size.L, l);

        if (okSize) {
            new Alert(AlertType.INFORMATION, "Add product successful!\nProduct ID: " + id).showAndWait();
        } else {
            new Alert(AlertType.WARNING, "Product added, but saving sizes failed!\nProduct ID: " + id).showAndWait();
        }

        ((Stage) btnSave.getScene().getWindow()).close();
    }

    @FXML
    private void onCancel(ActionEvent event) {
        ((Stage) btnCancel.getScene().getWindow()).close();
    }

    private String categoryPrefix(String category) {
        if (category == null) {
            return "";
        }

        String c = category.trim().toUpperCase();
        switch (c) {
            case "MILK TEA":
                return "MI";
            case "COFFEE":
                return "CO";
            case "JUICE":
                return "JU";
            case "SMOOTHIE":
                return "SM";
            case "CAKE":
                return "CA";
            case "SNACK":
                return "SN";
            default:
                return "";
        }
    }

}
