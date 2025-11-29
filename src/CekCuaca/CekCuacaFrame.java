
package CekCuaca;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ItemEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.json.JSONObject;

public class CekCuacaFrame extends javax.swing.JFrame {

     private static final String API_KEY = "b4c43c085bae66be80219e255ba7ddbe";
    private DefaultTableModel tableModel;

    // ❗❗ HANYA ADA SATU WeatherData ❗❗
    private static class WeatherData {
        String kota;
        double suhu;
        String kondisi;
        long waktu;

        WeatherData(String kota, double suhu, String kondisi, long waktu) {
            this.kota = kota;
            this.suhu = suhu;
            this.kondisi = kondisi;
            this.waktu = waktu;
        }
    }

    
    
    public CekCuacaFrame() {
        initComponents();
        setLocationRelativeTo(null);

        getContentPane().setBackground(new Color(243, 246, 250));
        jPanel1.setBackground(new Color(41, 128, 185));
        jPanel2.setBackground(new Color(243, 246, 250));

        jLabel1.setForeground(Color.WHITE);
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 20));

        btnCekCuaca.setBackground(new Color(46, 204, 113));
        btnCekCuaca.setForeground(Color.WHITE);

        btnFavorit.setBackground(new Color(52, 152, 219));
        btnFavorit.setForeground(Color.WHITE);

        btnSimpanData.setBackground(new Color(52, 73, 94));
        btnSimpanData.setForeground(Color.WHITE);

        btnLoadData.setBackground(new Color(127, 140, 141));
        btnLoadData.setForeground(Color.WHITE);

        tblRiwayatCuaca.setDefaultEditor(Object.class, null);

        tableModel = new DefaultTableModel(
                new Object[]{"Kota", "Suhu (°C)", "Kondisi", "Waktu"},
                0
        );
        tblRiwayatCuaca.setModel(tableModel);

        cbFavorit.setModel(new DefaultComboBoxModel<>(new String[]{"(Belum ada favorit)"}));

        resetTampilan();
    }

    private void cekCuaca() {
        String kota = txtKota.getText().trim();
        if (kota.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama kota terlebih dahulu!");
            return;
        }

        try {
            WeatherData data = fetchWeather(kota);
            tampilkanCuaca(data);
            tambahKeRiwayat(data);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Kota tidak ditemukan atau server error!");
        }
    }

    private WeatherData fetchWeather(String kota) throws Exception {
        String urlStr = "https://api.openweathermap.org/data/2.5/weather?q="
                + kota + "&appid=" + API_KEY + "&units=metric&lang=id";

        HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;

        while ((line = in.readLine()) != null)
            sb.append(line);
        in.close();

        JSONObject json = new JSONObject(sb.toString());

        return new WeatherData(
                kota,
                json.getJSONObject("main").getDouble("temp"),
                json.getJSONArray("weather").getJSONObject(0).getString("description"),
                json.getLong("dt") * 1000
        );
    }

    private void tampilkanCuaca(WeatherData data) {
        lblKotaTerpilih.setText("Kota   : " + data.kota);
        lblSuhu.setText(String.format("Suhu  :  %.1f °C", data.suhu));
        lblKondisi.setText("Cuaca :  " + capitalize(data.kondisi));

        String icon = "☁";
        String k = data.kondisi.toLowerCase();
        if (k.contains("rain")) icon = "🌧";
        if (k.contains("clear")) icon = "☀";
        if (k.contains("snow")) icon = "❄";
        if (k.contains("storm") || k.contains("thunder")) icon = "⛈";

        lblIcon.setText(icon);
        lblIcon.setFont(lblIcon.getFont().deriveFont(50f));
    }

    private void tambahKeRiwayat(WeatherData data) {
        String waktu = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date(data.waktu));
        tableModel.addRow(new Object[]{
            data.kota,
            String.format("%.1f", data.suhu),
            capitalize(data.kondisi),
            waktu
        });
    }

    private void tambahFavorit() {
        String kota = txtKota.getText().trim();
        if (kota.isEmpty()) return;

        ComboBoxModel<String> model = cbFavorit.getModel();
        for (int i = 0; i < model.getSize(); i++) {
            if (kota.equalsIgnoreCase(model.getElementAt(i))) {
                JOptionPane.showMessageDialog(this, "Kota sudah ada di favorit.");
                return;
            }
        }

        if (cbFavorit.getItemAt(0).equals("(Belum ada favorit)")) {
            cbFavorit.removeAllItems();
        }

        cbFavorit.addItem(kota);
    }

    private void pilihDariFavorit() {
        String kotaFav = (String) cbFavorit.getSelectedItem();
        if (kotaFav == null || kotaFav.equals("(Belum ada favorit)")) return;
        txtKota.setText(kotaFav);
        cekCuaca();
    }

    private void simpanData() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                bw.write(
                        tableModel.getValueAt(i, 0) + "," +
                                tableModel.getValueAt(i, 1) + "," +
                                tableModel.getValueAt(i, 2) + "," +
                                tableModel.getValueAt(i, 3)
                );
                bw.newLine();
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data!");
        }
    }

    private void loadData() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            tableModel.setRowCount(0);

            String line;
            while ((line = br.readLine()) != null) {
                tableModel.addRow(line.split(","));
            }

            JOptionPane.showMessageDialog(this, "Data berhasil dibaca.");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file!");
        }
    }

    private void resetTampilan() {
        lblKotaTerpilih.setText("Kota   : -");
        lblSuhu.setText("Suhu  : -");
        lblKondisi.setText("Cuaca : -");
        lblIcon.setText("");
    }

    private String capitalize(String t) {
        return (t == null || t.isEmpty()) ? t : t.substring(0, 1).toUpperCase() + t.substring(1);
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        btnCekCuaca = new javax.swing.JButton();
        lblSuhu = new javax.swing.JLabel();
        lblKondisi = new javax.swing.JLabel();
        lblIcon = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        cbFavorit = new javax.swing.JComboBox<>();
        btnFavorit = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRiwayatCuaca = new javax.swing.JTable();
        btnSimpanData = new javax.swing.JButton();
        btnLoadData = new javax.swing.JButton();
        lblKotaTerpilih = new javax.swing.JLabel();
        txtKota = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Aplikasi Cek Cuaca");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(250, 250, 250)
                .addComponent(jLabel1))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(jLabel1))
        );

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel2.setText("Pilih Kota");
        jPanel2.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 20, -1, -1));

        btnCekCuaca.setText("Cek Cuaca");
        btnCekCuaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekCuacaActionPerformed(evt);
            }
        });
        jPanel2.add(btnCekCuaca, new org.netbeans.lib.awtextra.AbsoluteConstraints(514, 16, -1, -1));

        lblSuhu.setText("Suhu  :");
        jPanel2.add(lblSuhu, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 108, -1, -1));

        lblKondisi.setText("Cuaca :");
        jPanel2.add(lblKondisi, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 146, -1, -1));

        lblIcon.setText("Gambar :");
        jPanel2.add(lblIcon, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 184, -1, -1));

        jLabel6.setText("Tambahkan Kota Ke Favorit");
        jPanel2.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 283, -1, -1));

        cbFavorit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbFavorit.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbFavoritItemStateChanged(evt);
            }
        });
        jPanel2.add(cbFavorit, new org.netbeans.lib.awtextra.AbsoluteConstraints(227, 280, 213, -1));

        btnFavorit.setText("Tambah Favorit");
        btnFavorit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFavoritActionPerformed(evt);
            }
        });
        jPanel2.add(btnFavorit, new org.netbeans.lib.awtextra.AbsoluteConstraints(458, 279, -1, -1));

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel7.setText("Riwayat Cuaca");
        jPanel2.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 340, -1, -1));

        tblRiwayatCuaca.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblRiwayatCuaca);

        jPanel2.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(5, 378, 660, 312));

        btnSimpanData.setText("Simpan Data");
        btnSimpanData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanDataActionPerformed(evt);
            }
        });
        jPanel2.add(btnSimpanData, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 700, 132, -1));

        btnLoadData.setText("Load Data");
        btnLoadData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadDataActionPerformed(evt);
            }
        });
        jPanel2.add(btnLoadData, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 700, 132, -1));

        lblKotaTerpilih.setText("Kota   :");
        jPanel2.add(lblKotaTerpilih, new org.netbeans.lib.awtextra.AbsoluteConstraints(15, 72, -1, -1));
        jPanel2.add(txtKota, new org.netbeans.lib.awtextra.AbsoluteConstraints(125, 17, 351, -1));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 100, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jPanel2.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(470, 770, -1, 0));

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanDataActionPerformed
        simpanData();
    }//GEN-LAST:event_btnSimpanDataActionPerformed

    private void btnCekCuacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekCuacaActionPerformed
        cekCuaca();
    }//GEN-LAST:event_btnCekCuacaActionPerformed

    private void btnFavoritActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFavoritActionPerformed
        tambahFavorit();
    }//GEN-LAST:event_btnFavoritActionPerformed

    private void cbFavoritItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbFavoritItemStateChanged
        pilihDariFavorit();
cekCuaca();
    }//GEN-LAST:event_cbFavoritItemStateChanged

    private void btnLoadDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoadDataActionPerformed
        loadData();
    }//GEN-LAST:event_btnLoadDataActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {}
        
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new CekCuacaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCekCuaca;
    private javax.swing.JButton btnFavorit;
    private javax.swing.JButton btnLoadData;
    private javax.swing.JButton btnSimpanData;
    private javax.swing.JComboBox<String> cbFavorit;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblKondisi;
    private javax.swing.JLabel lblKotaTerpilih;
    private javax.swing.JLabel lblSuhu;
    private javax.swing.JTable tblRiwayatCuaca;
    private javax.swing.JTextField txtKota;
    // End of variables declaration//GEN-END:variables
}
