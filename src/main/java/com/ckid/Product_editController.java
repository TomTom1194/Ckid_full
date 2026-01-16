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
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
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
    @FXML
    private TextField category;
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

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
        String cate = category.getText() == null ? "" : category.getText().trim();
        String des = desc.getText() == null ? "" : desc.getText().trim();

        if (name.isEmpty()) {
            new Alert(AlertType.WARNING, "Name cannot be empty").show();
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
            try {
                Path uploadDir = Path.of(System.getProperty("user.dir"), "uploads");
                Files.createDirectories(uploadDir);

                String original = selectedImageFile.getName();
                String ext = "";
                int dot = original.lastIndexOf('.');
                if (dot >= 0) {
                    ext = original.substring(dot); // .png/.jpg/...
                }

                String savedName = id + "_" + System.currentTimeMillis() + ext;

                Path target = uploadDir.resolve(savedName);
                Files.copy(selectedImageFile.toPath(), target, StandardCopyOption.REPLACE_EXISTING);

                product.setImage(savedName);

            } catch (Exception ex) {
                ex.printStackTrace();
                new Alert(AlertType.ERROR, "Copy image failed!").show();
                return;
            }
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
        category.setText(p.getCategory());
        desc.setText(p.getDescription());

        BigDecimal m = p.getPrice(Product.Size.M);
        BigDecimal l = p.getPrice(Product.Size.L);

        priceM.setText(m != null ? m.toPlainString() : "");
        priceL.setText(l != null ? l.toPlainString() : "");

        try {
            if (p.getImage() != null && !p.getImage().isBlank()) {
                Path imgPath = Path.of(System.getProperty("user.dir"), "uploads", p.getImage());
                if (Files.exists(imgPath)) {
                    productImage.setImage(new Image(imgPath.toUri().toString() + "?t=" + System.currentTimeMillis(), true));
                } else {
                    productImage.setImage(null);
                }
            } else {
                productImage.setImage(null);
            }
        } catch (Exception ignored) {
        }
    }

    @FXML
    private void onCancel(ActionEvent event) {
        ((Stage) btnCancel.getScene().getWindow()).close();
    }

}
