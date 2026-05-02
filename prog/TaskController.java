/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author asm
 */
package lab.prog;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TaskController {

    @FXML
    private TextField titleField;

    @FXML
    private TextField statusField;

    @FXML
    private TextField addedByField;

    @FXML
    private TextField dateField;

    @FXML
    private ListView<Task> listView;

    @FXML
    private Label totalLabel;

    private ArrayList<Task> tasks = new ArrayList<>();
    private int nextId = 1;

    @FXML
    public void initialize() {
        tasks = FileUtil.loadTasksFromCSV("tasks.csv");

        for (Task task : tasks) {
            if (task.getId() >= nextId) {
                nextId = task.getId() + 1;
            }
        }

        showAllTasks();
    }

    @FXML
    private void addTask() {
        try {
            String title = titleField.getText().trim();
            String status = statusField.getText().trim();
            String addedBy = addedByField.getText().trim();
            String dateText = dateField.getText().trim();

            if (title.isEmpty() || status.isEmpty() || addedBy.isEmpty() || dateText.isEmpty()) {
                showError("All fields are required.");
                return;
            }

            if (!status.equalsIgnoreCase("open") && !status.equalsIgnoreCase("closed")) {
                showError("Status must be open or closed.");
                return;
            }

            LocalDate date = LocalDate.parse(dateText);

            Task newTask = new Task(nextId, title, status, addedBy, date);
            tasks.add(newTask);
            nextId++;

            clearFields();
            showAllTasks();

        } catch (Exception e) {
            showError("Invalid date format. Use yyyy-mm-dd.");
        }
    }

    @FXML
    private void showAllTasks() {
        listView.setItems(FXCollections.observableArrayList(tasks));
        totalLabel.setText("Total Tasks: " + tasks.size());
    }

    @FXML
    private void showAliTasks() {
        ArrayList<Task> result = tasks.stream()
                .filter(t -> t.getAddedBy().equalsIgnoreCase("Ali"))
                .sorted(Comparator.comparing(Task::getId))
                .collect(Collectors.toCollection(ArrayList::new));

        showTasks(result);
    }

    @FXML
    private void showEarliestTasks() {
        ArrayList<Task> result = tasks.stream()
                .sorted(Comparator.comparing(Task::getCreationDate))
                .limit(4)
                .collect(Collectors.toCollection(ArrayList::new));

        showTasks(result);
    }

    @FXML
    private void showSevenLettersTasks() {
        ArrayList<Task> result = tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().startsWith("a"))
                .filter(t -> t.getTitle().length() == 7)
                .collect(Collectors.toCollection(ArrayList::new));

        showTasks(result);
    }

    @FXML
    private void showMostActiveUser() {
        if (tasks.isEmpty()) {
            showMessage("Most Active User", "No tasks available.");
            return;
        }

        String user = tasks.stream()
                .collect(Collectors.groupingBy(Task::getAddedBy, Collectors.counting()))
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .get()
                .getKey();

        showMessage("Most Active User", user);
    }

    @FXML
    private void showStatusCount() {
        long open = tasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("open"))
                .count();

        long closed = tasks.stream()
                .filter(t -> t.getStatus().equalsIgnoreCase("closed"))
                .count();

        showMessage("Task Status Count", "Open Tasks: " + open + "\nClosed Tasks: " + closed);
    }

    @FXML
    private void showSamiCount() {
        long count = tasks.stream()
                .filter(t -> t.getAddedBy().equalsIgnoreCase("Sami"))
                .count();

        showMessage("Sami Tasks", "Tasks Added By Sami: " + count);
    }

    @FXML
    private void exitApp() {
        System.exit(0);
    }

    @FXML
    private void setArial() {
        listView.getScene().getRoot().setStyle("-fx-font-family: Arial; -fx-font-size: 14px;");
    }

    @FXML
    private void setVerdana() {
        listView.getScene().getRoot().setStyle("-fx-font-family: Verdana; -fx-font-size: 15px;");
    }

    @FXML
    private void setBold() {
        listView.getScene().getRoot().setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
    }

    @FXML
    private void showAbout() {
        showMessage("About", "Task Management System\nJavaFX + Scene Builder\nProgramming III Lab");
    }

    private void showTasks(ArrayList<Task> selectedTasks) {
        listView.setItems(FXCollections.observableArrayList(selectedTasks));
        totalLabel.setText("Displayed Tasks: " + selectedTasks.size());
    }

    private void clearFields() {
        titleField.clear();
        statusField.clear();
        addedByField.clear();
        dateField.clear();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Invalid Input");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showMessage(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}