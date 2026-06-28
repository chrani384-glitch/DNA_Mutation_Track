package com.dnamutation.controller;

import com.dnamutation.model.MutationResult;
import com.dnamutation.service.ApiService;
import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

import java.io.*;
import java.net.URL;
import java.util.*;

public class MainController implements Initializable {

    @FXML private Label   backendStatusLabel;
    @FXML private TextArea seq1Input;
    @FXML private TextArea seq2Input;
    @FXML private Button  analyzeButton;
    @FXML private Button  clearButton;
    @FXML private Button  exportButton;
    @FXML private Button  sampleButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label   statusLabel;

    @FXML private Label labelTotal;
    @FXML private Label labelSubs;
    @FXML private Label labelIns;
    @FXML private Label labelDel;
    @FXML private Label labelSimilarity;
    @FXML private Label labelSyn;
    @FXML private Label labelMis;
    @FXML private Label labelNon;

    @FXML private TableView<MutationResult>              resultsTable;
    @FXML private TableColumn<MutationResult, Integer>   colPosition;
    @FXML private TableColumn<MutationResult, String>    colType;
    @FXML private TableColumn<MutationResult, String>    colRefBase;
    @FXML private TableColumn<MutationResult, String>    colMutBase;
    @FXML private TableColumn<MutationResult, String>    colRefCodon;
    @FXML private TableColumn<MutationResult, String>    colMutCodon;
    @FXML private TableColumn<MutationResult, String>    colRefAa;
    @FXML private TableColumn<MutationResult, String>    colMutAa;
    @FXML private TableColumn<MutationResult, String>    colClass;
    @FXML private TableColumn<MutationResult, String>    colDesc;

    @FXML private BarChart<String, Number> mutationChart;
    @FXML private CategoryAxis             chartXAxis;
    @FXML private NumberAxis               chartYAxis;
    @FXML private PieChart                 mutationPie;

    @FXML private TextArea seq1Display;
    @FXML private TextArea seq2Display;
    @FXML private TextArea diffDisplay;

    private final ApiService apiService = new ApiService();
    private final ObservableList<MutationResult> results = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        setupCharts();
        checkBackend();
    }

    private void setupTable() {
        colPosition.setCellValueFactory(new PropertyValueFactory<>("position"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colRefBase.setCellValueFactory(new PropertyValueFactory<>("refBase"));
        colMutBase.setCellValueFactory(new PropertyValueFactory<>("mutBase"));
        colRefCodon.setCellValueFactory(new PropertyValueFactory<>("refCodon"));
        colMutCodon.setCellValueFactory(new PropertyValueFactory<>("mutCodon"));
        colRefAa.setCellValueFactory(new PropertyValueFactory<>("refAa"));
        colMutAa.setCellValueFactory(new PropertyValueFactory<>("mutAa"));
        colClass.setCellValueFactory(new PropertyValueFactory<>("classification"));
        colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));

        colClass.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(val);
                setStyle(switch (val) {
                    case "Synonymous"  -> "-fx-text-fill: #00e676; -fx-font-weight: bold;";
                    case "Missense"    -> "-fx-text-fill: #ffca28; -fx-font-weight: bold;";
                    case "Nonsense"    -> "-fx-text-fill: #ef5350; -fx-font-weight: bold;";
                    case "Frameshift"  -> "-fx-text-fill: #f44747; -fx-font-weight: bold;";
                    default            -> "-fx-text-fill: #9CDCFE;";
                });
            }
        });

        colType.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String val, boolean empty) {
                super.updateItem(val, empty);
                if (empty || val == null) { setText(null); setStyle(""); return; }
                setText(val);
                setStyle(switch (val) {
                    case "Substitution" -> "-fx-text-fill: #58a6ff;";
                    case "Insertion"    -> "-fx-text-fill: #00e676;";
                    case "Deletion"     -> "-fx-text-fill: #ef5350;";
                    default             -> "-fx-text-fill: #c9d1d9;";
                });
            }
        });

        resultsTable.setItems(results);
    }

    private void setupCharts() {
        mutationChart.setTitle("Mutation Type Distribution");
        chartXAxis.setLabel("Mutation Type");
        chartYAxis.setLabel("Count");
        mutationPie.setTitle("Classification Breakdown");
        mutationPie.setAnimated(true);
    }

    private void checkBackend() {
        new Thread(() -> {
            boolean alive = apiService.isBackendAlive();
            Platform.runLater(() -> {
                if (alive) {
                    backendStatusLabel.setText("🟢 Backend Online");
                    backendStatusLabel.setStyle("-fx-text-fill: #00e676;");
                } else {
                    backendStatusLabel.setText("🔴 Backend Offline — run: python app.py");
                    backendStatusLabel.setStyle("-fx-text-fill: #ef5350;");
                }
            });
        }).start();
    }

    @FXML
    private void onAnalyzeClicked() {
        String s1 = seq1Input.getText().trim().replaceAll("\\s+", "").toUpperCase();
        String s2 = seq2Input.getText().trim().replaceAll("\\s+", "").toUpperCase();

        if (s1.isEmpty() || s2.isEmpty()) {
            showAlert("Missing Input", "Please enter BOTH sequences.");
            return;
        }

        analyzeButton.setDisable(true);
        progressBar.setProgress(ProgressBar.INDETERMINATE_PROGRESS);
        statusLabel.setText("Analyzing mutations...");
        results.clear();

        Task<JsonNode> task = new Task<>() {
            @Override
            protected JsonNode call() throws Exception {
                return apiService.analyze(s1, s2);
            }
        };

        task.setOnSucceeded(e -> {
            JsonNode r = task.getValue();
            populateResults(r);
            updateStats(r);
            updateCharts(r);
            updateDiffDisplay(r);
            progressBar.setProgress(1.0);
            int total = r.get("total_mutations").asInt();
            double sim = r.get("similarity_percent").asDouble();
            statusLabel.setText(String.format(
                "Done! %d mutation(s) found | %.2f%% similarity | %.2f%% mutation rate",
                total, sim, r.get("mutation_rate").asDouble()
            ));
            analyzeButton.setDisable(false);
            exportButton.setDisable(false);
        });

        task.setOnFailed(e -> {
            progressBar.setProgress(0);
            statusLabel.setText("Error: " + task.getException().getMessage());
            analyzeButton.setDisable(false);
            showAlert("Analysis Failed",
                "Make sure backend is running:\n  python backend/app.py\n\n"
                + task.getException().getMessage());
        });

        Thread t = new Thread(task);
        t.setDaemon(true);
        t.start();
    }

    private void populateResults(JsonNode r) {
        results.clear();
        JsonNode mutations = r.get("mutations");
        if (mutations != null && mutations.isArray()) {
            for (JsonNode m : mutations) {
                results.add(new MutationResult(
                    m.get("position").asInt(),
                    m.get("type").asText(),
                    m.get("ref_base").asText(),
                    m.get("mut_base").asText(),
                    m.get("ref_codon").asText(),
                    m.get("mut_codon").asText(),
                    m.get("ref_aa").asText(),
                    m.get("mut_aa").asText(),
                    m.get("classification").asText(),
                    m.get("description").asText()
                ));
            }
        }

        if (results.isEmpty()) {
            results.add(new MutationResult(
                0, "NONE", "-", "-", "-", "-", "-", "-",
                "Identical", "Sequences are 100% identical — no mutations found"
            ));
        }
    }

    private void updateStats(JsonNode r) {
        labelTotal.setText(r.get("total_mutations").asInt() + "");
        labelSubs.setText(r.get("substitutions").asInt() + "");
        labelIns.setText(r.get("insertions").asInt() + "");
        labelDel.setText(r.get("deletions").asInt() + "");
        labelSimilarity.setText(r.get("similarity_percent").asDouble() + "%");
        labelSyn.setText(r.get("synonymous").asInt() + "");
        labelMis.setText(r.get("missense").asInt() + "");
        labelNon.setText(r.get("nonsense").asInt() + "");
    }

    private void updateCharts(JsonNode r) {
        mutationChart.getData().clear();
        mutationPie.getData().clear();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Mutations");
        series.getData().add(new XYChart.Data<>("Substitution", r.get("substitutions").asInt()));
        series.getData().add(new XYChart.Data<>("Insertion",    r.get("insertions").asInt()));
        series.getData().add(new XYChart.Data<>("Deletion",     r.get("deletions").asInt()));
        mutationChart.getData().add(series);

        int syn = r.get("synonymous").asInt();
        int mis = r.get("missense").asInt();
        int non = r.get("nonsense").asInt();

        if (syn + mis + non > 0) {
            ObservableList<PieChart.Data> pie = FXCollections.observableArrayList();
            if (syn > 0) pie.add(new PieChart.Data("Synonymous (" + syn + ")", syn));
            if (mis > 0) pie.add(new PieChart.Data("Missense (" + mis + ")", mis));
            if (non > 0) pie.add(new PieChart.Data("Nonsense (" + non + ")", non));
            mutationPie.setData(pie);
        }
    }

    private void updateDiffDisplay(JsonNode r) {
        String s1 = r.get("sequence1").asText();
        String s2 = r.get("sequence2").asText();
        seq1Display.setText(s1);
        seq2Display.setText(s2);

        StringBuilder diff = new StringBuilder();
        int minLen = Math.min(s1.length(), s2.length());
        for (int i = 0; i < minLen; i++) {
            diff.append(s1.charAt(i) == s2.charAt(i) ? "|" : "X");
        }
        diffDisplay.setText(diff.toString());
    }

    @FXML
    private void onLoadSampleClicked() {
        seq1Input.setText("ATGCGATCGATCGGCTAGCTAGCATCGATCGATCGTAGCTAGCATCG");
        seq2Input.setText("ATGCGATCGATCGGCAAGCTAGCATCGATCGATCGAAGCTAGCATCG");
        statusLabel.setText("Sample sequences loaded. Click Analyze Mutations.");
    }

    @FXML
    private void onClearClicked() {
        seq1Input.clear();
        seq2Input.clear();
        results.clear();
        mutationChart.getData().clear();
        mutationPie.getData().clear();
        seq1Display.clear();
        seq2Display.clear();
        diffDisplay.clear();
        labelTotal.setText("0");
        labelSubs.setText("0");
        labelIns.setText("0");
        labelDel.setText("0");
        labelSimilarity.setText("-");
        labelSyn.setText("0");
        labelMis.setText("0");
        labelNon.setText("0");
        progressBar.setProgress(0);
        statusLabel.setText("Cleared. Enter sequences to begin.");
        exportButton.setDisable(true);
    }

    @FXML
    private void onExportClicked() {
        if (results.isEmpty()) { showAlert("No Data", "Run analysis first."); return; }
        FileChooser fc = new FileChooser();
        fc.setTitle("Export Results");
        fc.setInitialFileName("mutation_results.csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(exportButton.getScene().getWindow());
        if (file == null) return;
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("Position,Type,RefBase,MutBase,RefCodon,MutCodon,RefAA,MutAA,Classification,Description");
            for (MutationResult m : results) {
                pw.printf("%d,%s,%s,%s,%s,%s,%s,%s,%s,\"%s\"%n",
                    m.getPosition(), m.getType(), m.getRefBase(), m.getMutBase(),
                    m.getRefCodon(), m.getMutCodon(), m.getRefAa(), m.getMutAa(),
                    m.getClassification(), m.getDescription());
            }
            statusLabel.setText("Exported to " + file.getName());
        } catch (IOException ex) {
            showAlert("Export Error", ex.getMessage());
        }
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}