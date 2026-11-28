/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package panel;

/**
 *
 * @author HP
 */
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatIntelliJLaf;
import gui.UOKIconUtil;

public class SpecialNotice extends javax.swing.JFrame {

    Connection con;
    PreparedStatement pst;
    ResultSet rs;

    // List to store notices of selected department
  List<String> noticesList = new ArrayList<>();
    int currentIndex = 0;
    
    /**
     * Creates new form SpecialNotice
     */
    public SpecialNotice() {
        initComponents();
        init();
        connect();
        loadDepartments();
        setLocationRelativeTo(null);
        // initial state
        btnNext.setEnabled(false);
        btnPrev.setEnabled(false);

        // ensure combo has action bound
        comboDepartment.addActionListener(this::comboDepartmentActionPerformed);
    }
public void init() {
        UOKIconUtil.uokIcon(this);
        setLocationRelativeTo(null);
        //Notification.class.getInterfaces().toString()setJFrame(this);
    }

     private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection Error: " + e.getMessage());
        }
    }

     // ================== LOAD DEPARTMENTS ==================
    private void loadDepartments() {
        if (con == null) return;
        try (PreparedStatement p = con.prepareStatement("SELECT name FROM department");
             ResultSet r = p.executeQuery()) {
            comboDepartment.removeAllItems();
            comboDepartment.addItem("Select Department");
            while (r.next()) {
                comboDepartment.addItem(r.getString("name"));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading departments: " + e.getMessage());
        }
    }
    // ================== LOAD DEPARTMENTS ==================
    private void loadNoticesByDepartment(String deptName) {
        if (con == null) return;
        String sql = "SELECT specialnotice.title, specialnotice.message " +
                     "FROM specialnotice " +
                     "INNER JOIN department ON specialnotice.department_id = department.id " +
                     "WHERE department.name = ? " +
                     "ORDER BY specialnotice.id"; // optional ordering
        noticesList.clear();
        currentIndex = 0;

        try (PreparedStatement p = con.prepareStatement(sql)) {
            p.setString(1, deptName);
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    String title = r.getString("title");
                    String message = r.getString("message");
                  
                    // wrap in HTML so it displays and wraps inside label
                    String html = "<html><div style='width:400px; text-align:left;'>"
            + "<h2 style='text-align:center; color:Blue; margin:0; padding:0;'>"
            + escapeHtml(title)
            + "</h2>"
            + "<div style='margin-top:6px; text-align:left;'>"
            + escapeHtml(message).replace("\n", "<br>")
            + "</div>"
            + "</div></html>";  
               noticesList.add(html);

                  
                }
            }

            if (noticesList.isEmpty()) {
                lblNotice.setText("<html><i>No special notices available for " + escapeHtml(deptName) + ".</i></html>");
                lblCount.setText("");
                btnNext.setEnabled(false);
                btnPrev.setEnabled(false);
            } else {
                currentIndex = 0;
                showNotice(currentIndex);
                btnNext.setEnabled(noticesList.size() > 1);
                btnPrev.setEnabled(false);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading notices: " + e.getMessage());
        }
    }

    // ================== SHOW NOTICE IN LABEL ==================
    private void showNotice(int index) {
        if (noticesList.isEmpty()) {
            lblNotice.setText("");
            lblCount.setText("");
            btnNext.setEnabled(false);
            btnPrev.setEnabled(false);
            return;
        }
        if (index < 0) index = 0;
        if (index >= noticesList.size()) index = noticesList.size() - 1;
        currentIndex = index;

        lblNotice.setText(noticesList.get(currentIndex));
        lblCount.setText("Notice " + (currentIndex + 1) + " of " + noticesList.size());

        btnPrev.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < noticesList.size() - 1);
        
      
    }

    // ================= EVENT: COMBOBOX =================
    private void comboDepartmentActionPerformed(java.awt.event.ActionEvent evt) {
        String selectedDept = (String) comboDepartment.getSelectedItem();
        if (selectedDept != null && !selectedDept.equals("Select Department")) {
            loadNoticesByDepartment(selectedDept);
        } else {
            noticesList.clear();
            lblNotice.setText("");
            lblCount.setText("");
            btnNext.setEnabled(false);
            btnPrev.setEnabled(false);
        }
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
        comboDepartment = new javax.swing.JComboBox<>();
        btnNext = new javax.swing.JButton();
        btnPrev = new javax.swing.JButton();
        lblNotice = new javax.swing.JLabel();
        lblCount = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));

        comboDepartment.setFont(new java.awt.Font("Segoe UI Semibold", 1, 14)); // NOI18N
        comboDepartment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnNext.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        btnNext.setText("Next >>");
        btnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNextActionPerformed(evt);
            }
        });

        btnPrev.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        btnPrev.setText("<< Previous ");
        btnPrev.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPrevActionPerformed(evt);
            }
        });

        lblNotice.setBackground(new java.awt.Color(255, 255, 255));
        lblNotice.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        lblNotice.setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));

        lblCount.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        lblCount.setText("      ");

        jLabel1.setFont(new java.awt.Font("Rockwell Extra Bold", 3, 36)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 102));
        jLabel1.setText(" Notices");

        jLabel2.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jLabel2.setText("  Department");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(lblCount, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(193, 193, 193))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(165, 165, 165)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 197, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(111, 111, 111)
                        .addComponent(comboDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 317, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(211, 211, 211)
                        .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(lblNotice, javax.swing.GroupLayout.PREFERRED_SIZE, 485, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(51, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(btnNext, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnPrev)
                        .addGap(70, 70, 70))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel1)
                .addGap(32, 32, 32)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(comboDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblNotice, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(lblCount, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnNext)
                    .addComponent(btnPrev))
                .addGap(74, 74, 74))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNextActionPerformed
        // TODO add your handling code here:
        if (currentIndex < noticesList.size() - 1) {
            showNotice(currentIndex + 1);
        }
    }//GEN-LAST:event_btnNextActionPerformed

    private void btnPrevActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrevActionPerformed
        // TODO add your handling code here:
          if (currentIndex > 0) {
            showNotice(currentIndex - 1);
        }
    }//GEN-LAST:event_btnPrevActionPerformed
 // Lightweight HTML escaping for title/message
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;")
                .replace("<","&lt;")
                .replace(">","&gt;")
                .replace("\"","&quot;")
                .replace("'", "&#39;");
    }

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
            java.util.logging.Logger.getLogger(SpecialNotice.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SpecialNotice.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SpecialNotice.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SpecialNotice.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
       // java.awt.EventQueue.invokeLater(new Runnable() {
         //   public void run() {
              java.awt.EventQueue.invokeLater(() -> new SpecialNotice().setVisible(true));
         //   }
      //  });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnNext;
    private javax.swing.JButton btnPrev;
    private javax.swing.JComboBox<String> comboDepartment;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblCount;
    private javax.swing.JLabel lblNotice;
    // End of variables declaration//GEN-END:variables
}
