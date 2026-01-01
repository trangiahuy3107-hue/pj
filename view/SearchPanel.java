package view;

import dao.SearchDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class SearchPanel extends JPanel {

    public SearchPanel() {
        setLayout(new BorderLayout(10,10));

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("📚 Tìm kiếm sách", createBookSearchPanel());
        tabbedPane.addTab("👨‍🎓 Tìm kiếm sinh viên", createStudentSearchPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

       //TAB 1: TÌM KIẾM SÁCH → AI ĐANG MƯỢN
    private JPanel createBookSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));

        JPanel top = new JPanel();
        JTextField txtKey = new JTextField(25);
        JButton btnSearch = new JButton("Tìm");

        top.add(new JLabel("Tên sách / Tác giả"));
        top.add(txtKey);
        top.add(btnSearch);
        panel.add(top, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                        "Mã sách","Tên sách","Tác giả",
                        "Mã SV","Tên SV","Ngày mượn","Hạn trả","Số lượng"
                }, 0
        );

        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e ->
                SearchDAO.searchBookWithBorrower(model, txtKey.getText().trim())
        );

        return panel;
    }

       //TAB 2: TÌM KIẾM SINH VIÊN → SÁCH ĐANG MƯỢN
    private JPanel createStudentSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(10,10));

        JPanel top = new JPanel();
        JTextField txtStudentId = new JTextField(20);
        JButton btnSearch = new JButton("Tìm");

        top.add(new JLabel("Mã sinh viên"));
        top.add(txtStudentId);
        top.add(btnSearch);
        panel.add(top, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{
                        "Mã SV","Tên SV",
                        "Mã sách","Tên sách","Ngày mượn","Hạn trả","Số lượng"
                }, 0
        );

        JTable table = new JTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnSearch.addActionListener(e ->
                SearchDAO.searchStudentWithBorrowedBooks(
                        model,
                        txtStudentId.getText().trim()
                )
        );

        return panel;
    }
}
