package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.Student;

public class StudentDAO {

    // INSERT
    public static boolean insert(String id, String name, String clazz) {

        String sql = "INSERT INTO Students(id, name, class) VALUES (?,?,?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, id);
            ps.setString(2, name);
            ps.setString(3, clazz);

            int row = ps.executeUpdate();
            return row > 0;

        } catch (Exception e) {
            System.out.println("❌ LỖI THÊM SINH VIÊN");
            e.printStackTrace();
        }
        return false;
    }

    // GET ALL
    public static List<Student> getAll() {

        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM Students";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Student(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("class")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    // DELETE STUDENT
    public static boolean delete(String studentId) {

        String checkSQL = """
            SELECT COUNT(*)
            FROM Borrow
            WHERE studentId = ? AND returnDate IS NULL
        """;

        String deleteSQL = "DELETE FROM Students WHERE id = ?";

        try (Connection con = DBConnection.getConnection()) {

            //  Kiểm tra sinh viên đang mượn sách
            try (PreparedStatement ps = con.prepareStatement(checkSQL)) {
                ps.setString(1, studentId);
                ResultSet rs = ps.executeQuery();
                if (rs.next() && rs.getInt(1) > 0) {
                    return false; // đang mượn → không cho xóa
                }
            }

            //  Xóa sinh viên
            try (PreparedStatement ps = con.prepareStatement(deleteSQL)) {
                ps.setString(1, studentId);
                ps.executeUpdate();
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
