package com.allotech.controller;

import com.allotech.dao.DisponibiliteDAO;
import com.allotech.model.Disponibilite;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.time.LocalTime;

public class TechnicienController {

    @FXML
    private TableView<Disponibilite> tableDisponibilites;
    @FXML
    private TableColumn<Disponibilite, LocalDate> colDate;
    @FXML
    private TableColumn<Disponibilite, LocalTime> colHeureDebut;
    @FXML
    private TableColumn<Disponibilite, LocalTime> colHeureFin;
    @FXML
    private TableColumn<Disponibilite, Boolean> colReserve;

    private DisponibiliteDAO disponibiliteDAO = new DisponibiliteDAO();

    @FXML
    public void initialize() {
        
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateDispo"));
        colHeureDebut.setCellValueFactory(new PropertyValueFactory<>("heureDebut"));
        colHeureFin.setCellValueFactory(new PropertyValueFactory<>("heureFin"));
        colReserve.setCellValueFactory(new PropertyValueFactory<>("estReserve"));

        
        loadDisponibilites(1);
    }

    public void loadDisponibilites(int technicienId) {
        ObservableList<Disponibilite> list = FXCollections.observableArrayList(
            disponibiliteDAO.getDisponibilitesByTechnicien(technicienId)
        );
        tableDisponibilites.setItems(list);
    }
}