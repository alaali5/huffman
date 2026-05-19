package algoproject2;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class Driver extends Application {

    private File selectedFile;
    private Compress compressor;

    private Label fileNameLabel = new Label("No file selected");
    private Label fileSizeLabel = new Label("");

    @Override
    public void start(Stage stage) {

        /* ================= HEADER ================= */
        Label title = new Label("Huffman Coding");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Lossless Compression using Huffman Algorithm");
        subtitle.setStyle("-fx-text-fill: #F5C0D3;");

        VBox header = new VBox(6, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(25));
        header.setStyle("-fx-background-color: #4A202A;");

        /* ================= FILE CARD ================= */
        VBox fileCard = new VBox(8,
                new Label("Selected File"),
                fileNameLabel,
                fileSizeLabel
        );
        fileCard.setPadding(new Insets(18));
        fileCard.setStyle("""
                -fx-background-color: #83394A;
                -fx-background-radius: 18;
                """);

        fileCard.getChildren().forEach(n ->
                ((Label) n).setStyle("-fx-text-fill: white;"));

        /* ================= BUTTONS ================= */
        Button chooseBtn = createButton("Choose File");
        Button compressBtn = createButton("Compress");
        Button decompressBtn = createButton("Decompress");
        Button statsBtn = createButton("Statistics");
        Button infoBtn = createButton("Compression Info");
        Button headerBtn = createButton("Header");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(20);
        grid.setAlignment(Pos.CENTER);

        grid.add(chooseBtn, 0, 0);
        grid.add(compressBtn, 1, 0);
        grid.add(decompressBtn, 2, 0);
        grid.add(statsBtn, 0, 1);
        grid.add(infoBtn, 1, 1);
        grid.add(headerBtn, 2, 1);

        VBox center = new VBox(35, fileCard, grid);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(40));
        center.setStyle("-fx-background-color: #F5C0D3;");

        BorderPane root = new BorderPane(center);
        root.setTop(header);
        root.setStyle("-fx-background-color: #FCD6E3;");

        stage.setScene(new Scene(root, 900, 620));
        stage.setTitle("Huffman Project");
        stage.show();

        /* ================= ACTIONS ================= */

        chooseBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            File f = chooser.showOpenDialog(stage);

            if (f == null) return;
            if (f.getName().endsWith(".huff")) {
                showError("Invalid File", "You cannot compress a .huff file.");
                return;
            }

            selectedFile = f;
            compressor = null;

            fileNameLabel.setText("File: " + f.getName());
            fileSizeLabel.setText("Size: " + f.length() + " bytes");
        });

        compressBtn.setOnAction(e -> {
            if (selectedFile == null) {
                showError("No File Selected", "Please choose a file to compress.");
                return;
            }
            compressor = new Compress(selectedFile);
            showSuccess("Compression Completed",
                    "The file was compressed successfully.");
        });

        decompressBtn.setOnAction(e -> {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Huffman Files", "*.huff")
            );

            File huff = chooser.showOpenDialog(stage);
            if (huff == null) return;

            new Decompress(huff);
            showSuccess("Decompression Completed",
                    "The file was decompressed successfully.");
        });

        statsBtn.setOnAction(e -> {
            if (compressor == null) {
                showError("Statistics Unavailable",
                        "Please compress a file first to view statistics.");
                return;
            }
            showStatistics(compressor);
        });

        infoBtn.setOnAction(e -> {
            if (compressor == null) {
                showError("Information Unavailable",
                        "Please compress a file first.");
                return;
            }
            showCompressionInfo();
        });

        headerBtn.setOnAction(e -> {
            if (compressor == null) {
                showError("Header Unavailable",
                        "Please compress a file first.");
                return;
            }
            showHeader(compressor);
        });
    }

    /* ================= STATISTICS WINDOW ================= */
    private void showStatistics(Compress comp) {

        TableView<Node> table = new TableView<>();

        TableColumn<Node, Integer> asciiCol = new TableColumn<>("ASCII");
        asciiCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getValue() & 0xFF
                ).asObject()
        );

        TableColumn<Node, Integer> freqCol = new TableColumn<>("Frequency");
        freqCol.setCellValueFactory(new PropertyValueFactory<>("frequency"));

        TableColumn<Node, String> codeCol = new TableColumn<>("Huffman Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("code"));

        TableColumn<Node, Integer> sizeCol = new TableColumn<>("Code Size");
        sizeCol.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleIntegerProperty(
                        cell.getValue().getCode().length()
                ).asObject()
        );

        table.getColumns().addAll(asciiCol, freqCol, codeCol, sizeCol);

        for (Node n : comp.getLeaves()) {
            if (n != null) table.getItems().add(n);
        }

        BorderPane pane = new BorderPane(table);
        pane.setPadding(new Insets(10));
        pane.setStyle("""
            -fx-border-color: #EEAAC3;
            -fx-border-width: 2;
        """);

        Stage stage = new Stage();
        stage.setTitle("Statistics");
        stage.setScene(new Scene(pane, 700, 450));
        stage.show();
    }

    /* ================= INFO & HEADER ================= */

    private void showCompressionInfo() {
        File compressed = new File(
                selectedFile.getPath()
                        .substring(0, selectedFile.getPath().lastIndexOf('.')) + ".huff"
        );

        double ratio = (1 - (double) compressed.length() / selectedFile.length()) * 100;

        showInfo("Compression Info",
                "Original Extension: " + getExt(selectedFile.getName()) +
                "\nOriginal Size: " + selectedFile.length() + " bytes" +
                "\nCompressed Size: " + compressed.length() + " bytes" +
                "\nCompression Ratio: " + String.format("%.2f", ratio) + "%");
    }

    private void showHeader(Compress comp) {
        TextArea area = new TextArea(comp.getHeaderBits());
        area.setWrapText(true);
        area.setStyle("""
                -fx-control-inner-background: #FCD6E3;
                -fx-text-fill: #4A202A;
                """);

        Stage stage = new Stage();
        stage.setScene(new Scene(area, 650, 400));
        stage.setTitle("Header");
        stage.show();
    }

    /* ================= DIALOGS ================= */

    private void showSuccess(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText("✔ Success");
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showError(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(title);
        a.setHeaderText("⚠ Error");
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    /* ================= BUTTON STYLE ================= */

    private Button createButton(String text) {
        Button b = new Button(text);
        b.setPrefWidth(180);
        b.setStyle("""
                -fx-background-color: #E4879E;
                -fx-text-fill: white;
                -fx-background-radius: 18;
                """);
        b.setOnMouseEntered(e ->
                b.setStyle("-fx-background-color: #4A202A; -fx-text-fill: white;"));
        b.setOnMouseExited(e ->
                b.setStyle("-fx-background-color: #E4879E; -fx-text-fill: white;"));
        return b;
    }

    private String getExt(String name) {
        int d = name.lastIndexOf('.');
        return d == -1 ? "" : name.substring(d + 1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
