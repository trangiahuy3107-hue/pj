package dao;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    // LẤY TOÀN BỘ BÁO CÁO
    public List<BorrowReport> getBorrowReport() {

        List<BorrowReport> list = new ArrayList<>();

        String sql = """
            SELECT studentId, bookId, borrowDate, dueDate, returnDate, quantity,
                   DATEDIFF(DAY, borrowDate, ISNULL(returnDate, GETDATE())) AS borrowDays
            FROM Borrow
            ORDER BY borrowDate DESC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new BorrowReport(
                        rs.getString("studentId"),
                        rs.getString("bookId"),
                        rs.getDate("borrowDate"),
                        rs.getDate("dueDate"),
                        rs.getDate("returnDate"),
                        rs.getInt("quantity"),
                        rs.getInt("borrowDays")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // TÌM KIẾM THEO MÃ SV HOẶC MÃ SÁCH
    public List<BorrowReport> searchBorrowReport(String keyword) {

        List<BorrowReport> list = new ArrayList<>();

        String sql = """
            SELECT studentId, bookId, borrowDate, dueDate, returnDate, quantity,
                   DATEDIFF(DAY, borrowDate, ISNULL(returnDate, GETDATE())) AS borrowDays
            FROM Borrow
            WHERE studentId LIKE ? OR bookId LIKE ?
            ORDER BY borrowDate DESC
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new BorrowReport(
                        rs.getString("studentId"),
                        rs.getString("bookId"),
                        rs.getDate("borrowDate"),
                        rs.getDate("dueDate"),
                        rs.getDate("returnDate"),
                        rs.getInt("quantity"),
                        rs.getInt("borrowDays")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // XÓA BÁO CÁO ĐÃ CHỌN
    public boolean deleteBorrow(String studentId, String bookId, java.sql.Date borrowDate) {

        String sql = """
            DELETE FROM Borrow
            WHERE studentId = ? AND bookId = ? AND borrowDate = ?
        """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, studentId);
            ps.setString(2, bookId);
            ps.setDate(3, borrowDate);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
