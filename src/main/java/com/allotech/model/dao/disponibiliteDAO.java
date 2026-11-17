package com.allotech.dao;

import com.allotech.model.Disponibilite;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DisponibiliteDAO {

    // 1. Method to get all availabilities for a specific technician
    public List<Disponibilite> getDisponibilitesByTechnicien(int technicienId) {
        List<Disponibilite> list = new ArrayList<>();
        String query = "SELECT * FROM disponibilite WHERE technicien_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, technicienId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Disponibilite d = new Disponibilite(
                    rs.getInt("id"),
                    rs.getInt("technicien_id"),
                    rs.getDate("date_dispo").toLocalDate(),
                    rs.getTime("heure_debut").toLocalTime(),
                    rs.getTime("heure_fin").toLocalTime(),
                    rs.getBoolean("est_reserve")
                );
                list.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 2. Method to add a new availability slot
    public boolean ajouterDisponibilite(Disponibilite d) {
        String query = "INSERT INTO disponibilite (technicien_id, date_dispo, heure_debut, heure_fin, est_reserve) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, d.getTechnicienId());
            pstmt.setDate(2, Date.valueOf(d.getDateDispo()));
            pstmt.setTime(3, Time.valueOf(d.getHeureDebut()));
            pstmt.setTime(4, Time.valueOf(d.getHeureFin()));
            pstmt.setBoolean(5, d.isEstReserve());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}