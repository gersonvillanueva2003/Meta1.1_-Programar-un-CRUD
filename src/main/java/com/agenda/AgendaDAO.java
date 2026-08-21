package com.agenda;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AgendaDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/agenda";
    private static final String USER = "usuario1";
    private static final String PASS = "superpassword";

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public List<Persona> obtenerTodas() {
        List<Persona> personas = new ArrayList<>();
        String query = "SELECT p.id, p.nombre, p.direccion, GROUP_CONCAT(t.telefono) AS telefonos " +
                "FROM Personas p LEFT JOIN Telefonos t ON p.id = t.personaId GROUP BY p.id";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                List<String> tels = new ArrayList<>();
                String telsStr = rs.getString("telefonos");
                if (telsStr != null) tels = Arrays.asList(telsStr.split(","));

                personas.add(new Persona(rs.getInt("id"), rs.getString("nombre"), rs.getString("direccion"), tels));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return personas;
    }

    public void insertarPersona(Persona p) {
        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstP = conn.prepareStatement("INSERT INTO Personas (nombre, direccion) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                pstP.setString(1, p.getNombre());
                pstP.setString(2, p.getDireccion());
                pstP.executeUpdate();

                ResultSet rs = pstP.getGeneratedKeys();
                if (rs.next()) {
                    int id = rs.getInt(1);
                    try (PreparedStatement pstT = conn.prepareStatement("INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)")) {
                        for (String tel : p.getTelefonos()) {
                            pstT.setInt(1, id);
                            pstT.setString(2, tel.trim());
                            pstT.executeUpdate();
                        }
                    }
                }
                conn.commit();
            } catch (SQLException ex) { conn.rollback(); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void actualizarPersona(Persona p) {
        try (Connection conn = conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstP = conn.prepareStatement("UPDATE Personas SET nombre=?, direccion=? WHERE id=?");
                 PreparedStatement pstDel = conn.prepareStatement("DELETE FROM Telefonos WHERE personaId=?");
                 PreparedStatement pstIns = conn.prepareStatement("INSERT INTO Telefonos (personaId, telefono) VALUES (?, ?)")) {

                pstP.setString(1, p.getNombre()); pstP.setString(2, p.getDireccion()); pstP.setInt(3, p.getId()); pstP.executeUpdate();
                pstDel.setInt(1, p.getId()); pstDel.executeUpdate();

                for (String tel : p.getTelefonos()) {
                    pstIns.setInt(1, p.getId()); pstIns.setString(2, tel.trim()); pstIns.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) { conn.rollback(); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void eliminarPersona(int id) {
        try (Connection conn = conectar();
             PreparedStatement pst = conn.prepareStatement("DELETE FROM Personas WHERE id=?")) {
            pst.setInt(1, id);
            pst.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
