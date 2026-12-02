package com.vacuum.sim.controller;

import com.vacuum.sim.model.*;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.effect.BlendMode;
import javafx.util.Duration;

// YENİ EKLENEN SES KÜTÜPHANELERİ
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class HelloController {
    @FXML private ChoiceBox<String> cbOdaDuzeni;
    @FXML private Slider sliderHiz;
    @FXML private Label lblHizDeger, lblKonum, lblYon, lblBataryaYuzde;
    @FXML private ProgressBar pbBatarya;
    @FXML private GridPane roomGrid;
    @FXML private ToggleGroup tgKirTuru, tgAlgoritma;

    @FXML private Label lblToplamAlan, lblTemizlenenAlan, lblKalanAlan, lblGecenSure;

    @FXML private Button btnKirEkle, btnMobilyaEkle, btnMobilyaSil;
    @FXML private ChoiceBox<String> cbMobilyaSecimi;

    private Room room;
    private Robot robot;

    private Timeline simulationLoop;
    private Timeline clockLoop;
    private int toplamSaniye = 0;

    private boolean kirEklemeModuActive = false;
    private boolean mobilyaEklemeModuActive = false;
    private boolean mobilyaSilmeModuActive = false;

    private final int CELL_SIZE = 40;
    private DirtType secilenAktifKirTuru = DirtType.DUST;

    private Map<String, Image> furnitureImages = new HashMap<>();
    private String[][] furnitureTypeMap = new String[20][14];
    private int[][] furnitureWidthMap = new int[20][14];
    private int[][] furnitureHeightMap = new int[20][14];

    private StackPane[][] cellPanes = new StackPane[20][14];
    private final Random rand = new Random();
    private Image robotGorseli;


    private Clip temizlikSesi;

    @FXML
    public void initialize() {

        try {
            URL soundUrl = getClass().getResource("/sounds/temizlik.wav");
            if (soundUrl == null) {
                System.out.println("KİRİTİK HATA: URL null döndü! Java dosyayı klasörde göremiyor.");
            } else {
                System.out.println("Başarılı 1: Ses dosyası yolu bulundu -> " + soundUrl);
                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundUrl);
                System.out.println("Başarılı 2: Ses dosyası Java tarafından okundu!");
                temizlikSesi = AudioSystem.getClip();
                temizlikSesi.open(audioIn);
                System.out.println("Başarılı 3: Ses klibi belleğe yüklendi ve çalmaya hazır!");
            }
        } catch (Exception e) {
            System.out.println("SES YÜKLENİRKEN İSTİSNA (HATA) OLUŞTU:");
            e.printStackTrace(); // Hatanın tam sebebini kırmızı yazıyla konsola basar
        }


        loadFurnitureImage("Sola Dönük Berjer", "/com/vacuum/sim/images/solakanepe.png");
        loadFurnitureImage("Sağa Dönük Berjer", "/com/vacuum/sim/images/sagakanepe.png");
        loadFurnitureImage("Büyük Kanepe", "/com/vacuum/sim/images/kanepeson.png");
        loadFurnitureImage("Orta Sehpa / Masa", "/com/vacuum/sim/images/masa.png");
        loadFurnitureImage("Yemek Masası & Sandalye", "/com/vacuum/sim/images/masasandalye.png");
        loadFurnitureImage("Konsol / Kitaplık", "/com/vacuum/sim/images/kitaplık.png");
        loadFurnitureImage("Saksı Bitkisi", "/com/vacuum/sim/images/saksi.png");

        loadFurnitureImage("Çift Kişilik Yatak", "/com/vacuum/sim/images/yatak.png");
        loadFurnitureImage("Gardırop", "/com/vacuum/sim/images/gardirop.png");
        loadFurnitureImage("Komodin", "/com/vacuum/sim/images/komodin.png");
        loadFurnitureImage("Makyaj Masası", "/com/vacuum/sim/images/makyaj_masasi.png");

        loadFurnitureImage("DUST_IMG", "/com/vacuum/sim/images/toz.png");
        loadFurnitureImage("LIQUID_IMG", "/com/vacuum/sim/images/sivi.png");
        loadFurnitureImage("STAIN_IMG", "/com/vacuum/sim/images/leke.png");

        try {
            robotGorseli = new Image(getClass().getResourceAsStream("/com/vacuum/sim/images/robot.png"));
        } catch (Exception e) {
            System.out.println("Robot resmi yüklenemedi!");
        }

        room = new Room(20, 14, "Salon");

        if (cbMobilyaSecimi != null) {
            cbMobilyaSecimi.getItems().clear();
            cbMobilyaSecimi.getItems().addAll(
                    "Sola Dönük Berjer", "Sağa Dönük Berjer", "Büyük Kanepe", "Orta Sehpa / Masa",
                    "Yemek Masası & Sandalye", "Konsol / Kitaplık", "Saksı Bitkisi",
                    "Çift Kişilik Yatak", "Gardırop", "Komodin", "Makyaj Masası"
            );
            cbMobilyaSecimi.setValue("Büyük Kanepe"); // Varsayılan seçim
            cbMobilyaSecimi.setStyle("-fx-background-color: #ffffff; -fx-border-color: #bdc3c7; -fx-border-radius: 3; -fx-background-radius: 3; -fx-font-weight: bold;");
        }

        if (sliderHiz != null && lblHizDeger != null) {
            sliderHiz.valueProperty().addListener((obs, oldVal, newVal) -> {
                lblHizDeger.setText(String.format("%.1fx", newVal));
                if (simulationLoop != null) simulationLoop.setRate(newVal.doubleValue());
            });
        }

        if (tgKirTuru != null) {
            tgKirTuru.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
                updateToggleButtonStyles();
                if (newToggle != null) {
                    ToggleButton selectedBtn = (ToggleButton) newToggle;
                    String btnText = selectedBtn.getText().toLowerCase();
                    if (btnText.contains("toz")) secilenAktifKirTuru = DirtType.DUST;
                    else if (btnText.contains("sıvı") || btnText.contains("sivi")) secilenAktifKirTuru = DirtType.LIQUID;
                    else if (btnText.contains("leke")) secilenAktifKirTuru = DirtType.STAIN;
                }
            });
        }

        if (cbOdaDuzeni != null) {
            cbOdaDuzeni.getItems().clear();
            cbOdaDuzeni.getItems().addAll("Salon", "Yatak Odası");
            cbOdaDuzeni.setValue("Salon");

            cbOdaDuzeni.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal != null) changeRoom(newVal);
            });
        }

        changeRoom("Salon");
    }

    private void changeRoom(String odaAdi) {
        if (simulationLoop != null) simulationLoop.stop();
        if (clockLoop != null) clockLoop.stop();

        toplamSaniye = 0;
        furnitureTypeMap = new String[20][14];
        furnitureWidthMap = new int[20][14];
        furnitureHeightMap = new int[20][14];

        room = new Room(20, 14, odaAdi);

        if ("Yatak Odası".equals(odaAdi)) {
            setupYatakOdasi();
        } else {
            setupSalon();
        }

        setupGridStructure();
        updateRoomUI();
        updateUIFields();
        updateToggleButtonStyles();
    }
    private void setupSalon() {
        room.setChargingStation(1, 12);
        robot = new Robot(1, 12);

        addDefaultFurnitureBlock(7, 1, 6, 3, "Büyük Kanepe");
        addDefaultFurnitureBlock(4, 4, 3, 3, "Sağa Dönük Berjer");
        addDefaultFurnitureBlock(13, 4, 3, 3, "Sola Dönük Berjer");
        addDefaultFurnitureBlock(8, 5, 4, 2, "Orta Sehpa / Masa");
        addDefaultFurnitureBlock(14, 9, 4, 4, "Yemek Masası & Sandalye");
        addDefaultFurnitureBlock(7, 12, 5, 1, "Konsol / Kitaplık");
        addDefaultFurnitureBlock(18, 1, 1, 4, "Konsol / Kitaplık");
        addDefaultFurnitureBlock(1, 1, 1, 1, "Saksı Bitkisi");
        addDefaultFurnitureBlock(18, 12, 1, 1, "Saksı Bitkisi");

        setRoomDirt(2, 8, DirtType.DUST);
        setRoomDirt(12, 8, DirtType.DUST);
        setRoomDirt(17, 12, DirtType.DUST);
        setRoomDirt(3, 10, DirtType.LIQUID);
        setRoomDirt(10, 9, DirtType.LIQUID);
        setRoomDirt(15, 6, DirtType.LIQUID);
        setRoomDirt(5, 11, DirtType.STAIN);
        setRoomDirt(10, 11, DirtType.STAIN);
        setRoomDirt(16, 12, DirtType.STAIN);
    }
    private void setupYatakOdasi() {
        room.setChargingStation(1, 1);
        robot = new Robot(1, 1);

        addDefaultFurnitureBlock(4, 1, 3, 2, "Makyaj Masası");
        addDefaultFurnitureBlock(13, 1, 5, 2, "Gardırop");
        addDefaultFurnitureBlock(8, 5, 5, 6, "Çift Kişilik Yatak");
        addDefaultFurnitureBlock(5, 5, 2, 2, "Komodin");
        addDefaultFurnitureBlock(14, 5, 2, 2, "Komodin");
        addDefaultFurnitureBlock(18, 12, 1, 1, "Saksı Bitkisi");


        setRoomDirt(2, 4, DirtType.DUST);
        setRoomDirt(10, 3, DirtType.DUST);
        setRoomDirt(16, 7, DirtType.LIQUID);
        setRoomDirt(4, 12, DirtType.STAIN);
        setRoomDirt(15, 10, DirtType.STAIN);
    }
    private void loadFurnitureImage(String key, String path) {
        try {
            java.io.InputStream stream = getClass().getResourceAsStream(path);
            if (stream != null) furnitureImages.put(key, new Image(stream));
        } catch (Exception e) {}
    }

    private void setRoomDirt(int x, int y, DirtType type) {
        if (x >= 0 && x < 20 && y >= 0 && y < 14) {
            Cell c = room.getCell(x, y);
            if (c != null && !c.hasObstacle()) c.setDirt(type);
        }
    }

    private void addDefaultFurnitureBlock(int startX, int startY, int w, int h, String type) {
        if (startX + w <= 20 && startY + h <= 14) {
            furnitureTypeMap[startX][startY] = type;
            furnitureWidthMap[startX][startY] = w;
            furnitureHeightMap[startX][startY] = h;

            for (int i = startX; i < startX + w; i++) {
                for (int j = startY; j < startY + h; j++) {
                    Cell c = room.getCell(i, j);
                    if (c != null && !(i == room.getStationX() && j == room.getStationY())) {
                        c.setObstacle(true, type);
                        c.setDirt(DirtType.NONE);
                    }
                }
            }
        }
    }

    private void setupGridStructure() {
        if (roomGrid == null) return;
        roomGrid.getChildren().clear();

        roomGrid.setStyle("-fx-background-color: #1e272e;");

        Pane floorPane = new Pane();
        floorPane.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        try {
            java.net.URL bgUrl = getClass().getResource("/com/vacuum/sim/images/kocazemin.jpg");
            if (bgUrl == null) bgUrl = getClass().getResource("/com/vacuum/sim/images/kocazemin.png");

            if (bgUrl != null) {
                floorPane.setStyle(
                        "-fx-background-image: url('" + bgUrl.toExternalForm() + "'); " +
                                "-fx-background-size: 100% 100%; " +
                                "-fx-background-position: center center;"
                );
            }
        } catch (Exception e) {}

        roomGrid.add(floorPane, 2, 2);
        GridPane.setColumnSpan(floorPane, room.getWidth() - 2);
        GridPane.setRowSpan(floorPane, room.getHeight() - 2);

        for (int x = 0; x < room.getWidth(); x++) {
            Label lblNum = new Label(String.valueOf(x));
            lblNum.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center;");
            roomGrid.add(lblNum, x + 1, 0);
        }

        for (int y = 0; y < room.getHeight(); y++) {
            Label lblRowNum = new Label(String.valueOf(y));
            lblRowNum.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center-right; -fx-padding: 0 10 0 0;");
            roomGrid.add(lblRowNum, 0, y + 1);
        }

        for (int x = 0; x < room.getWidth(); x++) {
            for (int y = 0; y < room.getHeight(); y++) {
                StackPane cellPane = new StackPane();
                cellPane.setPrefSize(CELL_SIZE, CELL_SIZE);
                cellPane.setMaxSize(CELL_SIZE, CELL_SIZE);
                cellPane.setMinSize(CELL_SIZE, CELL_SIZE);

                final int cx = x; final int cy = y;
                cellPane.setOnMouseClicked(e -> handleCellClick(cx, cy));

                if (x == 0 || x == room.getWidth() - 1 || y == 0 || y == room.getHeight() - 1) {
                    cellPane.setStyle("-fx-background-color: transparent;");
                } else {
                    cellPane.setStyle(
                            "-fx-background-color: transparent; " +
                                    "-fx-border-color: rgba(0, 0, 0, 0.05); " +
                                    "-fx-border-width: 0.5px;"
                    );
                }

                roomGrid.add(cellPane, x + 1, y + 1);
                cellPanes[x][y] = cellPane;
            }
        }
    }

    private void updateRoomUI() {
        if (roomGrid == null) return;

        roomGrid.getChildren().removeIf(node -> node instanceof ImageView || node instanceof Label && !((Label)node).getText().matches("\\d+"));

        for (int x = 0; x < room.getWidth(); x++) {
            for (int y = 0; y < room.getHeight(); y++) {
                StackPane pane = cellPanes[x][y];
                if (pane == null) continue;
                pane.getChildren().clear();

                Cell cell = room.getCell(x, y);

                if (x == 0 || x == room.getWidth() - 1 || y == 0 || y == room.getHeight() - 1) {
                    String imagePath = null;
                    if (x == 0 && y == 0) imagePath = "/com/vacuum/sim/images/solkenar.png";
                    else if (x == room.getWidth() - 1 && y == 0) imagePath = "/com/vacuum/sim/images/sagkenar.png";
                    else if (x == 0 && y == room.getHeight() - 1) imagePath = "/com/vacuum/sim/images/solaltkenar.png";
                    else if (x == room.getWidth() - 1 && y == room.getHeight() - 1) imagePath = "/com/vacuum/sim/images/sagaltkenar.png";
                    else if (y == 0) imagePath = "/com/vacuum/sim/images/ustdevam.png";
                    else if (y == room.getHeight() - 1) imagePath = "/com/vacuum/sim/images/altdevam.png";
                    else if (x == 0 || x == room.getWidth() - 1) imagePath = "/com/vacuum/sim/images/orta.png";

                    if (imagePath != null) {
                        try {
                            ImageView wallView = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
                            wallView.setFitWidth(CELL_SIZE + 1.5);
                            wallView.setFitHeight(CELL_SIZE + 1.5);
                            pane.getChildren().add(wallView);
                        } catch (Exception e) {}
                    }
                }

                if (x == room.getStationX() && y == room.getStationY()) {
                    Label stLabel = new Label("⚡");
                    stLabel.setPrefSize(CELL_SIZE, CELL_SIZE);
                    stLabel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    stLabel.setAlignment(Pos.CENTER);
                    stLabel.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold; -fx-background-color: rgba(46, 204, 113, 0.85); -fx-background-radius: 8;");
                    pane.getChildren().add(stLabel);
                }

                if (cell.getDirt() != DirtType.NONE) {
                    String imgKey = (cell.getDirt() == DirtType.DUST) ? "DUST_IMG" : (cell.getDirt() == DirtType.LIQUID) ? "LIQUID_IMG" : "STAIN_IMG";
                    Image dirtImg = furnitureImages.get(imgKey);
                    if(dirtImg != null){
                        ImageView dirtView = new ImageView(dirtImg);
                        dirtView.setFitWidth(CELL_SIZE - 2);
                        dirtView.setFitHeight(CELL_SIZE - 2);
                        dirtView.setBlendMode(BlendMode.MULTIPLY);
                        pane.getChildren().add(dirtView);
                    }
                }

                if (x == robot.getX() && y == robot.getY() && robotGorseli != null) {
                    ImageView robotView = new ImageView(robotGorseli);
                    robotView.setFitWidth(CELL_SIZE - 4);
                    robotView.setFitHeight(CELL_SIZE - 4);
                    double angle = 0;
                    if(robot.getDirection() == Direction.NORTH) angle = 0;
                    else if(robot.getDirection() == Direction.EAST) angle = 90;
                    else if(robot.getDirection() == Direction.SOUTH) angle = 180;
                    else if(robot.getDirection() == Direction.WEST) angle = 270;

                    robotView.setRotate(angle);
                    pane.getChildren().add(robotView);
                }
            }
        }

        for (int x = 0; x < room.getWidth(); x++) {
            for (int y = 0; y < room.getHeight(); y++) {
                if (furnitureTypeMap[x][y] != null) {
                    Image img = furnitureImages.get(furnitureTypeMap[x][y]);
                    if (img != null) {
                        ImageView imgView = new ImageView(img);
                        imgView.setFitWidth(furnitureWidthMap[x][y] * CELL_SIZE);
                        imgView.setFitHeight(furnitureHeightMap[x][y] * CELL_SIZE);
                        imgView.setMouseTransparent(true);
                        imgView.setBlendMode(BlendMode.SRC_OVER);

                        roomGrid.add(imgView, x + 1, y + 1);
                        GridPane.setColumnSpan(imgView, furnitureWidthMap[x][y]);
                        GridPane.setRowSpan(imgView, furnitureHeightMap[x][y]);
                    }
                }
            }
        }
    }

    private void handleCellClick(int cx, int cy) {
        if (cx == room.getStationX() && cy == room.getStationY()) return;
        Cell cell = room.getCell(cx, cy);
        if (cell == null) return;

        if (kirEklemeModuActive) {
            if (!cell.hasObstacle()) {
                cell.setDirt(secilenAktifKirTuru);
                cell.setCleaned(false);
            }
        } else if (mobilyaEklemeModuActive) {
            String secilenMobilya = cbMobilyaSecimi.getValue();
            int genislik = 1; int yukseklik = 1;

            switch (secilenMobilya) {
                case "Büyük Kanepe" -> { genislik = 6; yukseklik = 3; }
                case "Sola Dönük Berjer" -> { genislik = 3; yukseklik = 3; }
                case "Sağa Dönük Berjer" -> { genislik = 3; yukseklik = 3; }
                case "Orta Sehpa / Masa" -> { genislik = 4; yukseklik = 2; }
                case "Yemek Masası & Sandalye" -> { genislik = 4; yukseklik = 4; }
                case "Konsol / Kitaplık" -> { genislik = 3; yukseklik = 3; }
                case "Saksı Bitkisi" -> { genislik = 1; yukseklik = 1; }
                case "Çift Kişilik Yatak" -> { genislik = 5; yukseklik = 6; }
                case "Gardırop" -> { genislik = 5; yukseklik = 2; }
                case "Komodin" -> { genislik = 2; yukseklik = 2; }
                case "Makyaj Masası" -> { genislik = 3; yukseklik = 3; }
            }

            boolean alanMusait = true;
            for (int i = cx; i < cx + genislik; i++) {
                for (int j = cy; j < cy + yukseklik; j++) {
                    if (!room.isValidCoordinate(i, j) || room.getCell(i, j).hasObstacle() || (i == robot.getX() && j == robot.getY())) {
                        alanMusait = false;
                        break;
                    }
                }
            }

            if (alanMusait) addDefaultFurnitureBlock(cx, cy, genislik, yukseklik, secilenMobilya);
        } else if (mobilyaSilmeModuActive) {
            for (int i = 0; i < room.getWidth(); i++) {
                for (int j = 0; j < room.getHeight(); j++) {
                    if (furnitureTypeMap[i][j] != null) {
                        int w = furnitureWidthMap[i][j];
                        int h = furnitureHeightMap[i][j];

                        if (cx >= i && cx < i + w && cy >= j && cy < j + h) {
                            furnitureTypeMap[i][j] = null;
                            furnitureWidthMap[i][j] = 0;
                            furnitureHeightMap[i][j] = 0;
                            for (int m = i; m < i + w; m++) {
                                for (int n = j; n < j + h; n++) {
                                    Cell c = room.getCell(m, n);
                                    if (c != null) {
                                        c.setObstacle(false, "none");
                                    }
                                }
                            }
                            updateRoomUI();
                            updateUIFields();
                            return;
                        }
                    }
                }
            }
        }
        updateRoomUI();
        updateUIFields();
    }

    private void updateToggleButtonStyles() {
        if (tgKirTuru == null) return;
        for (javafx.scene.control.Toggle toggle : tgKirTuru.getToggles()) {
            ToggleButton btn = (ToggleButton) toggle;
            if (btn.isSelected() && kirEklemeModuActive) {
                String btnText = btn.getText().toLowerCase();
                if (btnText.contains("toz")) btn.setStyle("-fx-background-color: #d35400; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-color: #e67e22;");
                else if (btnText.contains("sıvı") || btnText.contains("sivi")) btn.setStyle("-fx-background-color: #2980b9; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-color: #3498db;");
                else if (btnText.contains("leke")) btn.setStyle("-fx-background-color: #8e44ad; -fx-text-fill: white; -fx-font-weight: bold; -fx-border-color: #9b59b6;");
            } else {
                btn.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white; -fx-font-weight: normal;");
            }
        }
    }

    @FXML private void handleKirEkle() {
        kirEklemeModuActive = !kirEklemeModuActive;
        mobilyaEklemeModuActive = false; mobilyaSilmeModuActive = false;
        if (kirEklemeModuActive) btnKirEkle.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        else btnKirEkle.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        if (btnMobilyaEkle != null) btnMobilyaEkle.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        if (btnMobilyaSil != null) btnMobilyaSil.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        updateToggleButtonStyles();
    }

    @FXML private void handleMobilyaEkle() {
        mobilyaEklemeModuActive = !mobilyaEklemeModuActive;
        kirEklemeModuActive = false; mobilyaSilmeModuActive = false;
        if (mobilyaEklemeModuActive) btnMobilyaEkle.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold;");
        else btnMobilyaEkle.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        if (btnKirEkle != null) btnKirEkle.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        if (btnMobilyaSil != null) btnMobilyaSil.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        updateToggleButtonStyles();
    }

    @FXML private void handleMobilyaSil() {
        mobilyaSilmeModuActive = !mobilyaSilmeModuActive;
        kirEklemeModuActive = false; mobilyaEklemeModuActive = false;
        if (mobilyaSilmeModuActive) btnMobilyaSil.setStyle("-fx-background-color: #c0392b; -fx-text-fill: white; -fx-font-weight: bold;");
        else btnMobilyaSil.setStyle("-fx-background-color: #e67e22; -fx-text-fill: white;");
        if (btnKirEkle != null) btnKirEkle.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        if (btnMobilyaEkle != null) btnMobilyaEkle.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        updateToggleButtonStyles();
    }

    private int countTotalDirt() {
        int count = 0;
        for (int x = 0; x < room.getWidth(); x++) {
            for (int y = 0; y < room.getHeight(); y++) {
                Cell c = room.getCell(x, y);
                if (c != null && c.getDirt() != DirtType.NONE) {
                    count++;
                }
            }
        }
        return count;
    }

    private void playCleaningSound() {
        if (temizlikSesi != null) {
            temizlikSesi.stop();              // Varsa durdur
            temizlikSesi.setFramePosition(0); // Başa sar
            temizlikSesi.start();             // Sesi oynat

            javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.millis(500));
            pause.setOnFinished(e -> temizlikSesi.stop());
            pause.play();
        }
    }

     @FXML
    private void handleBaslat() {

        if (robot != null && robot.getCleaningStrategy() == null && !robot.isReturningToStation()) {
            robot.setCleaningStrategy(new RandomCleaning());
        }

        if (simulationLoop != null) {
            simulationLoop.play();
            if (clockLoop != null) clockLoop.play();
            return;
        }

        simulationLoop = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {

            if (robot.getBatteryLevel() <= 15.0 && !(robot.getCleaningStrategy() instanceof GoToStation)) {
                System.out.println("[SİSTEM] Batarya %15'in altında! İstasyona dönülüyor...");
                robot.setCleaningStrategy(new GoToStation());

                if (tgAlgoritma != null && tgAlgoritma.getSelectedToggle() != null) {
                    tgAlgoritma.getSelectedToggle().setSelected(false);
                }
            }
            else if (tgAlgoritma != null && tgAlgoritma.getSelectedToggle() != null && !robot.isReturningToStation()) {
                RadioButton selectedRadio = (RadioButton) tgAlgoritma.getSelectedToggle();
                String algoText = selectedRadio.getText();

                if (algoText.contains("Rastgele") && !(robot.getCleaningStrategy() instanceof RandomCleaning)) {
                    robot.setCleaningStrategy(new RandomCleaning());
                } else if (algoText.contains("Spiral") && !(robot.getCleaningStrategy() instanceof SpiralCleaning)) {
                    robot.setCleaningStrategy(new SpiralCleaning());
                } else if (algoText.contains("Duvar Takip") && !(robot.getCleaningStrategy() instanceof WallFollowerCleaning)) {
                    robot.setCleaningStrategy(new WallFollowerCleaning());
                }
            }

            else if (!robot.isReturningToStation() && robot.getCleaningStrategy() == null) {
                robot.setCleaningStrategy(new RandomCleaning());
            }



            int kirSayisiOnce = countTotalDirt();

            robot.step(room);

            int kirSayisiSonra = countTotalDirt();

            if (kirSayisiOnce > kirSayisiSonra) {
                System.out.println("----- ROBOT BİR KİRİ SİLDİ! -----");
                if (temizlikSesi != null) {
                    System.out.println(">> Ses çalma komutu gönderiliyor...");
                    playCleaningSound();
                } else {
                    System.out.println(">> HATA: Ses çalınamıyor çünkü temizlikSesi objesi boş (null) kalmış!");
                }
            }

            updateRoomUI();
            updateUIFields();
        }));
        simulationLoop.setCycleCount(Timeline.INDEFINITE);

        clockLoop = new Timeline(new KeyFrame(Duration.seconds(1.0), event -> {
            toplamSaniye++;
            updateUIFields();
        }));
        clockLoop.setCycleCount(Timeline.INDEFINITE);

        if (sliderHiz != null) simulationLoop.setRate(sliderHiz.getValue());
        simulationLoop.play();
        clockLoop.play();
    }

    @FXML private void handleDuraklat() {
        if (simulationLoop != null) simulationLoop.pause();
        if (clockLoop != null) clockLoop.pause();
    }

    @FXML private void handleSifirla() {
        String seciliOda = cbOdaDuzeni.getValue();
        if (seciliOda == null) seciliOda = "Salon";
        changeRoom(seciliOda);
    }

    @FXML private void handleIstasyonaDon() {
        if (robot != null) {
            robot.setReturningToStation(true);
            robot.setCleaningStrategy(new GoToStation());

            if (tgAlgoritma != null && tgAlgoritma.getSelectedToggle() != null) {
                tgAlgoritma.getSelectedToggle().setSelected(false);
            }

            if (simulationLoop != null) simulationLoop.play();
            if (clockLoop != null) clockLoop.play();
        }
    }
    private void updateUIFields() {
        if (lblKonum != null) lblKonum.setText(String.format("(%d, %d)", robot.getX(), robot.getY()));
        if (lblYon != null) lblYon.setText(robot.getDirection().toString());
        if (lblBataryaYuzde != null && pbBatarya != null) {
            double lvl = robot.getBatteryLevel();
            lblBataryaYuzde.setText(String.format("%.0f%%", lvl));
            pbBatarya.setProgress(lvl / 100.0);
        }

        int temizHücreSayisi = 0;
        int toplamYurunebilirHücre = 0;

        for (int x = 0; x < room.getWidth(); x++) {
            for (int y = 0; y < room.getHeight(); y++) {
                boolean isWallOrFurniture = (x == 0 || x == room.getWidth() - 1 || y == 0 || y == room.getHeight() - 1 || room.getCell(x, y).hasObstacle());
                if (!isWallOrFurniture) {
                    toplamYurunebilirHücre++;
                    if (room.getCell(x, y).isCleaned()) temizHücreSayisi++;
                }
            }
        }

        if (lblToplamAlan != null) lblToplamAlan.setText(toplamYurunebilirHücre + " m²");

        if (toplamYurunebilirHücre > 0) {
            int yuzde = (temizHücreSayisi * 100) / toplamYurunebilirHücre;
            if (lblTemizlenenAlan != null) lblTemizlenenAlan.setText(String.format("%d m² (%d%%)", temizHücreSayisi, yuzde));
            if (lblKalanAlan != null) lblKalanAlan.setText(String.format("%d m² (%d%%)", (toplamYurunebilirHücre - temizHücreSayisi), (100 - yuzde)));
        }

        int dk = toplamSaniye / 60;
        int sn = toplamSaniye % 60;
        if (lblGecenSure != null) lblGecenSure.setText(String.format("%02d:%02d", dk, sn));
    }
}