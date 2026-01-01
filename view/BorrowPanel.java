package view;

import dao.BorrowDAO;
import dao.BookDAO;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BorrowPanel extends JPanel {

    private JTextField txtStudentId, txtBookId, txtQuantity, txtBorrowDays;
    private JButton btnBorrow, btnReturn;

    private BorrowDAO borrowDAO;
    private ReportPanel reportPanel;
    private BookPanel bookPanel;

    public BorrowPanel(ReportPanel reportPanel, BookPanel bookPanel) {

        this.reportPanel = reportPanel;
        this.bookPanel = bookPanel;
        borrowDAO = new BorrowDAO();

        setLayout(new GridLayout(6, 2, 5, 5));

        txtStudentId = new JTextField();
        txtBookId = new JTextField();
        txtQuantity = new JTextField();
        txtBorrowDays = new JTextField("7"); // mặc định 7 ngày

        btnBorrow = new JButton("Mượn sách");
        btnReturn = new JButton("Trả sách");

        add(new JLabel("Mã SV:"));
        add(txtStudentId);

        add(new JLabel("Mã sách:"));
        add(txtBookId);

        add(new JLabel("Số lượng:"));
        add(txtQuantity);

        add(new JLabel("Số ngày mượn:"));
        add(txtBorrowDays);

        add(btnBorrow);
        add(btnReturn);

        // ================= MƯỢN SÁCH =================
        btnBorrow.addActionListener(e -> {

            String studentId = txtStudentId.getText().trim();
            String bookId = txtBookId.getText().trim();

            int qty, days;
            try {
                qty = Integer.parseInt(txtQuantity.getText().trim());
                days = Integer.parseInt(txtBorrowDays.getText().trim());
                if (qty <= 0 || days <= 0) throw new NumberFormatException();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Số lượng hoặc số ngày mượn không hợp lệ!");
                return;
            }

            if (borrowDAO.borrowBook(studentId, bookId, qty, days)) {

                LocalDate dueDate = LocalDate.now().plusDays(days);
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

                JOptionPane.showMessageDialog(this,
                        "✅ Mượn thành công!\nHạn trả: " + dueDate.format(fmt));

                reportPanel.refreshReport();
                bookPanel.getModel().setRowCount(0);
                BookDAO.load(bookPanel.getModel());

            } else {
                JOptionPane.showMessageDialog(this, "❌ Mượn thất bại!");
            }
        });

        // ================= TRẢ SÁCH =================
        btnReturn.addActionListener(e -> {

            String studentId = txtStudentId.getText().trim();
            String bookId = txtBookId.getText().trim();

            if (borrowDAO.returnBook(studentId, bookId)) {

                JOptionPane.showMessageDialog(this, "✅ Trả thành công!");
                reportPanel.refreshReport();
                bookPanel.getModel().setRowCount(0);
                BookDAO.load(bookPanel.getModel());

            } else {
                JOptionPane.showMessageDialog(this, "❌ Trả thất bại!");
            }
        });
    }
}
