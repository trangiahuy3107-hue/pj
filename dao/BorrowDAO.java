package dao;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BorrowDAO {

//MƯỢN SÁCH (CÓ SỐ NGÀY MƯỢN)
    public boolean borrowBook(String studentId, String bookId, int quantity, int days) {

        String checkBookSQL = "SELECT quantity FROM Books WHERE id=?";
        String insertBorrowSQL =
                "INSERT INTO Borrow(studentId, bookId, borrowDate, dueDate, quantity) " +
                        "VALUES (?, ?, GETDATE(), DATEADD(DAY, ?, GETDATE()), ?)";
        String updateBookSQL =
                "UPDATE Books SET quantity = quantity - ? WHERE id=?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int currentQty;

            // 1. Kiểm tra số lượng sách
            try (PreparedStatement ps = conn.prepareStatement(checkBookSQL)) {
                ps.setString(1, bookId);
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    conn.rollback();
                    return false;
                }

                currentQty = rs.getInt("quantity");
                if (currentQty < quantity) {
                    conn.rollback();
                    return false;
                }
            }

            // 2. Ghi phiếu mượn + hạn trả
            try (PreparedStatement ps = conn.prepareStatement(insertBorrowSQL)) {
                ps.setString(1, studentId);
                ps.setString(2, bookId);
                ps.setInt(3, days);     // số ngày mượn
                ps.setInt(4, quantity);
                ps.executeUpdate();
            }

            // 3. Trừ số lượng sách
            try (PreparedStatement ps = conn.prepareStatement(updateBookSQL)) {
                ps.setInt(1, quantity);
                ps.setString(2, bookId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // MƯỢN SÁCH (HÀM CŨ – GỌI LẠI HÀM MỚI)
    public boolean borrowBook(String studentId, String bookId, int quantity) {
        int defaultDays = 7; // mặc định 7 ngày
        return borrowBook(studentId, bookId, quantity, defaultDays);
    }

    // TRẢ SÁCH
    public boolean returnBook(String studentId, String bookId) {

        String selectQtySQL =
                "SELECT quantity FROM Borrow WHERE studentId=? AND bookId=? AND returnDate IS NULL";
        String updateBorrowSQL =
                "UPDATE Borrow SET returnDate=GETDATE() " +
                        "WHERE studentId=? AND bookId=? AND returnDate IS NULL";
        String updateBookSQL =
                "UPDATE Books SET quantity = quantity + ? WHERE id=?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            int totalQty = 0;

            // 1. Lấy tổng số lượng mượn chưa trả
            try (PreparedStatement ps = conn.prepareStatement(selectQtySQL)) {
                ps.setString(1, studentId);
                ps.setString(2, bookId);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    totalQty += rs.getInt("quantity");
                }
            }

            if (totalQty == 0) {
                conn.rollback();
                return false;
            }

            // 2. Cập nhật ngày trả
            try (PreparedStatement ps = conn.prepareStatement(updateBorrowSQL)) {
                ps.setString(1, studentId);
                ps.setString(2, bookId);
                ps.executeUpdate();
            }

            // 3. Cộng lại số lượng sách
            try (PreparedStatement ps = conn.prepareStatement(updateBookSQL)) {
                ps.setInt(1, totalQty);
                ps.setString(2, bookId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
