package latihan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final JTextField    tfNama   = new JTextField(15);
    private final JTextField    tfNim    = new JTextField(10);
    private final JButton       btnSimpan  = new JButton("Simpan");
    private final JButton       btnUpdate  = new JButton("Update");
    private final JButton       btnHapus   = new JButton("Hapus");
    private final JButton       btnRefresh = new JButton("Refresh");
    private final JLabel        lblStatus  = new JLabel(" ");
    private final DefaultTableModel tableModel;
    private final JTable        table;

    private final MahasiswaDAO  dao = new MahasiswaDAO();
    private int selectedId = -1;

    public MainFrame() {
        super("CRUD Mahasiswa – Thread + invokeLater Demo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 420);
        setLocationRelativeTo(null);

        JPanel pInput = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pInput.setBorder(BorderFactory.createTitledBorder("Data Mahasiswa"));
        pInput.add(new JLabel("Nama:"));  pInput.add(tfNama);
        pInput.add(new JLabel("NIM:"));   pInput.add(tfNim);
        pInput.add(btnSimpan);
        pInput.add(btnUpdate);
        pInput.add(btnHapus);
        pInput.add(btnRefresh);

        lblStatus.setForeground(Color.BLUE);
        JPanel pStatus = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pStatus.add(new JLabel("Status: "));
        pStatus.add(lblStatus);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama", "NIM"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                tfNama.setText((String) tableModel.getValueAt(row, 1));
                tfNim.setText((String) tableModel.getValueAt(row, 2));
            }
        });

        setLayout(new BorderLayout(6, 6));
        add(pInput,  BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(pStatus, BorderLayout.SOUTH);

        btnSimpan.addActionListener(e  -> doSimpan());
        btnUpdate.addActionListener(e  -> doUpdate());
        btnHapus.addActionListener(e   -> doHapus());
        btnRefresh.addActionListener(e -> doRefresh());

        doRefresh();
    }

    private void doSimpan() {
        String nama = tfNama.getText().trim();
        String nim  = tfNim.getText().trim();
        if (nama.isEmpty() || nim.isEmpty()) {
            showStatus("Nama dan NIM tidak boleh kosong!", Color.RED);
            return;
        }

        setButtonsEnabled(false);
        showStatus("Menyimpan...", Color.BLUE);

        new Thread(() -> {
            try {
                dao.tambah(new Mahasiswa(0, nama, nim));
                SwingUtilities.invokeLater(() -> {
                    showStatus("Data berhasil disimpan!", Color.GREEN.darker());
                    clearForm();
                    setButtonsEnabled(true);
                    doRefresh();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStatus("Error: " + ex.getMessage(), Color.RED);
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void doUpdate() {
        if (selectedId < 0) { showStatus("Pilih baris dulu!", Color.RED); return; }

        String nama = tfNama.getText().trim();
        String nim  = tfNim.getText().trim();

        setButtonsEnabled(false);
        showStatus("Mengupdate...", Color.BLUE);

        new Thread(() -> {
            try {
                dao.update(new Mahasiswa(selectedId, nama, nim));
                SwingUtilities.invokeLater(() -> {
                    showStatus("Data berhasil diupdate!", Color.GREEN.darker());
                    clearForm();
                    setButtonsEnabled(true);
                    doRefresh();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStatus("Error: " + ex.getMessage(), Color.RED);
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void doHapus() {
        if (selectedId < 0) { showStatus("Pilih baris dulu!", Color.RED); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Hapus data ID " + selectedId + "?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        setButtonsEnabled(false);
        showStatus("Menghapus...", Color.BLUE);

        new Thread(() -> {
            try {
                dao.hapus(selectedId);
                SwingUtilities.invokeLater(() -> {
                    showStatus("Data berhasil dihapus!", Color.GREEN.darker());
                    clearForm();
                    setButtonsEnabled(true);
                    doRefresh();
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStatus("Error: " + ex.getMessage(), Color.RED);
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void doRefresh() {
        setButtonsEnabled(false);
        showStatus("Memuat data...", Color.BLUE);

        new Thread(() -> {
            try {
                List<Mahasiswa> list = dao.getAll();
                SwingUtilities.invokeLater(() -> {
                    tableModel.setRowCount(0);
                    for (Mahasiswa m : list) {
                        tableModel.addRow(new Object[]{m.getId(), m.getNama(), m.getNim()});
                    }
                    showStatus("Data dimuat: " + list.size() + " baris.", Color.DARK_GRAY);
                    setButtonsEnabled(true);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    showStatus("Gagal memuat: " + ex.getMessage(), Color.RED);
                    setButtonsEnabled(true);
                });
            }
        }).start();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnSimpan.setEnabled(enabled);
        btnUpdate.setEnabled(enabled);
        btnHapus.setEnabled(enabled);
        btnRefresh.setEnabled(enabled);
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }

    private void clearForm() {
        tfNama.setText("");
        tfNim.setText("");
        selectedId = -1;
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
