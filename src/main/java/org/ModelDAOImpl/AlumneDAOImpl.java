package org.ModelDAOImpl;

import org.BD.Utils;
import org.Model.Alumne;
import org.ModelDAO.AlumneDAO;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class AlumneDAOImpl implements AlumneDAO {

    @Override
    public void addAlumne(Alumne alumne) {
        String sql = "INSERT INTO Alumnes (nom, cognom, carrer, numero, cp, progenitors) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Utils.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, alumne.getNom());
            ps.setString(2, alumne.getCognom());
            ps.setString(3, alumne.getCarrer());
            ps.setInt(4, alumne.getNumero());
            ps.setString(5, alumne.getCp());

            Object[] progenitorsArray = (alumne.getProgenitors() == null)
                    ? new Object[0]
                    : alumne.getProgenitors().toArray();
            Array progenitors = con.createArrayOf("text", progenitorsArray);
            ps.setArray(6, progenitors);

            ps.executeUpdate();

            System.out.println("Alumne afegit correctament.");

        } catch (SQLException e) {
            System.out.println("Error en afegir l'alumne: " + e.getMessage());
        }
    }

    @Override
    public void readAlumne() {
        String sql = "SELECT id, nom, cognom, carrer, numero, cp, progenitors FROM Alumnes ORDER BY id";

        try (Connection con = Utils.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Alumnes:");

            boolean hiHaAlumnes = false;
            while (rs.next()) {
                hiHaAlumnes = true;

                Array arr = rs.getArray("progenitors");
                String progenitors = (arr == null)
                        ? "[]"
                        : Arrays.toString((String[]) arr.getArray());

                System.out.println(
                        "ID: " + rs.getInt("id") +
                                " | Nom: " + rs.getString("nom") +
                                " | Cognom: " + rs.getString("cognom") +
                                " | Carrer: " + rs.getString("carrer") +
                                " | Numero: " + rs.getInt("numero") +
                                " | CP: " + rs.getString("cp") +
                                " | Progenitors: " + progenitors
                );
            }

            if (!hiHaAlumnes) {
                System.out.println("No hi ha cap alumne.");
            }

        } catch (SQLException e) {
            System.out.println("Error en llistar els alumnes: " + e.getMessage());
        }
    }

    @Override
    public void deleteAlumne(Alumne alumne) {
        String sql = "DELETE FROM Alumnes WHERE id = ?";

        try (Connection con = Utils.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alumne.getId());

            int filesEliminades = ps.executeUpdate();

            if (filesEliminades > 0) {
                System.out.println("Alumne eliminat correctament.");
            } else {
                System.out.println("No s'ha trobat cap alumne amb aquest ID.");
            }

        } catch (SQLException e) {
            System.out.println("Error en eliminar l'alumne: " + e.getMessage());
        }
    }

    @Override
    public void updateAlumne(Alumne alumne) {
        String sql = "UPDATE Alumnes SET nom = ?, cognom = ?, carrer = ?, numero = ?, " +
                "cp = ?, progenitors = ? WHERE id = ?";

        try (Connection con = Utils.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, alumne.getNom());
            ps.setString(2, alumne.getCognom());
            ps.setString(3, alumne.getCarrer());
            ps.setInt(4, alumne.getNumero());
            ps.setString(5, alumne.getCp());

            Object[] progenitorsArray = (alumne.getProgenitors() == null)
                    ? new Object[0]
                    : alumne.getProgenitors().toArray();
            Array progenitors = con.createArrayOf("text", progenitorsArray);
            ps.setArray(6, progenitors);

            ps.setInt(7, alumne.getId());

            int filesActualitzades = ps.executeUpdate();

            if (filesActualitzades > 0) {
                System.out.println("Alumne actualitzat correctament.");
            } else {
                System.out.println("No s'ha trobat cap alumne amb aquest ID.");
            }

        } catch (SQLException e) {
            System.out.println("Error en actualitzar l'alumne: " + e.getMessage());
        }
    }
}