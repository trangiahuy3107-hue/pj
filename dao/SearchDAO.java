package dao;

import database.DBConnection;

import javax.swing.table.DefaultTableModel;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class SearchDAO {

    //1️⃣ TÌM KIẾM SÁCH → HIỆN AI ĐANG MƯỢN
    public static void searchBookWithBorrower(DefaultTableModel model, String keyword) {
        model.setRowCount(0);

        String sql = """
            SELECT 
                b.id AS bookId,
                b.title,
                b.author,
                br.studentId,
                s.name AS studentName,
                br.borrowDate,
                br.dueDate,
                br.quantity
            FROM Books b
            LEFT JOIN Borrow br 
                ON b.id = br.bookId AND br.returnDate IS NULL
            LEFT JOIN Students s 
                ON br.studentId = s.id
            WHERE b.title LIKE ? OR b.author LIKE ?
            ORDER BY b.id
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String key = "%" + keyword + "%";
            ps.setString(1, key);
            ps.setString(2, key);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("bookId"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("studentId"),
                        rs.getString("studentName"),
                        rs.getDate("borrowDate"),
                        rs.getDate("dueDate"),
                        rs.getInt("quantity")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //2️⃣ TÌM KIẾM SINH VIÊN → HIỆN SÁCH ĐANG MƯỢN
    public static void searchStudentWithBorrowedBooks(DefaultTableModel model, String studentId) {
        model.setRowCount(0);

        String sql = """
            SELECT
                s.id AS studentId,
                s.name,
                b.id AS bookId,
                b.title,
                br.borrowDate,
                br.dueDate,
                br.quantity
            FROM Students s
            LEFT JOIN Borrow br 
                ON s.id = br.studentId AND br.returnDate IS NULL
            LEFT JOIN Books b 
                ON br.bookId = b.id
            WHERE s.id LIKE ?
            ORDER BY br.borrowDate DESC
        """;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + studentId + "%");

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("studentId"),
                        rs.getString("name"),
                        rs.getString("bookId"),
                        rs.getString("title"),
                        rs.getDate("borrowDate"),
                        rs.getDate("dueDate"),
                        rs.getInt("quantity")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
