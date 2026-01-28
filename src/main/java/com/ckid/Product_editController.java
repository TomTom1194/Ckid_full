/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.ckid;

import dao.ProductDAO;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Product;

/**
 * FXML Controller class
 *
 * @author fullhouse
 */
public class Product_editController implements Initializable {

    @FXML
    private ImageView productImage;
    @FXML
    private Button btnUploadImage;
    @FXML
    private Label productID;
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

    private final ProductDAO productDAO = new ProductDAO();
    private Product product;
    private String selectedImageName;
    private File selectedImageFile;
    @FXML
    private Button btnCancel;
//    private static final Path UPLOAD_DIR
//            = Paths.get(System.getProperty("user.home"), ".ckid", "uploads");
    @FXML
    private ComboBox<String> cbCategory;

    /**
     * Initializes the controller class.
     */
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
        File file = fc.showOpenDialog(stage);
        if (file == null) {
            return;
        }

        selectedImageFile = file;
        selectedImageName = file.getName();

        productImage.setImage(new Image(file.toURI().toString()));
    }

    @FXML
    private void onSave(ActionEvent event) {
        if (product == null) {
            new Alert(AlertType.ERROR, "Product is null!").show();
            return;
        }

        String id = product.getProduct_id();
        String name = nameproduct.getText() == null ? "" : nameproduct.getText().trim();
        String cate = cbCategory.getValue() == null ? "" : cbCategory.getValue().trim();
        String des = desc.getText() == null ? "" : desc.getText().trim();

        if (name.isEmpty()) {
            new Alert(AlertType.WARNING, "Name cannot be empty").show();
            return;
        }

        if (productDAO.existsByNameExceptId(name, id)) {
            new Alert(AlertType.WARNING, "Product name already exists!").show();
            return;
        }

        BigDecimal m, l;
        try {
            String mTxt = priceM.getText().trim();
            String lTxt = priceL.getText().trim();

            if (mTxt.isEmpty() || lTxt.isEmpty()) {
                new Alert(Alert.AlertType.WARNING,
                        "Please enter price for size (M and L)").show();
                return;
            }

            if (!mTxt.isEmpty()) {
                m = new BigDecimal(mTxt);
                if (m.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } else {
                m = null;
            }

            if (!lTxt.isEmpty()) {
                l = new BigDecimal(lTxt);
                if (l.signum() <= 0) {
                    throw new NumberFormatException();
                }
            } else {
                l = null;
            }

        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Price must be a number greater than 0.").show();

            return;
        }

        product.setName(name);
        product.setCategory(cate);
        product.setDescription(des);

        if (selectedImageFile != null && selectedImageFile.exists()) {
            product.setImage(selectedImageFile.getAbsolutePath()); // giống Product_addController
        }

        boolean okProd = productDAO.updateProduct(product);

        boolean okSize = true;
        if (m != null) {
            okSize &= productDAO.upsertProductSize(id, Product.Size.M, m);
        }
        if (l != null) {
            okSize &= productDAO.upsertProductSize(id, Product.Size.L, l);
        }

        if (okProd && okSize) {
            new Alert(AlertType.INFORMATION, "Save success!").showAndWait();
            ((Stage) btnSave.getScene().getWindow()).close();
        } else {
            new Alert(AlertType.ERROR, "Save failed!").show();
        }
    }

    public void setProduct(Product p) {
        this.product = p;

        productID.setText(p.getProduct_id());
        nameproduct.setText(p.getName());
        cbCategory.setValue(p.getCategory());
        desc.setText(p.getDescription());

        BigDecimal m = p.getPrice(Product.Size.M);
        BigDecimal l = p.getPrice(Product.Size.L);

        priceM.setText(m != null ? m.toPlainString() : "");
        priceL.setText(l != null ? l.toPlainString() : "");

        try {
            String fileName = p.getImage();
            if (fileName == null || fileName.isBlank()) {
                productImage.setImage(null);
                return;
            }

            File f = new File(fileName);
            if (f.exists()) {
                productImage.setImage(new Image(f.toURI().toString(), false));
            } else {
                productImage.setImage(null);
                System.out.println("Missing image: " + f.getAbsolutePath());
            }
        } catch (Exception e) {
            e.printStackTrace();
            productImage.setImage(null);
        }

    }

    @FXML
    private void onCancel(ActionEvent event) {
        ((Stage) btnCancel.getScene().getWindow()).close();
    }

}
