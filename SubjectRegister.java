/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package panel;

//import com.mysql.cj.x.protobuf.MysqlxDatatypes.Scalar.String;
import com.formdev.flatlaf.FlatIntelliJLaf;
import connection.MySQL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import static javax.swing.text.html.HTML.Tag.SELECT;
import java.lang.String;
import connection.validator;
import connection.validation;
import gui.UOKIconUtil;
import gui.LogIn;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.data.JRTableModelDataSource;
import net.sf.jasperreports.view.JasperViewer;
/**
 *
 * @author HP
 */
public class SubjectRegister extends javax.swing.JFrame {

          private HashMap<String, Integer> departmentMap = new HashMap<>();
    /**
     * Creates new form SubjectRegister
     */
    // private javax.swing.JButton btnSave;
   // private javax.swing.JComboBox<String> cmbSub1;
   // private javax.swing.JComboBox<String> cmbSub2;
   // private javax.swing.JComboBox<String> cmbSub3;
   // private javax.swing.JLabel lblStuNo
    //private javax.swing.JButton btnCheckStu;
    private String stuno;
 
    public SubjectRegister() {
     //    this.stuno = stuno;
        initComponents();
      UOKIconUtil.uokIcon(this);
      cmbdepartment.setEnabled(false);
       cmbSub1.setEnabled(false);
        cmbSub2.setEnabled(false);
        cmbSub3.setEnabled(false);
        btnSave.setEnabled(false);
      
    }

    // ✅ Load subjects into combo boxes
   private void loadSubjects() {
    try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020"
            );

            // Subject 1
            PreparedStatement pst1 = con.prepareStatement("SELECT subject FROM subject1");
            ResultSet rs1 = pst1.executeQuery();
            cmbSub1.removeAllItems();
             cmbSub1.addItem("Select Subject");
            while (rs1.next()) {
                cmbSub1.addItem(rs1.getString("subject"));
            }

            // Subject 2
            PreparedStatement pst2 = con.prepareStatement("SELECT subject FROM subject2");
            ResultSet rs2 = pst2.executeQuery();
            cmbSub2.removeAllItems();
             cmbSub2.addItem("Select Subject");
            while (rs2.next()) {
                cmbSub2.addItem(rs2.getString("subject"));
            }

            // Subject 3
            PreparedStatement pst3 = con.prepareStatement("SELECT subject FROM subject3");
            ResultSet rs3 = pst3.executeQuery();
            cmbSub3.removeAllItems();
             cmbSub3.addItem("Select Subject");
            while (rs3.next()) {
                cmbSub3.addItem(rs3.getString("subject"));
            }
            
            

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading subjects: " + e.getMessage());
        }
    }

  private void loadDepartment() {
        // genderMap.clear();
        cmbdepartment.removeAllItems();
       cmbdepartment.addItem("Select Department");
       

        try {
            //  Connect to Database
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection connection = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020");

            String sql = "SELECT id, name FROM uokdatabase.department";
            PreparedStatement pst = connection.prepareStatement(sql);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                departmentMap.put(name, id);
                cmbdepartment.addItem(name);
            }
            rs.close();
            pst.close();
            //genderMap.clear();
            // jComboBox1.removeAllItems();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(
                    this,
                    "Error loading department: " + e.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ✅ Check if student already selected subjects
    private boolean checkAlreadySelected(String stuno) {
        boolean alreadySelected = false;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020"
            );

            String sql = "SELECT * FROM student_subject_selection WHERE student_stuno = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, stuno);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                alreadySelected = true;
            }

            con.close();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error checking selection: " + e.getMessage());
        }
        return alreadySelected;
    }

    private int getSubjectId(Connection con, String subjectName) throws SQLException {
        String[] tables = {"subject1","subject2","subject3"};
        for (String table : tables) {
            String sql = "SELECT sub_id FROM " + table + " WHERE subject = ? ";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, subjectName);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getInt("sub_id");
                }
            }
        }
        return -1; // Not found
    }
    
private int getDepartmentId(Connection con, String DepartmentName) throws SQLException {
        String[] tables = {"department"};
        for (String table : tables) {
            String sql1 = "SELECT id FROM " + table + " WHERE department = ?";
            try (PreparedStatement ps1 = con.prepareStatement(sql1)) {
                ps1.setString(2, DepartmentName);
                ResultSet rs = ps1.executeQuery();
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        }
        return -1; // Not found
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
        cmbSub2 = new javax.swing.JComboBox<>();
        cmbSub3 = new javax.swing.JComboBox<>();
        cmbSub1 = new javax.swing.JComboBox<>();
        btnSave = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        btnCheck = new javax.swing.JButton();
        jLabel5 = new javax.swing.JLabel();
        cmbdepartment = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 255, 204));

        cmbSub2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbSub3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cmbSub1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnSave.setBackground(new java.awt.Color(204, 0, 204));
        btnSave.setFont(new java.awt.Font("Rockwell Condensed", 3, 18)); // NOI18N
        btnSave.setText(" Save Subjects  ");
        btnSave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSaveActionPerformed(evt);
            }
        });

        jButton2.setBackground(new java.awt.Color(255, 102, 102));
        jButton2.setFont(new java.awt.Font("Rockwell Condensed", 3, 18)); // NOI18N
        jButton2.setText("Report  ");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("SansSerif", 3, 36)); // NOI18N
        jLabel1.setText(" Subject Registration");

        jLabel2.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(0, 0, 102));
        jLabel2.setText("   1st Subject");

        jLabel3.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 0, 102));
        jLabel3.setText(" 2nd Subject");

        jLabel4.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 102));
        jLabel4.setText(" 3rd Subject");

        jTextField1.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        btnCheck.setBackground(new java.awt.Color(255, 255, 0));
        btnCheck.setFont(new java.awt.Font("Rockwell Condensed", 3, 18)); // NOI18N
        btnCheck.setText("Check ");
        btnCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCheckActionPerformed(evt);
            }
        });

        jLabel5.setFont(new java.awt.Font("Segoe UI Semibold", 3, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 102));
        jLabel5.setText(" Student Number  ");

        cmbdepartment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbdepartment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbdepartmentActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 102));
        jLabel6.setText("  Department");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(158, 158, 158)
                .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 162, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(154, 154, 154))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(68, 68, 68)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(158, 158, 158)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(103, 103, 103))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(189, 189, 189)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 381, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(146, 146, 146)
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 161, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(95, 95, 95)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 286, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(74, 74, 74)
                        .addComponent(btnCheck, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbdepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 398, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cmbSub1, javax.swing.GroupLayout.PREFERRED_SIZE, 207, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(62, 62, 62)
                                .addComponent(cmbSub2, javax.swing.GroupLayout.PREFERRED_SIZE, 213, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(66, 66, 66)
                                .addComponent(cmbSub3, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(152, 152, 152)
                        .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(47, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(31, 31, 31)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCheck)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 22, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbdepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(33, 33, 33)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbSub1, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSub2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSub3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(61, 61, 61)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSave, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(36, 36, 36))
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

    private void btnSaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSaveActionPerformed
        // TODO add your handling code here:
         // Save button action
         
   // ✅ Check if student exists
      if (stuno == null || stuno.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please verify your student number first!");
            return;
        }

        String sub1 = cmbSub1.getSelectedItem().toString();
        String sub2 = cmbSub2.getSelectedItem().toString();
        String sub3 = cmbSub3.getSelectedItem().toString();
       // String cmbdepartment = cmbSub3.getSelectedItem().toString();
        String selectedDepartment = (String) cmbdepartment.getSelectedItem();

        if (sub1.equals(sub2) || sub1.equals(sub3) || sub2.equals(sub3)) {
            JOptionPane.showMessageDialog(this, "Please select 3 different subjects!");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020"
            );

            int subject1Id = getSubjectId(con, sub1);
            int subject2Id = getSubjectId(con, sub2);
            int subject3Id = getSubjectId(con, sub3);
          //  int departmentId = getSubjectId(con, cmbdepartment);

            if (subject1Id == -1 || subject2Id == -1 || subject3Id == -1) {
                JOptionPane.showMessageDialog(this, "Error finding subject IDs!");
                return;
            }
            int departmentId = departmentMap.getOrDefault(selectedDepartment, 0);
            String insertSql = "INSERT INTO student_subject_selection "
                    + "(student_stuno,department_id, subject1_sub_id, subject2_sub_id, subject3_sub_id, Datetime) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement psInsert = con.prepareStatement(insertSql);
            psInsert.setString(1, stuno);
            psInsert.setInt(2, departmentId);
            psInsert.setInt(3, subject1Id);
            psInsert.setInt(4, subject2Id);
            psInsert.setInt(5, subject3Id);
            psInsert.setTimestamp(6, new java.sql.Timestamp(System.currentTimeMillis()));

            int row = psInsert.executeUpdate();

            if (row > 0) {
                JOptionPane.showMessageDialog(this, "Subjects saved successfully!");
                btnSave.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to save subjects!");
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving subjects: " + e.getMessage());
            e.printStackTrace();
        }
    


    
    }//GEN-LAST:event_btnSaveActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
       
       String enteredStuNo = jTextField1.getText().trim();

    if (enteredStuNo.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter Student Number!");
        return;
    }

    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/uokdatabase",
                "root",
                "mlsp20021020");

        // --- Step 1: Load student info ---
        String sqlStudent = "SELECT * FROM student WHERE stuno = ?";
        String sqlSelection = "SELECT sss.department_id, sss.subject1_sub_id, sss.subject2_sub_id, sss.subject3_sub_id " +
                              "FROM student_subject_selection sss WHERE sss.student_stuno = ?";

        try (
            PreparedStatement ps1 = con.prepareStatement(sqlStudent);
            PreparedStatement ps3 = con.prepareStatement(sqlSelection)
        ) {
            ps1.setString(1, enteredStuNo);
            ps3.setString(1, enteredStuNo);

            ResultSet rs1 = ps1.executeQuery();
            ResultSet rs3 = ps3.executeQuery();

            if (!rs1.next()) {
                JOptionPane.showMessageDialog(this, "Student not found!");
                return;
            }

            // --- Student details ---
            String stuno = rs1.getString("stuno");
            String fullname = rs1.getString("fullname");
            String nic = rs1.getString("nic");

             List<Map<String, ?>> dataList = new ArrayList<>();
             
              String department = "";
            String subject1 = "";
             String subject2 = "";
                      String subject3 = "";

            // --- Subject selection details ---
          //  int deptId = 0, sub1 = 0, sub2 = 0, sub3 = 0;
            if (rs3.next()) {
                int deptId = rs3.getInt("department_id");
                int sub1 = rs3.getInt("subject1_sub_id");
                int sub2 = rs3.getInt("subject2_sub_id");
                int sub3 = rs3.getInt("subject3_sub_id");

                   // --- Department name ---
                    String sqlDept = "SELECT name FROM department WHERE id = ?";
                    try (PreparedStatement psDept = con.prepareStatement(sqlDept)) {
                        psDept.setInt(1, deptId);
                        try (ResultSet rsDept = psDept.executeQuery()) {
                            if (rsDept.next()) {
                                department = rsDept.getString("name");
                            }
                        }
                    

                     // --- Subject1 ---
                    String sqlSub1 = "SELECT subject FROM uokdatabase.subject1 WHERE sub_id = ?";
                    try (PreparedStatement psSub1 = con.prepareStatement(sqlSub1)) {
                        psSub1.setInt(1, sub1);
                        try (ResultSet rsSub1 = psSub1.executeQuery()) {
                            if (rsSub1.next()) {
                                subject1 = rsSub1.getString("subject");
                            }
                        }
                    

                  // --- Subject2 ---
                    String sqlSub2 = "SELECT subject FROM uokdatabase.subject2 WHERE sub_id = ?";
                    try (PreparedStatement psSub2 = con.prepareStatement(sqlSub2)) {
                        psSub2.setInt(1, sub2);
                        try (ResultSet rsSub2 = psSub2.executeQuery()) {
                            if (rsSub2.next()) {
                                subject2 = rsSub2.getString("subject");
                            }
                        }
                    
                    // --- Subject3 ---
                    String sqlSub3 = "SELECT subject FROM uokdatabase.subject3 WHERE sub_id = ?";
                    try (PreparedStatement psSub3 = con.prepareStatement(sqlSub3)) {
                        psSub3.setInt(1, sub3);
                        try (ResultSet rsSub3  = psSub3.executeQuery()) {
                            if (rsSub3.next()) {
                                subject3 = rsSub3.getString("subject");
                            }
                        }
                        // ps1.executeBatch();
                    
                       //ps3.executeBatch();
        JOptionPane.showMessageDialog(this, "Verified Successfully!");

        InputStream reportStream = getClass().getResourceAsStream("/report/SubjectInvoice.jrxml");
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

            // --- Prepare data for JasperReport ---
            Map<String, Object> data = new HashMap<>();
            data.put("stuno", stuno);
            data.put("fullname", fullname);
            data.put("nic", nic);
            data.put("name", department);
            data.put("subject", subject1);
            data.put("subject", subject2);
            data.put("subject", subject3);
            dataList.add(data);
 JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), dataSource);
         

        
        // View report at 50% zoom
       JasperViewer viewer = new JasperViewer(jasperPrint, false);
        viewer.setZoomRatio(0.5f);
        viewer.setVisible(true);
        
        //JasperExportManager.exportReportToPdfFile(jasperPrint, "StudentReport.pdf");
        
    // --- Save as PDF only ---
          String pdfPath = "C:\\UOKPhotos\\SubjectReport_" + stuno.replace("/", "_") + ".pdf";
          JasperExportManager.exportReportToPdfFile(jasperPrint, pdfPath);
        //  JasperExportManager.exportReportToPdfFile(jasperPrint, "StudentReport.pdf");
         
         JOptionPane.showMessageDialog(this, "Report saved successfully at:\n" + pdfPath);

        }
            }
                    }
                    }
            }
        con.close();
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
        e.printStackTrace();
    }
    }         catch (ClassNotFoundException ex) {
                  Logger.getLogger(SubjectRegister.class.getName()).log(Level.SEVERE, null, ex);
              } catch (SQLException ex) {
                  Logger.getLogger(SubjectRegister.class.getName()).log(Level.SEVERE, null, ex);
              }


     //  }
   // }
   // return "";
        
    
    }//GEN-LAST:event_jButton2ActionPerformed
         
              
    private void btnCheckActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCheckActionPerformed
        // TODO add your handling code here:
        String enteredStuNo = jTextField1.getText().trim();
        if (enteredStuNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your Student Number!");
            return;
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/uokdatabase",
                    "root",
                    "mlsp20021020"
            );

            String sql = "SELECT stuno FROM student WHERE stuno = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, enteredStuNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                if (checkAlreadySelected(enteredStuNo)) {
                    JOptionPane.showMessageDialog(this, "You already selected your subjects!");
                    return;
                }

                this.stuno = enteredStuNo;
                JOptionPane.showMessageDialog(this, "Student verified! You can now select subjects.");

                cmbdepartment.setEnabled(true);
                cmbSub1.setEnabled(true);
                cmbSub2.setEnabled(true);
                cmbSub3.setEnabled(true);
                btnSave.setEnabled(true);

                loadSubjects();
                 loadDepartment();
            } else {
                JOptionPane.showMessageDialog(this, "Student number not found!");
            }

            con.close();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error verifying student: " + e.getMessage());
        }
    
    }//GEN-LAST:event_btnCheckActionPerformed

    private void cmbdepartmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbdepartmentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbdepartmentActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
           FlatIntelliJLaf.setup();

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
            java.util.logging.Logger.getLogger(SubjectRegister.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(SubjectRegister.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(SubjectRegister.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(SubjectRegister.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
       //  String String;
         //int HS;

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                  new SubjectRegister().setVisible(true);
                 //java.awt.EventQueue.invokeLater(() -> new SubjectRegister("").setVisible(true));
   }
            
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCheck;
    private javax.swing.JButton btnSave;
    private javax.swing.JComboBox<String> cmbSub1;
    private javax.swing.JComboBox<String> cmbSub2;
    private javax.swing.JComboBox<String> cmbSub3;
    private javax.swing.JComboBox<String> cmbdepartment;
    private javax.swing.JButton jButton2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
