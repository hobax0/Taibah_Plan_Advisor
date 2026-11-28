package com.taibah.advisor.ui;

import com.taibah.advisor.model.AcademicPlan;
import com.taibah.advisor.model.Course;
import com.taibah.advisor.model.CourseEquivalency;
import com.taibah.advisor.model.PlanAdvisorException;
import com.taibah.advisor.model.StudentRecord;
import com.taibah.advisor.persistence.PlanStorageManager;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

public class PlanAdvisorApp extends Application {

    private final AcademicPlan academicPlan = new AcademicPlan("Taibah University - B.Sc. Computer Science (CCSE)", 152);
    private StudentRecord currentStudent;
    private final PlanStorageManager storageManager = new PlanStorageManager();

    private static final String REPORT_PATH = "taibah_data/study_plan_report.txt";
    private static final String TAIBAH_MAIN_URL = "https://www.taibahu.edu.sa";
    private static final String TAIBAH_EAS_URL = "https://eas.taibahu.edu.sa/TaibahReg/studentEducationPlan.do";

    private boolean isDarkMode = true;
    private String activeTab = "DASHBOARD";
    private String activeStatusFilter = "ALL";
    private int selectedMaxCredits = 15;

    private Stage primaryStage;
    private Scene mainScene;
    private BorderPane mainLayout;

    private VBox dashboardView;
    private VBox catalogView;
    private VBox equivalencyView;

    private Button navDashboardBtn;
    private Button navCatalogBtn;
    private Button navEquivalencyBtn;
    private Button btnThemeToggle;

    private Label lblStudentName;
    private Label lblStudentMeta;
    private Label lblCompletedHours;
    private Label lblRemainingHours;
    private Label lblCurrentGPA;
    private Label lblEquatedCourses;
    private Label lblProgressText;
    private Label lblNextTermSummary;
    private ProgressBar planProgressBar;

    private final ObservableList<Course> recommendedTableData = FXCollections.observableArrayList();
    private final ObservableList<Course> catalogTableData = FXCollections.observableArrayList();
    private final ObservableList<String> transcriptLogsData = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.primaryStage.setTitle("Taibah Plan Advisor — Computer Science (CCSE)");

        initDefaultStudent();

        dashboardView = buildDashboardView();
        catalogView = buildCatalogView();
        equivalencyView = buildEquivalencyView();

        mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("app-bg");
        mainLayout.setLeft(buildSidebar());
        mainLayout.setCenter(dashboardView);

        mainScene = new Scene(mainLayout, 1120, 720);
        applyTheme();
        refreshAllData("");
        switchTab("DASHBOARD");

        primaryStage.setScene(mainScene);
        primaryStage.setMinWidth(1020);
        primaryStage.setMinHeight(660);
        primaryStage.show();
    }

    private void initDefaultStudent() {
        currentStudent = new StudentRecord("4713953", "Ehab Hossam Al-Shathili", "Computer Science (CS)", 3, false);
        try {
            addPassedIfPresent("CS111", 5.00, false, "(A+ | 95)");
            addPassedIfPresent("MATH105", 4.50, false, "(B+ | 85)");
            addPassedIfPresent("ENG101", 4.50, false, "(B+ | 87)");
            addPassedIfPresent("GS101", 4.50, false, "(B+ | 85)");
            addPassedIfPresent("CS112", 4.75, false, "(A | 91)");
            addPassedIfPresent("GS104", 4.75, false, "(A | 92)");
            addPassedIfPresent("ENG102", 4.75, false, "(A | 92)");
            addPassedIfPresent("STAT103", 4.00, false, "(B | 82)");
            addPassedIfPresent("CS163", 4.50, false, "(B+ | 85)");
        } catch (PlanAdvisorException ignored) {
        }
    }

    private void openEditProfileDialog() {
        Stage dialog = new Stage();
        dialog.initOwner(primaryStage);
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edit Student Profile & Simulation");
        dialog.setResizable(false);

        VBox root = new VBox(16);
        root.setPadding(new Insets(22));
        root.getStyleClass().add("app-bg");

        Label title = new Label("Student Profile & Simulation Settings");
        title.getStyleClass().add("section-title");

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(16));
        grid.getStyleClass().add("app-card");

        double initialGpa = currentStudent.getGPA();

        TextField txtId = new TextField(currentStudent.getStudentId());
        txtId.setPrefWidth(260);

        TextField txtName = new TextField(currentStudent.getStudentName());
        txtName.setPrefWidth(260);

        ComboBox<Integer> cmbLevel = new ComboBox<>(
                FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)
        );
        cmbLevel.setValue(currentStudent.getCurrentLevel());
        cmbLevel.setPrefWidth(120);

        TextField txtGpa = new TextField(String.format("%.2f", initialGpa));
        txtGpa.setPrefWidth(120);

        CheckBox chkTransfer = new CheckBox("Transfer Student (Equivalency Track)");
        chkTransfer.setSelected(currentStudent.isTransferStudent());

        CheckBox chkClearCourses = new CheckBox("Clear completed courses (Start fresh 0-credit simulation)");
        chkClearCourses.setSelected(false);

        grid.add(new Label("Student ID (7-9 digits):"), 0, 0);
        grid.add(txtId, 1, 0);
        grid.add(new Label("Student Name:"), 0, 1);
        grid.add(txtName, 1, 1);
        grid.add(new Label("Academic Level:"), 0, 2);
        grid.add(cmbLevel, 1, 2);
        grid.add(new Label("Cumulative GPA (0.0 - 5.0):"), 0, 3);
        grid.add(txtGpa, 1, 3);
        grid.add(chkTransfer, 1, 4);
        grid.add(chkClearCourses, 1, 5);

        Label lblError = new Label("");
        lblError.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
        lblError.setWrapText(true);

        Button btnResetDemo = new Button("Reset Default Demo");
        btnResetDemo.setStyle("-fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        btnResetDemo.setOnAction(e -> {
            initDefaultStudent();
            refreshAllData("");
            dialog.close();
        });

        Button btnCancel = new Button("Cancel");
        btnCancel.setStyle("-fx-background-color: #475569; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 14; -fx-background-radius: 6; -fx-cursor: hand;");
        btnCancel.setOnAction(e -> dialog.close());

        Button btnSave = new Button("Apply Changes");
        btnSave.setStyle("-fx-background-color: #065F46; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;");
        btnSave.setOnAction(e -> {
            try {
                String newId = txtId.getText().trim();
                String newName = txtName.getText().trim();
                int newLevel = cmbLevel.getValue();
                boolean isTransfer = chkTransfer.isSelected();

                double newGpa;
                try {
                    newGpa = Double.parseDouble(txtGpa.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("GPA must be a valid decimal number (e.g., 4.25).");
                }
                if (newGpa < 0.0 || newGpa > 5.0) {
                    throw new IllegalArgumentException("GPA must be between 0.00 and 5.00.");
                }

                if (newName.isEmpty()) {
                    throw new IllegalArgumentException("Student name cannot be empty.");
                }
                if (!newId.matches("^\\d{7,9}$")) {
                    throw new IllegalArgumentException("Student ID must be 7 to 9 digits.");
                }

                if (chkClearCourses.isSelected()) {
                    currentStudent = new StudentRecord(newId, newName, currentStudent.getMajorName(), newLevel, isTransfer);
                    if (Math.abs(newGpa - initialGpa) > 0.001) {
                        currentStudent.setCustomGPA(newGpa);
                    }
                } else {
                    currentStudent.setStudentId(newId);
                    currentStudent.setStudentName(newName);
                    currentStudent.setCurrentLevel(newLevel);
                    currentStudent.setTransferStudent(isTransfer);
                    currentStudent.setCustomGPA(newGpa);
                }
                refreshAllData("");
                dialog.close();
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
            }
        });

        Region btnSpacer = new Region();
        HBox.setHgrow(btnSpacer, Priority.ALWAYS);
        HBox actions = new HBox(10, btnResetDemo, btnSpacer, btnCancel, btnSave);
        actions.setAlignment(Pos.CENTER_LEFT);

        root.getChildren().addAll(title, grid, lblError, actions);

        Scene dialogScene = new Scene(root, 490, 385);
        dialogScene.getStylesheets().addAll(mainScene.getStylesheets());
        dialog.setScene(dialogScene);
        dialog.showAndWait();
    }

    private void addPassedIfPresent(String code, double gradePoints, boolean isEquated, String note)
            throws PlanAdvisorException {
        Course c = academicPlan.findCourseByCode(code);
        if (c != null) {
            currentStudent.addCompletedCourse(c, gradePoints, isEquated, note);
        }
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(245);
        sidebar.setPadding(new Insets(20, 14, 20, 14));
        sidebar.getStyleClass().add("sidebar");

        ImageView logo = new ImageView(createTaibahEmblem());
        logo.setFitWidth(42);
        logo.setFitHeight(42);

        Label brandTitle = new Label("Taibah Advisor");
        brandTitle.getStyleClass().add("brand-title");
        Label brandSub = new Label("CS Study Plan • CCSE");
        brandSub.getStyleClass().add("muted-text");

        VBox brandText = new VBox(2, brandTitle, brandSub);
        HBox brandHeader = new HBox(10, logo, brandText);
        brandHeader.setAlignment(Pos.CENTER_LEFT);
        brandHeader.setPadding(new Insets(0, 0, 10, 0));

        Label lblMenu = new Label("NAVIGATION");
        lblMenu.getStyleClass().add("sidebar-section");

        navDashboardBtn = createNavButton("Overview & Schedule");
        navDashboardBtn.setOnAction(e -> switchTab("DASHBOARD"));

        navCatalogBtn = createNavButton("Study Plan (47 Courses)");
        navCatalogBtn.setOnAction(e -> switchTab("CATALOG"));

        navEquivalencyBtn = createNavButton("Course Equivalency");
        navEquivalencyBtn.setOnAction(e -> switchTab("EQUIVALENCY"));

        Label lblPortals = new Label("TAIBAH UNIVERSITY");
        lblPortals.getStyleClass().add("sidebar-section");
        lblPortals.setPadding(new Insets(12, 0, 0, 0));

        Button btnMainSite = createPortalButton("Taibah Official Website");
        btnMainSite.setOnAction(e -> openTaibahUrl(TAIBAH_MAIN_URL));

        Button btnEasPortal = createPortalButton("Academic Portal (EAS)");
        btnEasPortal.setOnAction(e -> openTaibahUrl(TAIBAH_EAS_URL));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Button btnQuickSave = createSidebarActionBtn("Save Plan (.txt)", "#0369A1");
        btnQuickSave.setOnAction(e -> {
            try {
                storageManager.saveAdvisingReport(currentStudent, academicPlan, REPORT_PATH);
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Plan report saved to:\n" + REPORT_PATH);
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Save Error", ex.getMessage());
            }
        });

        Button btnQuickLoad = createSidebarActionBtn("Load Plan (.txt)", "#0F766E");
        btnQuickLoad.setOnAction(e -> {
            try {
                currentStudent = storageManager.loadStudentRecord(REPORT_PATH, academicPlan);
                refreshAllData("");
                showAlert(Alert.AlertType.INFORMATION, "Loaded", "Loaded record for " + currentStudent.getStudentName());
            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Load Error", ex.getMessage());
            }
        });

        btnThemeToggle = new Button("Light Mode");
        btnThemeToggle.setMaxWidth(Double.MAX_VALUE);
        btnThemeToggle.setOnAction(e -> {
            isDarkMode = !isDarkMode;
            applyTheme();
            updateNavStyles();
        });

        sidebar.getChildren().addAll(
                brandHeader,
                new Separator(),
                lblMenu,
                navDashboardBtn,
                navCatalogBtn,
                navEquivalencyBtn,
                lblPortals,
                btnMainSite,
                btnEasPortal,
                spacer,
                btnQuickSave,
                btnQuickLoad,
                btnThemeToggle
        );
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.getStyleClass().add("nav-btn");
        return btn;
    }

    private Button createPortalButton(String text) {
        Button btn = new Button(text + "  ↗");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.getStyleClass().add("portal-btn");
        return btn;
    }

    private Button createSidebarActionBtn(String text, String colorHex) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: " + colorHex + "; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 12; -fx-background-radius: 7; -fx-cursor: hand;");
        return btn;
    }

    private void switchTab(String tab) {
        this.activeTab = tab;
        refreshAllData("");
        if ("DASHBOARD".equals(tab)) {
            mainLayout.setCenter(dashboardView);
        } else if ("CATALOG".equals(tab)) {
            mainLayout.setCenter(catalogView);
        } else if ("EQUIVALENCY".equals(tab)) {
            mainLayout.setCenter(equivalencyView);
        }
        updateNavStyles();
    }

    private void updateNavStyles() {
        Button[] all = {navDashboardBtn, navCatalogBtn, navEquivalencyBtn};
        String[] keys = {"DASHBOARD", "CATALOG", "EQUIVALENCY"};
        for (int i = 0; i < all.length; i++) {
            all[i].getStyleClass().remove("nav-btn-active");
            if (keys[i].equals(activeTab)) {
                all[i].getStyleClass().add("nav-btn-active");
            }
        }
    }

    private VBox buildDashboardView() {
        VBox page = new VBox(18);
        page.setPadding(new Insets(24));

        lblStudentName = new Label("");
        lblStudentName.getStyleClass().add("page-title");

        lblStudentMeta = new Label("");
        lblStudentMeta.getStyleClass().add("muted-text");

        lblProgressText = new Label("Progress: 0%");
        lblProgressText.getStyleClass().add("badge-text");

        Button btnEditProfile = new Button("Edit Profile");
        btnEditProfile.setStyle("-fx-background-color: #065F46; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 7; -fx-cursor: hand;");
        btnEditProfile.setOnAction(e -> openEditProfileDialog());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        HBox topProfileRow = new HBox(12, lblStudentName, headerSpacer, lblProgressText, btnEditProfile);
        topProfileRow.setAlignment(Pos.CENTER_LEFT);

        planProgressBar = new ProgressBar(0.0);
        planProgressBar.setMaxWidth(Double.MAX_VALUE);
        planProgressBar.setPrefHeight(10);

        VBox profileCard = new VBox(8, topProfileRow, lblStudentMeta, planProgressBar);
        profileCard.setPadding(new Insets(16, 20, 16, 20));
        profileCard.getStyleClass().add("app-card");

        lblCompletedHours = new Label("0");
        lblRemainingHours = new Label("152");
        lblCurrentGPA = new Label("0.00");
        lblEquatedCourses = new Label("0");

        HBox kpiRow = new HBox(14,
                createKpiCard("Completed Credits", lblCompletedHours, "#10B981"),
                createKpiCard("Remaining Credits", lblRemainingHours, "#F59E0B"),
                createKpiCard("Cumulative GPA", lblCurrentGPA, "#3B82F6"),
                createKpiCard("Equated Courses", lblEquatedCourses, "#8B5CF6")
        );

        Label sectionTitle = new Label("Recommended Schedule for Next Semester");
        sectionTitle.getStyleClass().add("section-title");

        lblNextTermSummary = new Label("");
        lblNextTermSummary.getStyleClass().add("muted-text");

        ComboBox<Integer> cmbMaxCredits = new ComboBox<>(FXCollections.observableArrayList(12, 15, 18));
        cmbMaxCredits.setValue(15);
        cmbMaxCredits.setOnAction(e -> {
            selectedMaxCredits = cmbMaxCredits.getValue();
            refreshRecommendedTable();
        });

        HBox tableHeaderBar = new HBox(10,
                new VBox(2, sectionTitle, lblNextTermSummary),
                new Region(),
                new Label("Max Load (Hrs):"),
                cmbMaxCredits
        );
        tableHeaderBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(tableHeaderBar.getChildren().get(1), Priority.ALWAYS);

        TableView<Course> recTable = new TableView<>(recommendedTableData);
        recTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(recTable, Priority.ALWAYS);

        TableColumn<Course, String> colCode = new TableColumn<>("Code");
        colCode.setMaxWidth(110);
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode()));

        TableColumn<Course, String> colTitle = new TableColumn<>("Course Name");
        colTitle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseName()));

        TableColumn<Course, String> colLevel = new TableColumn<>("Level");
        colLevel.setMaxWidth(90);
        colLevel.setCellValueFactory(c -> new SimpleStringProperty("Level " + c.getValue().getLevel()));

        TableColumn<Course, String> colCredits = new TableColumn<>("Credits");
        colCredits.setMaxWidth(90);
        colCredits.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCreditHours() + " hrs"));

        TableColumn<Course, String> colPrereq = new TableColumn<>("Prerequisite");
        colPrereq.setMaxWidth(130);
        colPrereq.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrerequisiteCode()));

        recTable.getColumns().addAll(colCode, colTitle, colLevel, colCredits, colPrereq);

        VBox scheduleCard = new VBox(12, tableHeaderBar, recTable);
        scheduleCard.setPadding(new Insets(16));
        scheduleCard.getStyleClass().add("app-card");
        VBox.setVgrow(scheduleCard, Priority.ALWAYS);

        page.getChildren().addAll(profileCard, kpiRow, scheduleCard);
        return page;
    }

    private VBox createKpiCard(String title, Label valueLabel, String accentHex) {
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("muted-text");
        valueLabel.setStyle("-fx-font-size: 23px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + ";");

        VBox card = new VBox(4, lblTitle, valueLabel);
        card.setPadding(new Insets(14, 16, 14, 16));
        card.getStyleClass().add("app-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private VBox buildCatalogView() {
        VBox page = new VBox(14);
        page.setPadding(new Insets(24));

        Label title = new Label("Computer Science Study Plan (Levels 1 – 10)");
        title.getStyleClass().add("page-title");

        TextField txtSearch = new TextField();
        txtSearch.setPromptText("Search by code (e.g., CS113) or course name...");
        txtSearch.setPrefWidth(300);
        txtSearch.textProperty().addListener((obs, oldV, newV) -> filterCatalog(newV));

        HBox topRow = new HBox(12, title, new Region(), txtSearch);
        topRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(topRow.getChildren().get(1), Priority.ALWAYS);

        
        Button btnAll = createFilterPill("All Courses", "ALL", txtSearch);
        Button btnAvail = createFilterPill("Available", "AVAILABLE", txtSearch);
        Button btnComp = createFilterPill("Completed", "COMPLETED", txtSearch);
        Button btnLock = createFilterPill("Locked", "LOCKED", txtSearch);
        HBox filterBar = new HBox(8, btnAll, btnAvail, btnComp, btnLock);

        TableView<Course> table = new TableView<>(catalogTableData);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Course, String> colCode = new TableColumn<>("Code");
        colCode.setMaxWidth(100);
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseCode()));

        TableColumn<Course, String> colName = new TableColumn<>("Course Name");
        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCourseName()));

        TableColumn<Course, String> colLevel = new TableColumn<>("Level");
        colLevel.setMaxWidth(80);
        colLevel.setCellValueFactory(c -> new SimpleStringProperty("L" + c.getValue().getLevel()));

        TableColumn<Course, String> colHrs = new TableColumn<>("Credits");
        colHrs.setMaxWidth(80);
        colHrs.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCreditHours())));

        TableColumn<Course, String> colPre = new TableColumn<>("Prereq");
        colPre.setMaxWidth(100);
        colPre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrerequisiteCode()));

        TableColumn<Course, String> colStatus = new TableColumn<>("Status");
        colStatus.setMaxWidth(150);
        colStatus.setCellValueFactory(c -> {
            Course course = c.getValue();
            if (currentStudent.hasCompletedCourse(course.getCourseCode())) {
                return new SimpleStringProperty("Completed");
            } else if (course.isEligible(currentStudent)) {
                return new SimpleStringProperty("Available");
            } else {
                return new SimpleStringProperty("Locked");
            }
        });
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    if ("Completed".equals(status)) {
                        setStyle("-fx-text-fill: #10B981; -fx-font-weight: bold;");
                    } else if ("Available".equals(status)) {
                        setStyle("-fx-text-fill: #38BDF8; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #94A3B8;");
                    }
                }
            }
        });

        table.getColumns().addAll(colCode, colName, colLevel, colHrs, colPre, colStatus);

        TextField txtGrade = new TextField("4.75");
        txtGrade.setPrefWidth(75);
        CheckBox chkEquated = new CheckBox("Equated");

        Button btnRecord = new Button("Mark Selected as Passed");
        btnRecord.setStyle("-fx-background-color: #065F46; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 9 16; -fx-background-radius: 6; -fx-cursor: hand;");
        btnRecord.setOnAction(e -> {
            Course selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "Select Course", "Please click on a course row in the table first.");
                return;
            }
            try {
                double gp = Double.parseDouble(txtGrade.getText().trim());
                currentStudent.addCompletedCourse(selected, gp, chkEquated.isSelected(), "(Added via Advisor)");
                refreshAllData(txtSearch.getText());
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid Grade", "Enter a valid GPA between 1.00 and 5.00.");
            } catch (PlanAdvisorException ex) {
                showAlert(Alert.AlertType.ERROR, "Validation", ex.getMessage());
            }
        });

        HBox bottomBar = new HBox(10, new Label("Grade (1.0 - 5.0):"), txtGrade, chkEquated, new Region(), btnRecord);
        bottomBar.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(bottomBar.getChildren().get(3), Priority.ALWAYS);

        page.getChildren().addAll(topRow, filterBar, table, bottomBar);
        return page;
    }

    private Button createFilterPill(String label, String filterCode, TextField searchField) {
        Button btn = new Button(label);
        btn.getStyleClass().add("filter-pill");
        btn.setOnAction(e -> {
            activeStatusFilter = filterCode;
            filterCatalog(searchField.getText());
        });
        return btn;
    }

    private VBox buildEquivalencyView() {
        VBox page = new VBox(16);
        page.setPadding(new Insets(24));

        Label title = new Label("Course Equivalency Evaluator (CCSE -> CS)");
        title.getStyleClass().add("page-title");

        GridPane form = new GridPane();
        form.setHgap(14);
        form.setVgap(14);
        form.setPadding(new Insets(18));
        form.getStyleClass().add("app-card");

        ComboBox<CourseEquivalency> cmbRules = new ComboBox<>(
                FXCollections.observableArrayList(academicPlan.getEquivalencies())
        );
        cmbRules.setPromptText("Choose an approved equivalency mapping...");
        cmbRules.setPrefWidth(480);

        TextField txtGrade = new TextField("4.50");
        txtGrade.setPrefWidth(140);

        Label lblRuleInfo = new Label("Select a course mapping to see minimum credit and grade requirements.");
        lblRuleInfo.getStyleClass().add("muted-text");

        Label lblResult = new Label("");
        lblResult.setWrapText(true);
        lblResult.setStyle("-fx-font-weight: bold; -fx-font-size: 13.5px;");

        cmbRules.setOnAction(e -> {
            CourseEquivalency eq = cmbRules.getValue();
            if (eq != null) {
                lblRuleInfo.setText("Requires: " + eq.getSourceCreditHours() + " Credits & Minimum Grade " +
                        eq.getMinimumGradePoints() + " / 5.00");
            }
        });

        Button btnEvaluate = new Button("Approve & Credit Course");
        btnEvaluate.setStyle("-fx-background-color: #B45309; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 18; -fx-background-radius: 6; -fx-cursor: hand;");
        btnEvaluate.setOnAction(e -> {
            try {
                double gp;
                try {
                    gp = Double.parseDouble(txtGrade.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new PlanAdvisorException("Please enter a valid grade (e.g., 4.00).");
                }
                Course equated = academicPlan.applyCourseEquivalency(currentStudent, cmbRules.getValue(), gp);
                refreshAllData("");
                lblResult.setStyle("-fx-text-fill: #10B981; -fx-font-weight: bold;");
                lblResult.setText("Approved: " + equated.getCourseCode() + " (" + equated.getCourseName() + ") added to transcript.");
            } catch (PlanAdvisorException ex) {
                lblResult.setStyle("-fx-text-fill: #EF4444; -fx-font-weight: bold;");
                lblResult.setText(ex.getMessage());
            }
        });

        form.add(new Label("Equivalency Rule:"), 0, 0);
        form.add(cmbRules, 1, 0);
        form.add(new Label("Earned Grade (5.0):"), 0, 1);
        form.add(txtGrade, 1, 1);
        form.add(lblRuleInfo, 1, 2);
        form.add(btnEvaluate, 1, 3);
        form.add(lblResult, 1, 4);

        Label logsTitle = new Label("Completed & Equated Transcript Log");
        logsTitle.getStyleClass().add("section-title");

        ListView<String> listLogs = new ListView<>(transcriptLogsData);
        VBox.setVgrow(listLogs, Priority.ALWAYS);

        page.getChildren().addAll(title, form, logsTitle, listLogs);
        return page;
    }

    private void refreshAllData(String searchKeyword) {
        int completed = currentStudent.getCompletedHours();
        int total = academicPlan.getTotalRequiredCredits();
        int remaining = Math.max(0, total - completed);
        double ratio = total > 0 ? Math.min(1.0, (double) completed / total) : 0.0;

        lblStudentName.setText(currentStudent.getStudentName());
        lblStudentMeta.setText("ID: " + currentStudent.getStudentId() + "  •  " + currentStudent.getMajorName() +
                "  •  Level " + currentStudent.getCurrentLevel() +
                (currentStudent.isTransferStudent() ? "  •  Transfer Track" : ""));
        lblProgressText.setText(completed + " / " + total + " Credits (" + Math.round(ratio * 100) + "%)");
        planProgressBar.setProgress(ratio);

        lblCompletedHours.setText(completed + " hrs");
        lblRemainingHours.setText(remaining + " hrs");
        lblCurrentGPA.setText(String.format("%.2f / 5.00", currentStudent.getGPA()));
        lblEquatedCourses.setText(String.valueOf(currentStudent.getEquatedCount()));

        refreshRecommendedTable();
        filterCatalog(searchKeyword);
        transcriptLogsData.setAll(currentStudent.getCompletionLogs());
    }

    private void refreshRecommendedTable() {
        List<Course> nextTerm = academicPlan.recommendCourses(currentStudent, selectedMaxCredits);
        recommendedTableData.setAll(nextTerm);
        int sumHrs = 0;
        for (Course c : nextTerm) {
            sumHrs += c.getCreditHours();
        }
        lblNextTermSummary.setText("Showing " + nextTerm.size() + " eligible courses (" + sumHrs + " credit hours) with all prerequisites satisfied.");
    }

    private void filterCatalog(String keyword) {
        List<Course> searched = academicPlan.searchCourses(keyword);
        List<Course> filtered = new ArrayList<>();
        for (Course c : searched) {
            boolean isComp = currentStudent.hasCompletedCourse(c.getCourseCode());
            boolean isAvail = !isComp && c.isEligible(currentStudent);
            if ("ALL".equals(activeStatusFilter)
                    || ("COMPLETED".equals(activeStatusFilter) && isComp)
                    || ("AVAILABLE".equals(activeStatusFilter) && isAvail)
                    || ("LOCKED".equals(activeStatusFilter) && !isComp && !isAvail)) {
                filtered.add(c);
            }
        }
        catalogTableData.setAll(filtered);
    }

    private void openTaibahUrl(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                getHostServices().showDocument(url);
            }
        } catch (Exception ex) {
            showAlert(Alert.AlertType.INFORMATION, "Taibah University Link", "Official URL:\n" + url);
        }
    }

    private void applyTheme() {
        String css;
        if (isDarkMode) {
            css = ".app-bg { -fx-background-color: #0B1120; }"
                + ".sidebar { -fx-background-color: #0F172A; -fx-border-color: #1E293B; -fx-border-width: 0 1 0 0; }"
                + ".app-card { -fx-background-color: #162033; -fx-background-radius: 12; -fx-border-color: #263349; -fx-border-width: 1; -fx-border-radius: 12; }"
                + ".brand-title { -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #34D399; }"
                + ".page-title { -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC; }"
                + ".section-title { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #F1F5F9; }"
                + ".muted-text { -fx-font-size: 12.5px; -fx-text-fill: #94A3B8; }"
                + ".badge-text { -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #34D399; }"
                + ".sidebar-section { -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #64748B; }"
                + ".label, .check-box { -fx-text-fill: #E2E8F0; }"
                + ".nav-btn { -fx-background-color: transparent; -fx-text-fill: #CBD5E1; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 12; -fx-background-radius: 8; -fx-cursor: hand; }"
                + ".nav-btn:hover { -fx-background-color: #1E293B; }"
                + ".nav-btn-active { -fx-background-color: #065F46; -fx-text-fill: #FFFFFF; }"
                + ".portal-btn { -fx-background-color: #162033; -fx-text-fill: #38BDF8; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 9 12; -fx-background-radius: 8; -fx-border-color: #263349; -fx-border-radius: 8; -fx-cursor: hand; }"
                + ".portal-btn:hover { -fx-background-color: #1E293B; }"
                + ".filter-pill { -fx-background-color: #1E293B; -fx-text-fill: #E2E8F0; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 16; -fx-cursor: hand; }"
                + ".filter-pill:hover { -fx-background-color: #065F46; -fx-text-fill: white; }"
                + ".progress-bar .track { -fx-background-color: #0F172A; -fx-background-radius: 6; }"
                + ".progress-bar .bar { -fx-background-color: #10B981; -fx-background-radius: 6; }"
                + ".text-field, .combo-box, .list-view { -fx-background-color: #0F172A; -fx-text-fill: #F1F5F9; -fx-border-color: #334155; -fx-border-radius: 7; }"
                + ".combo-box .list-cell, .list-cell { -fx-background-color: #162033; -fx-text-fill: #F1F5F9; }"
                + ".table-view { -fx-background-color: #162033; -fx-border-color: #263349; -fx-border-radius: 8; }"
                + ".table-view .column-header-background, .table-view .column-header { -fx-background-color: #0F172A; -fx-border-color: #263349; }"
                + ".table-view .column-header .label { -fx-text-fill: #94A3B8; -fx-font-weight: bold; }"
                + ".table-row-cell { -fx-background-color: #162033; -fx-cell-size: 36px; }"
                + ".table-row-cell:odd { -fx-background-color: #1B263B; }"
                + ".table-row-cell:selected { -fx-background-color: #065F46; }"
                + ".table-cell { -fx-text-fill: #F1F5F9; -fx-alignment: CENTER-LEFT; }";
            if (btnThemeToggle != null) {
                btnThemeToggle.setText("Switch to Light Mode");
                btnThemeToggle.setStyle("-fx-background-color: #1E293B; -fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-padding: 9 12; -fx-background-radius: 7; -fx-cursor: hand;");
            }
        } else {
            css = ".app-bg { -fx-background-color: #F1F5F9; }"
                + ".sidebar { -fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-width: 0 1 0 0; }"
                + ".app-card { -fx-background-color: #FFFFFF; -fx-background-radius: 12; -fx-border-color: #E2E8F0; -fx-border-width: 1; -fx-border-radius: 12; }"
                + ".brand-title { -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #065F46; }"
                + ".page-title { -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #0F172A; }"
                + ".section-title { -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B; }"
                + ".muted-text { -fx-font-size: 12.5px; -fx-text-fill: #64748B; }"
                + ".badge-text { -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #065F46; }"
                + ".sidebar-section { -fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94A3B8; }"
                + ".label, .check-box { -fx-text-fill: #0F172A; }"
                + ".nav-btn { -fx-background-color: transparent; -fx-text-fill: #334155; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 10 12; -fx-background-radius: 8; -fx-cursor: hand; }"
                + ".nav-btn:hover { -fx-background-color: #F1F5F9; }"
                + ".nav-btn-active { -fx-background-color: #065F46; -fx-text-fill: #FFFFFF; }"
                + ".portal-btn { -fx-background-color: #F8FAFC; -fx-text-fill: #0369A1; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 9 12; -fx-background-radius: 8; -fx-border-color: #CBD5E1; -fx-border-radius: 8; -fx-cursor: hand; }"
                + ".filter-pill { -fx-background-color: #E2E8F0; -fx-text-fill: #1E293B; -fx-font-weight: bold; -fx-padding: 6 14; -fx-background-radius: 16; -fx-cursor: hand; }"
                + ".progress-bar .track { -fx-background-color: #E2E8F0; -fx-background-radius: 6; }"
                + ".progress-bar .bar { -fx-background-color: #065F46; -fx-background-radius: 6; }"
                + ".text-field, .combo-box, .list-view { -fx-background-color: #FFFFFF; -fx-text-fill: #0F172A; -fx-border-color: #CBD5E1; -fx-border-radius: 7; }"
                + ".table-view { -fx-background-color: #FFFFFF; -fx-border-color: #E2E8F0; -fx-border-radius: 8; }"
                + ".table-view .column-header-background, .table-view .column-header { -fx-background-color: #F8FAFC; -fx-border-color: #E2E8F0; }"
                + ".table-view .column-header .label { -fx-text-fill: #475569; -fx-font-weight: bold; }"
                + ".table-row-cell { -fx-cell-size: 36px; }"
                + ".table-cell { -fx-text-fill: #0F172A; -fx-alignment: CENTER-LEFT; }";
            if (btnThemeToggle != null) {
                btnThemeToggle.setText("Switch to Dark Mode");
                btnThemeToggle.setStyle("-fx-background-color: #0F172A; -fx-text-fill: #FFFFFF; -fx-font-weight: bold; -fx-padding: 9 12; -fx-background-radius: 7; -fx-cursor: hand;");
            }
        }

        String base64Css = Base64.getEncoder().encodeToString(css.getBytes(StandardCharsets.UTF_8));
        mainScene.getStylesheets().clear();
        mainScene.getStylesheets().add("data:text/css;base64," + base64Css);
    }

    private Image createTaibahEmblem() {
        int size = 54;
        WritableImage img = new WritableImage(size, size);
        PixelWriter pw = img.getPixelWriter();
        Color emerald = Color.web("#065F46");
        Color gold = Color.web("#D97706");
        Color white = Color.WHITE;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                boolean border = (x < 3 || x >= size - 3 || y < 3 || y >= size - 3);
                boolean innerDiamond = (Math.abs(x - 27) + Math.abs(y - 27) <= 13);
                if (border) {
                    pw.setColor(x, y, gold);
                } else if (innerDiamond) {
                    pw.setColor(x, y, white);
                } else {
                    pw.setColor(x, y, emerald);
                }
            }
        }
        return img;
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}