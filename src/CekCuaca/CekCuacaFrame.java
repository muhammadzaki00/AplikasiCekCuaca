
package CekCuaca;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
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
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.json.JSONObject;

public class CekCuacaFrame extends javax.swing.JFrame {

    private static final String API_KEY = "b4c43c085bae66be80219e255ba7ddbe";  // ganti dengan API openweathermap.org
    private DefaultTableModel tableModel;
    
    
    public CekCuacaFrame() {
        initComponents();
         setLocationRelativeTo(null);

    getContentPane().setBackground(new Color(243, 246, 250));
    jPanel1.setBackground(new Color(41, 128, 185));
    jPanel2.setBackground(new Color(243, 246, 250));

    btnCekCuaca.setBackground(new Color(46, 204, 113));
    btnCekCuaca.setForeground(Color.WHITE);

    btnFavorit.setBackground(new Color(52, 152, 219));
    btnFavorit.setForeground(Color.WHITE);

    btnSimpanData.setBackground(new Color(52, 73, 94));
    btnSimpanData.setForeground(Color.WHITE);

    btnLoadData.setBackground(new Color(127, 140, 141));
    btnLoadData.setForeground(Color.WHITE);

    lblSuhu.setFont(new Font("Segoe UI", Font.BOLD, 18));
    lblKondisi.setFont(new Font("Segoe UI", Font.PLAIN, 16));
    
    tblRiwayatCuaca.setDefaultEditor(Object.class, null);
    

        // Tabel model
        tableModel = new DefaultTableModel(
                new Object[]{"Kota", "Suhu (°C)", "Kondisi", "Waktu"},
                0
        );
        tblRiwayatCuaca.setModel(tableModel);

        // Isi contoh kota
        cbKota.setModel(new DefaultComboBoxModel<>(new String[]{
            "Jakarta", "Bandung", "Surabaya", "Yogyakarta",
            "Medan", "Denpasar", "Tokyo", "Singapore", "New York"
        }));

        cbFavorit.setModel(new DefaultComboBoxModel<>(new String[]{"(Belum ada favorit)"}));
    }

    private void tampilkanCuaca(WeatherData data) {
        lblSuhu.setText(String.format("%.1f °C", data.suhu));
        lblKondisi.setText(capitalize(data.kondisi));
        lblKotaTerpilih.setText("Kota: " + data.kota);

        // Pilih icon berdasarkan kondisi (pakai emoji biar simple)
        String k = data.kondisi.toLowerCase();
        String icon = "☁️";
        if (k.contains("rain")) icon = "🌧️";
        else if (k.contains("cloud")) icon = "☁️";
        else if (k.contains("clear")) icon = "☀️";
        else if (k.contains("storm") || k.contains("thunder")) icon = "⛈️";
        else if (k.contains("snow")) icon = "❄️";

        lblIcon.setText(icon);
        lblIcon.setFont(lblIcon.getFont().deriveFont(40f));
    }

    private void tambahKeRiwayat(WeatherData data) {
        String waktu = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date(data.waktuEpoch * 1000));
        tableModel.addRow(new Object[]{
            data.kota,
            String.format("%.1f", data.suhu),
            capitalize(data.kondisi),
            waktu
        });
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    // ====== FAVORIT ======
    private void tambahFavorit() {
        String kota = (String) cbKota.getSelectedItem();
        if (kota == null || kota.isEmpty()) return;

        ComboBoxModel<String> model = cbFavorit.getModel();
        for (int i = 0; i < model.getSize(); i++) {
            if (kota.equalsIgnoreCase(model.getElementAt(i))) {
                JOptionPane.showMessageDialog(this, "Kota sudah ada di favorit.");
                return;
            }
        }

        if (cbFavorit.getItemCount() == 1 && cbFavorit.getItemAt(0).equals("(Belum ada favorit)")) {
            cbFavorit.removeAllItems();
        }

        cbFavorit.addItem(kota);
        JOptionPane.showMessageDialog(this, "Kota ditambahkan ke favorit.");
    }

    private void pilihDariFavorit() {
        String kotaFav = (String) cbFavorit.getSelectedItem();
        if (kotaFav == null || kotaFav.equals("(Belum ada favorit)")) return;
        cbKota.setSelectedItem(kotaFav);
    }

    // ====== SIMPAN & LOAD CSV ======
    private void simpanData() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // header
            bw.write("kota,suhu,kondisi,waktu");
            bw.newLine();

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String kota = tableModel.getValueAt(i, 0).toString();
                String suhu = tableModel.getValueAt(i, 1).toString();
                String kondisi = tableModel.getValueAt(i, 2).toString();
                String waktu = tableModel.getValueAt(i, 3).toString();

                bw.write(kota + "," + suhu + "," + kondisi + "," + waktu);
                bw.newLine();
            }

            JOptionPane.showMessageDialog(this, "Data berhasil disimpan.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file:\n" + e.getMessage());
        }
    }

    private void loadData() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) return;

        File file = chooser.getSelectedFile();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            tableModel.setRowCount(0); // hapus data lama
            String line = br.readLine(); // skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    tableModel.addRow(new Object[]{
                        parts[0], parts[1], parts[2], parts[3]
                    });
                }
            }
            JOptionPane.showMessageDialog(this, "Data berhasil dibaca.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca file:\n" + e.getMessage());
        }
    }

    // ====== RESET UI (opsional) ======
    private void resetTampilan() {
        lblSuhu.setText("Suhu: -");
        lblKondisi.setText("Kondisi: -");
        lblIcon.setText("");
        lblKotaTerpilih.setText("Kota: -");
    }
    
     private void initCustomUI(){
        getContentPane().setBackground(new Color(245, 245, 245));
        jPanel1.setBackground(new Color(52,152,219));
        jLabel1.setForeground(Color.WHITE);
        jLabel1.setFont(new Font("Segoe UI", Font.BOLD, 20));

        btnCekCuaca.setBackground(new Color(46, 204, 113));
        btnCekCuaca.setForeground(Color.WHITE);

        btnFavorit.setBackground(new Color(241, 196, 15));
        btnFavorit.setForeground(Color.WHITE);

        btnSimpanData.setBackground(new Color(52,152,219));
        btnSimpanData.setForeground(Color.WHITE);

        btnLoadData.setBackground(new Color(155, 89, 182));
        btnLoadData.setForeground(Color.WHITE);

        btnCekCuaca.setVisible(false); // karena sudah auto update
    }

    private void initTable(){
        tableModel = new DefaultTableModel();
        tableModel.addColumn("Tanggal");
        tableModel.addColumn("Kota");
        tableModel.addColumn("Suhu");
        tableModel.addColumn("Cuaca");
        tblRiwayatCuaca.setModel(tableModel);
    }

    private void initEventListeners(){
        cbKota.removeAllItems();
        cbKota.addItem("Jakarta");
        cbKota.addItem("Bandung");
        cbKota.addItem("Surabaya");
        cbKota.addItem("Medan");
        cbKota.addItem("Yogyakarta");
        cbKota.addItem("Bali");

        cbKota.addItemListener(e -> {
            if(e.getStateChange() == ItemEvent.SELECTED){
                cekCuaca();
            }
        });
    btnFavorit.addActionListener(e -> {
            String kota = cbKota.getSelectedItem().toString();
            cbFavorit.addItem(kota);
            JOptionPane.showMessageDialog(this, "Ditambahkan ke favorit: " + kota);
        });

        cbFavorit.addItemListener(e -> {
            if(e.getStateChange() == ItemEvent.SELECTED){
                cbKota.setSelectedItem(cbFavorit.getSelectedItem());
                cekCuaca();
            }
        });

        btnSimpanData.addActionListener(e -> simpanData());
        btnLoadData.addActionListener(e -> loadData());
    }
    
    private void cekCuaca(){
        try {
            String kota = cbKota.getSelectedItem().toString();
            String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" 
                    + kota + "&appid=" + API_KEY + "&units=metric";

            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader bf = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();

            while ((line = bf.readLine()) != null){
                response.append(line);
            }
            bf.close();

            JSONObject json = new JSONObject(response.toString());

            double suhu = json.getJSONObject("main").getDouble("temp");
            String cuaca = json.getJSONArray("weather").getJSONObject(0).getString("description");
            String icon = json.getJSONArray("weather").getJSONObject(0).getString("icon");

            lblSuhu.setText("Suhu  :  " + suhu + "°C");
            lblKondisi.setText("Cuaca :  " + cuaca);
            lblIcon.setText("Gambar : " + icon + ".png");

            String waktu = new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date());
            tableModel.addRow(new Object[]{waktu, kota, suhu + "°C", cuaca});

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengambil data cuaca");
        }
    }

    private void simpanDataTXT(){
        try{
            File file = new File("riwayat_cuaca.txt");
            BufferedWriter bw = new BufferedWriter(new FileWriter(file));

            for (int i = 0; i < tableModel.getRowCount(); i++){
                bw.write(
                        tableModel.getValueAt(i, 0) + ";" +
                        tableModel.getValueAt(i, 1) + ";" +
                        tableModel.getValueAt(i, 2) + ";" +
                        tableModel.getValueAt(i, 3)
                );
                bw.newLine();
            }
            bw.close();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");

        }catch(Exception e){
            JOptionPane.showMessageDialog(this, "Gagal menyimpan file!");
        }
    }

    private void loadData(){
        try{
            File file = new File("riwayat_cuaca.txt");
            BufferedReader br = new BufferedReader(new FileReader(file));

            String line;
            tableModel.setRowCount(0);
            while((line = br.readLine()) != null){
                tableModel.addRow(line.split(";"));
            }
            br.close();
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat!");

        }catch(Exception e){
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk dimuat!");
        }
    }
    
     private void resetTampilan() {
        lblSuhu.setText("Suhu: -");
        lblKondisi.setText("Kondisi: -");
        lblIcon.setText("");
        lblKotaTerpilih.setText("Kota: -");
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
        cbKota = new javax.swing.JComboBox<>();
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel1.setText("Aplikasi Cek Cuaca");
        jPanel1.add(jLabel1);

        getContentPane().add(jPanel1, java.awt.BorderLayout.PAGE_START);

        cbKota.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbKota.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbKotaItemStateChanged(evt);
            }
        });

        jLabel2.setText("Pilih Kota");

        btnCekCuaca.setText("Cek Cuaca");
        btnCekCuaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekCuacaActionPerformed(evt);
            }
        });

        lblSuhu.setText("Suhu  :");

        lblKondisi.setText("Cuaca :");

        lblIcon.setText("Gambar :");

        jLabel6.setText("Tambahkan Kota Ke Favorit");

        cbFavorit.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cbFavorit.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cbFavoritItemStateChanged(evt);
            }
        });

        btnFavorit.setText("Tambah Favorit");
        btnFavorit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFavoritActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        jLabel7.setText("Riwayat Cuaca");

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

        btnSimpanData.setText("Simpan Data");
        btnSimpanData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanDataActionPerformed(evt);
            }
        });

        btnLoadData.setText("Load Data");
        btnLoadData.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLoadDataActionPerformed(evt);
            }
        });

        lblKotaTerpilih.setText("Kota   :");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(cbKota, javax.swing.GroupLayout.PREFERRED_SIZE, 337, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnCekCuaca)
                                .addGap(36, 36, 36))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblSuhu)
                                    .addComponent(lblKondisi)
                                    .addComponent(lblIcon)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel6)
                                        .addGap(18, 18, 18)
                                        .addComponent(cbFavorit, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnFavorit))
                                    .addComponent(jLabel7))
                                .addGap(0, 54, Short.MAX_VALUE)))
                        .addContainerGap())
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnSimpanData, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLoadData, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(23, 23, 23))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(lblKotaTerpilih)
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbKota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCekCuaca))
                .addGap(27, 27, 27)
                .addComponent(lblKotaTerpilih)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSuhu)
                .addGap(18, 18, 18)
                .addComponent(lblKondisi)
                .addGap(18, 18, 18)
                .addComponent(lblIcon)
                .addGap(75, 75, 75)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cbFavorit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnFavorit))
                .addGap(32, 32, 32)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSimpanData)
                    .addComponent(btnLoadData))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        getContentPane().add(jPanel2, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSimpanDataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanDataActionPerformed
        simpanData();
    }//GEN-LAST:event_btnSimpanDataActionPerformed

    private void cbKotaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cbKotaItemStateChanged
        // TODO add your handling code here:
    }//GEN-LAST:event_cbKotaItemStateChanged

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
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(CekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(CekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(CekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(CekCuacaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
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
    private javax.swing.JComboBox<String> cbKota;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblIcon;
    private javax.swing.JLabel lblKondisi;
    private javax.swing.JLabel lblKotaTerpilih;
    private javax.swing.JLabel lblSuhu;
    private javax.swing.JTable tblRiwayatCuaca;
    // End of variables declaration//GEN-END:variables
}
