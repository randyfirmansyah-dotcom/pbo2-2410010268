/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package id.ac.uniska.pbo2.p11;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
/**
 *
 * @author MyBook Hype AMD
 */
public class CrudAnggotaKonsol {
    public static void main(String[] args) throws SQLException {
        String npm = "2410099999";
        tampilkanSemua();
        int id = tambah(npm, "Anggota Uji", "Teknik Informatika", "uji@contoh.com");
        System.out.println("\nAnggota baru disimpan dengan id " + id);
        cariNama("Uji");
        ubahEmail(npm, "ujibaru@contoh.com");
        hapusNpm(npm);
        tampilkanSemua();

        System.out.println("\nMencoba menghapus anggota 2410010001:");
        try {
            hapusNpm("2410010001");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Ditolak MySQL: " + e.getMessage());
        }
    }

    static int tambah(String npm, String nama, String prodi, String email)
            throws SQLException {
        String sql = "INSERT INTO anggota (npm, nama, prodi, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql,
                     Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, npm);
            ps.setString(2, nama);
            ps.setString(3, prodi);
            ps.setString(4, email);
            ps.executeUpdate();
            try (ResultSet kunci = ps.getGeneratedKeys()) {
                kunci.next();
                return kunci.getInt(1);
            }
        }
    }

    static void tampilkanSemua() throws SQLException {
        String sql = "SELECT npm, nama, prodi FROM anggota ORDER BY npm";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nDaftar anggota:");
            while (rs.next()) {
                System.out.printf("%-10s  %-20s %s%n", rs.getString("npm"),
                        rs.getString("nama"), rs.getString("prodi"));
            }
        }
    }

    static void cariNama(String kata) throws SQLException {
        String sql = "SELECT npm, nama FROM anggota WHERE nama LIKE ? ORDER BY nama";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\nHasil pencarian \"" + kata + "\":");
                while (rs.next()) {
                    System.out.println("  " + rs.getString("npm") + " " + rs.getString("nama"));
                }
            }
        }
    }

    static void ubahEmail(String npm, String email) throws SQLException {
        String sql = "UPDATE anggota SET email = ? WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, npm);
            System.out.println("\nEmail diubah, baris terpengaruh: " + ps.executeUpdate());
        }
    }

    static void hapusNpm(String npm) throws SQLException {
        String sql = "DELETE FROM anggota WHERE npm = ?";
        try (Connection conn = KoneksiDatabase.buka();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, npm);
            System.out.println("Anggota dihapus, baris terpengaruh: " + ps.executeUpdate());
        }
    }
}
