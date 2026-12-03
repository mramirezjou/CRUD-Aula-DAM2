package org.ModelDAOImpl;

import org.BD.PostgresConnection;
import org.Model.Alumne;
import org.Model.ModulsProfessionals;
import org.ModelDAO.AlumneDAO;
import org.ModelDAO.ModulsProfessionalsDAO;

import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;

public class AlumneDAOImpl implements AlumneDAO {

    // Els noms dels mòduls es consulten a la BD dels Moduls Professionals (MySQL)
    private final ModulsProfessionalsDAO modulsDAO = new ModulsProfessionalsDAOImpl();

    @Override
    public void addAlumne(Alumne alumne) {
        String sql = "INSERT INTO Alumnes (nom, cognom, carrer, numero, cp, progenitors) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, alumne.getNom());
            ps.setString(2, alumne.getCognom());
            ps.setString(3, alumne.getCarrer());
            ps.setInt(4, alumne.getNumero());
            ps.setString(5, alumne.getCp());

            Object[] progenitorsArray = (alumne.getProgenitors() == null)
                    ? new Object[0]
                    : alumne.getProgenitors().toArray();
            ps.setArray(6, con.createArrayOf("text", progenitorsArray));

            ps.executeUpdate();

            System.out.println("Alumne afegit correctament.");

        } catch (SQLException e) {
            System.out.println("Error en afegir l'alumne: " + e.getMessage());
        }
    }

    @Override
    public void readAlumne() {
        String sql = "SELECT id, nom, cognom, carrer, numero, cp, progenitors, moduls FROM Alumnes ORDER BY id";

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("Alumnes:");

            boolean hiHaAlumnes = false;
            while (rs.next()) {
                hiHaAlumnes = true;

                Array arr = rs.getArray("progenitors");
                ArrayList<String> progenitors = new ArrayList<>();
                if (arr != null) {
                    progenitors.addAll(Arrays.asList((String[]) arr.getArray()));
                }

                Alumne alumne = new Alumne(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("cognom"),
                        rs.getString("carrer"),
                        rs.getInt("numero"),
                        rs.getString("cp"),
                        progenitors
                );

                // IDs dels mòduls -> objectes amb nom (consultat a MySQL)
                ArrayList<String> nomsModuls = new ArrayList<>();
                Array arrModuls = rs.getArray("moduls");
                if (arrModuls != null) {
                    for (Integer idModul : (Integer[]) arrModuls.getArray()) {
                        ModulsProfessionals mp = modulsDAO.findById(idModul);
                        if (mp != null) {
                            alumne.getModuls().add(mp);
                            nomsModuls.add(mp.getNom());
                        } else {
                            nomsModuls.add("(modul " + idModul + " inexistent)");
                        }
                    }
                }

                System.out.println(
                        "ID: " + alumne.getId() +
                                " | Nom: " + alumne.getNom() +
                                " | Cognom: " + alumne.getCognom() +
                                " | Carrer: " + alumne.getCarrer() +
                                " | Numero: " + alumne.getNumero() +
                                " | CP: " + alumne.getCp() +
                                " | Progenitors: " + alumne.getProgenitors() +
                                " | Moduls: " + nomsModuls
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

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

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
        // No toca la columna moduls: les matrícules es conserven
        String sql = "UPDATE Alumnes SET nom = ?, cognom = ?, carrer = ?, numero = ?, " +
                "cp = ?, progenitors = ? WHERE id = ?";

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, alumne.getNom());
            ps.setString(2, alumne.getCognom());
            ps.setString(3, alumne.getCarrer());
            ps.setInt(4, alumne.getNumero());
            ps.setString(5, alumne.getCp());

            Object[] progenitorsArray = (alumne.getProgenitors() == null)
                    ? new Object[0]
                    : alumne.getProgenitors().toArray();
            ps.setArray(6, con.createArrayOf("text", progenitorsArray));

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

    private boolean existeixAlumne(Connection con, int idAlumne) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT 1 FROM Alumnes WHERE id = ?")) {
            ps.setInt(1, idAlumne);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void matricular(int idAlumne, int idModul) {
        // Comprova que el modul existeix a la BD de Moduls Professionals (MySQL)
        if (modulsDAO.findById(idModul) == null) {
            System.out.println("No s'ha trobat cap modul amb aquest ID.");
            return;
        }

        String sql = "UPDATE Alumnes " +
                "SET moduls = array_append(COALESCE(moduls, '{}'::integer[]), ?) " +
                "WHERE id = ? AND NOT (? = ANY(COALESCE(moduls, '{}'::integer[])))";

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try {
            if (!existeixAlumne(con, idAlumne)) {
                System.out.println("No s'ha trobat cap alumne amb aquest ID.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idModul);
                ps.setInt(2, idAlumne);
                ps.setInt(3, idModul);

                if (ps.executeUpdate() > 0) {
                    System.out.println("Alumne matriculat correctament.");
                } else {
                    System.out.println("L'alumne ja esta matriculat a aquest modul.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en matricular l'alumne: " + e.getMessage());
        }
    }

    @Override
    public void desmatricular(int idAlumne, int idModul) {
        String sql = "UPDATE Alumnes SET moduls = array_remove(moduls, ?) " +
                "WHERE id = ? AND ? = ANY(COALESCE(moduls, '{}'::integer[]))";

        Connection con = PostgresConnection.getInstance().getConnection();
        if (con == null) return;

        try {
            if (!existeixAlumne(con, idAlumne)) {
                System.out.println("No s'ha trobat cap alumne amb aquest ID.");
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, idModul);
                ps.setInt(2, idAlumne);
                ps.setInt(3, idModul);

                if (ps.executeUpdate() > 0) {
                    System.out.println("Alumne desmatriculat correctament.");
                } else {
                    System.out.println("L'alumne no esta matriculat a aquest modul.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error en desmatricular l'alumne: " + e.getMessage());
        }
    }
}