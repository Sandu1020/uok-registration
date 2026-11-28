/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package panel;

/**
 *
 * @author HP
 */
import gui.UOKIconUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.sql.*;
import java.time.Instant;
import java.util.*;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

public class YearRegistration extends javax.swing.JFrame {
    
    private final String JDBC_URL = "jdbc:mysql://localhost:3306/uokdatabase";
    private final String DB_USER = "root";
    private final String DB_PASS = "mlsp20021020";

 private String currentStuNo;
    private String generatedCode;
    private String selectedBank;
    private final File bankImagesFolder = new File("resources/banks"); // adjust path

    /**
     * Creates new form YearRegistration
     */
    public YearRegistration() {
        initComponents();
        init();
         setTitle("Student Payment");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);
        initUI();
    }
 // state
   
 public void init() {
        UOKIconUtil.uokIcon(this);
        setLocationRelativeTo(null);
        //Notification.class.getInterfaces().toString()setJFrame(this);
    }


    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(10,10));
        root.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        // Top: student lookup
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8,8));
        top.setBorder(BorderFactory.createTitledBorder("Student Lookup"));
        txtStuNo = new JTextField(12);
        btnLookup = new JButton("Lookup");
        top.add(new JLabel("Student No:"));
        top.add(txtStuNo);
        top.add(btnLookup);

        lblName = new JLabel("Name: -");
        lblEmail = new JLabel("Email: -");
        lblNIC = new JLabel("NIC: -");
      //  lblPhone.setText("Phone Number: -");
        top.add(lblName);
        top.add(Box.createHorizontalStrut(12));
        top.add(lblEmail);
        top.add(Box.createHorizontalStrut(12));
        top.add(lblNIC);
        top.add(Box.createHorizontalStrut(12));
       // top.add(lblPhone);
        top.add(Box.createHorizontalStrut(12));
        root.add(top, BorderLayout.NORTH);

        // Center: bank logos left and card details right
        JPanel center = new JPanel(new GridLayout(1,3,8,8));

        // Left: bank logos & "open bank page"
        JPanel leftPanel = new JPanel(new BorderLayout(6,6));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Choose Bank "));

        bankLogosPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6,6));
        JScrollPane logosScroll = new JScrollPane(bankLogosPanel);
        logosScroll.setPreferredSize(new Dimension(360, 240));

        btnOpenBankPage = new JButton("Open Bank Payment Online Page (Browser)");
        leftPanel.add(logosScroll, BorderLayout.CENTER);
        leftPanel.add(btnOpenBankPage, BorderLayout.SOUTH);

        center.add(leftPanel);

        // Right: card details & verification
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Card & Verification"));

        JPanel form = new JPanel(new GridLayout(6,2,8,8));
        form.add(new JLabel("Bank:"));
        txtBankName = new JTextField();
        form.add(txtBankName);

        form.add(new JLabel("Card Number:"));
        txtCardNo = new JTextField();
        form.add(txtCardNo);

        form.add(new JLabel("Expiry Month (1-12):"));
        txtMonth = new JTextField();
        form.add(txtMonth);

        form.add(new JLabel("Expiry Year (YYYY):"));
        txtYear = new JTextField();
        form.add(txtYear);

        form.add(new JLabel("Generated Code:"));
        lblGeneratedCode = new JLabel("-");
        form.add(lblGeneratedCode);

        form.add(new JLabel("Enter Code:"));
        txtVerifyCode = new JTextField();
        form.add(txtVerifyCode);

        rightPanel.add(form);

        btnOkGenerateCode = new JButton("Generate Code");
        btnVerifyCode = new JButton("Verify Code & Store");
        btnPay = new JButton("Generate Invoice");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6,6));
        btnRow.add(btnOkGenerateCode);
        btnRow.add(btnVerifyCode);
        btnRow.add(btnPay);

        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(btnRow);

        taReceipt = new JTextArea(9, 9);
        taReceipt.setEditable(false);
        rightPanel.add(Box.createVerticalStrut(7));
        rightPanel.add(new JScrollPane(taReceipt));

        center.add(rightPanel);

        root.add(center, BorderLayout.CENTER);

        // bottom - status (optional)
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);

        // load bank logos
        loadBankLogos();

        // wire events
        btnLookup.addActionListener(e -> lookupStudent());
        btnOpenBankPage.addActionListener(e -> openBankPaymentPage());
        btnOkGenerateCode.addActionListener(e -> onGenerateCode());
        btnVerifyCode.addActionListener(e -> onVerifyAndStore());
        btnPay.addActionListener(e -> onPayGenerateReport());
    }

    // ---------------- DB helper ----------------
    private Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASS);
    }

    // ---------------- Student lookup ----------------
    private void lookupStudent() {
        String stuno = txtStuNo.getText().trim();
        if (stuno.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter student number first");
            return;
        }
        try (Connection con = getConnection()) {
            String sql = "SELECT fullname, nic, phoneno, email FROM student WHERE stuno = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, stuno);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        lblName.setText("Name: " + rs.getString("fullname"));
                        lblEmail.setText("Email: " + rs.getString("email"));
                        lblNIC.setText("NIC: " + rs.getString("nic"));
                        //lblPhone.setText("Phone Number: " + rs.getString("phoneno"));
                        currentStuNo = stuno;
                        taReceipt.setText("");
                    } else {
                        JOptionPane.showMessageDialog(this, "Student not found");
                        lblName.setText("Name: -");
                        lblEmail.setText("Email: -");
                        lblNIC.setText("NIC: -");
                       // lblPhone.setText("Phone Number: -");
                        currentStuNo = null;
                    }
                }
            }
        } catch (Exception ex) {
            showError("DB error: " + ex.getMessage());
        }
    }

    // ---------------- Bank logos loader ----------------
    private void loadBankLogos() {
        bankLogosPanel.removeAll();
        if (!bankImagesFolder.exists()) {
            bankLogosPanel.add(new JLabel("Place bank logos in: " + bankImagesFolder.getAbsolutePath()));
            bankLogosPanel.revalidate();
            return;
        }
        File[] imgs = bankImagesFolder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".png") || name.toLowerCase().endsWith(".jpg") || name.toLowerCase().endsWith(".jpeg")
        );
        if (imgs == null || imgs.length == 0) {
            bankLogosPanel.add(new JLabel("No bank logos found in " + bankImagesFolder.getAbsolutePath()));
            bankLogosPanel.revalidate();
            return;
        }

        for (File f : imgs) {
            try {
                ImageIcon ic = new ImageIcon(f.getAbsolutePath());
                Image scaled = ic.getImage().getScaledInstance(100, 60, Image.SCALE_SMOOTH);
                JLabel lbl = new JLabel(new ImageIcon(scaled));
                lbl.setToolTipText(f.getName().replaceAll("\\.[a-zA-Z]+$", ""));
                lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                lbl.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        String bankName = lbl.getToolTipText();
                        selectBank(bankName, f);
                    }
                });
                bankLogosPanel.add(lbl);
            } catch (Exception ex) {
                // skip faulty image
            }
        }
        bankLogosPanel.revalidate();
        bankLogosPanel.repaint();
    }

    private void selectBank(String bankName, File file) {
        selectedBank = bankName;
        txtBankName.setText(bankName);
        JOptionPane.showMessageDialog(this, "Selected bank: " + bankName);
    }

    // ---------------- Open bank (simulated) ----------------
    private void openBankPaymentPage() {
        // For demo we'll open a generic page or bank-specific if selected
        String url = "https://www.example.com/bank-payment"; // replace with real
        if (selectedBank != null && !selectedBank.isEmpty()) {
            url = "https://www.google.com/search?q=" + selectedBank + "+online+payment";
        }
        try {
            Desktop.getDesktop().browse(new URI(url));
        } catch (Exception ex) {
            showError("Cannot open browser: " + ex.getMessage());
        }
    }

    // ---------------- Generate verification code ----------------
    private void onGenerateCode() {
        if (currentStuNo == null) {
            JOptionPane.showMessageDialog(this, "Lookup student first");
            return;
        }
        // Basic card & bank validation
        String bank = txtBankName.getText().trim();
        String card = txtCardNo.getText().trim().replaceAll("\\s+","");
        String m = txtMonth.getText().trim();
        String y = txtYear.getText().trim();

        if (bank.isEmpty() || card.length() < 12 || m.isEmpty() || y.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter bank name, card (>=12 chars), expiry month and year");
            return;
        }

        // mask card and show partial
        String masked = maskCard(card);
        generatedCode = generateCode(6);
        lblGeneratedCode.setText(generatedCode);

        // Show message (in real system you'd send this by SMS/email)
        JOptionPane.showMessageDialog(this, "Verification code generated: " + generatedCode
                + "\n(This is a demo; code displayed on UI.)\nCard masked: " + masked);

        // Do not persist yet — wait for verification; but keep code in memory
    }

    // ---------------- Verify and store ----------------
    private void onVerifyAndStore() {
        if (currentStuNo == null) {
            JOptionPane.showMessageDialog(this, "Lookup student first");
            return;
        }
        String entered = txtVerifyCode.getText().trim();
        if (generatedCode == null) {
            JOptionPane.showMessageDialog(this, "Generate verification code first (OK).");
            return;
        }
        boolean ok = generatedCode.equalsIgnoreCase(entered);
        boolean verified = ok;

        // Prepare data for DB insert
        String bank = txtBankName.getText().trim();
        String card = txtCardNo.getText().trim().replaceAll("\\s+","");
        String maskedLast4 = card.length() >= 4 ? card.substring(card.length()-4) : card;
        int mm = safeParseInt(txtMonth.getText().trim(), 0);
        int yy = safeParseInt(txtYear.getText().trim(), 0);
        String status = verified ? "SUCCESS" : "FAILED";
        String transactionId = generateTransactionId();

        // Store record
        try (Connection con = getConnection()) {
            String insert = "INSERT INTO payments (transaction_id, student_stuno, bank_name, card_last4, expiry_month, expiry_year, verification_code, verified, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(insert)) {
                ps.setString(1, transactionId);
                ps.setString(2, currentStuNo);
                ps.setString(3, bank);
                ps.setString(4, maskedLast4);
                ps.setInt(5, mm);
                ps.setInt(6, yy);
                ps.setString(7, generatedCode);
                ps.setInt(8, verified ? 1 : 0);
                ps.setString(9, status);
                int r = ps.executeUpdate();
                if (r > 0) {
                    JOptionPane.showMessageDialog(this, "Verification " + (verified ? "successful" : "failed") + ". Record saved.");
                    // show receipt
                    taReceipt.setText(makeReceipt(transactionId, currentStuNo, bank, maskedLast4, mm, yy, status));
                } else {
                    showError("Failed to insert record.");
                }
            }
        } catch (Exception ex) {
            showError("DB error: " + ex.getMessage());
        }
    }

    // ---------------- Pay / generate report ----------------
    private void onPayGenerateReport()  {
        
        
        if (currentStuNo == null) {
            JOptionPane.showMessageDialog(this, "Lookup student first");
            return;
        }
        try{
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/uokdatabase",
                "root",
                "mlsp20021020"
        );

        String q = "SELECT p.transaction_id, p.bank_name, p.card_last4, p.expiry_month, p.expiry_year, p.verification_code, p.verified, p.status, p.created_at, "
                + "s.stuno, s.fullname, s.nic, s.phoneno, s.email "
                + "FROM payments p "
                + "INNER JOIN student s ON p.student_stuno = s.stuno "
                + "WHERE p.student_stuno = ? "
                + "ORDER BY p.created_at DESC LIMIT 1";

      //  try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(q)) {
       PreparedStatement ps = con.prepareStatement(q);
        List<Map<String, ?>> dataList = new ArrayList<>();
          // ps.setString(1, transactionId);
                ps.setString(1, currentStuNo);
             try{
                 ResultSet rs = ps.executeQuery();
             if (!rs.next()) {
            JOptionPane.showMessageDialog(this, "Student not found!");
            con.close();
            return;
             }
 
                // extract fields safely after rs.next()
                String stuno = rs.getString("stuno");
                String fullname = rs.getString("fullname");
                String nic = rs.getString("nic");
                String phoneno = rs.getString("phoneno");
                String email = rs.getString("email");

                String transaction_id = rs.getString("transaction_id");
                String bank_name = rs.getString("bank_name");
                String card_last4 = rs.getString("card_last4");
                String status = rs.getString("status");
                String created_at = rs.getString("created_at");

              
                // Prepare Jasper report data
                 ps.executeBatch();
                    JOptionPane.showMessageDialog(this, "Verified Successfully!");
                InputStream reportStream = getClass().getResourceAsStream("/report/Payment.jrxml");
                JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
                if (reportStream == null) {
                    // If JRXML not found, just show the textual report and return
                    showError("Report template not found: /report/Payment.jrxml\nText report shown instead.");
                    return;
                }

                Map<String, Object> parameters = new HashMap<>();
                parameters.put("stuno", stuno);
                parameters.put("fullname", fullname);
                parameters.put("nic", nic);
                parameters.put("phoneno", phoneno);
                parameters.put("email", email);
                parameters.put("transaction_id", transaction_id);
                parameters.put("bank_name", bank_name);
                parameters.put("card_last4", card_last4);
                parameters.put("status", status);
                parameters.put("created_at", created_at);

            //    List<Map<String, ?>> dataList = new ArrayList<>();
                dataList.add(parameters);

                
                JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), dataSource);

                // Show viewer and export to PDF
                JasperViewer viewer = new JasperViewer(jasperPrint, false);
                try {
                    viewer.setZoomRatio(0.5f);
                } catch (Throwable ignored) { }
                viewer.setVisible(true);

                String pdfPath = "C:\\UOKPhotos\\PaymentInvoice_" + stuno.replace("/", "_") + ".pdf";
                JasperExportManager.exportReportToPdfFile(jasperPrint, pdfPath);
                JOptionPane.showMessageDialog(this, "Report saved successfully at:\n" + pdfPath);

                 try {
            java.awt.Desktop.getDesktop().open(new java.io.File(pdfPath));
       } catch (Exception ex) {
           JOptionPane.showMessageDialog(this, "Saved but couldn't open automatically: " + ex.getMessage());
       }

        rs.close();
        ps.close();
        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
        e.printStackTrace();
   }
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(YearRegistration.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(YearRegistration.class.getName()).log(Level.SEVERE, null, ex);
        }
        // Query latest payment for this student and show a simple report
       
        }
    // ---------------- Utilities ----------------
    private String maskCard(String card) {
        String cleaned = card.replaceAll("\\D", "");
        if (cleaned.length() <= 4) return cleaned;
        String last4 = cleaned.substring(cleaned.length() - 4);
        return "**** **** **** " + last4;
    }

    private String generateCode(int len) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // avoid ambiguous chars
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; ++i) sb.append(chars.charAt(rnd.nextInt(chars.length())));
        return sb.toString();
    }

    private String generateTransactionId() {
        return "TRX" + Instant.now().toEpochMilli() + (new Random().nextInt(900) + 100);
    }

    private int safeParseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private String makeReceipt(String trx, String stuno, String bank, String last4, int mm, int yy, String status) {
        return "Transaction ID: " + trx + "\n"
                + "Student No: " + stuno + "\n"
                + "Bank: " + bank + "\n"
                + "Card: **** **** **** " + last4 + "\n"
                + "Expiry: " + mm + "/" + yy + "\n"
                + "Status: " + status + "\n"
                + "Time: " + new java.util.Date() + "\n";
    }

   
   
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtStuNo = new javax.swing.JTextField();
        btnLookup = new javax.swing.JButton();
        lblName = new javax.swing.JLabel();
        lblEmail = new javax.swing.JLabel();
        lblNIC = new javax.swing.JLabel();
        btnOpenBankPage = new javax.swing.JButton();
        bankLogosPanel = new javax.swing.JPanel();
        txtBankName = new javax.swing.JTextField();
        txtCardNo = new javax.swing.JTextField();
        txtMonth = new javax.swing.JTextField();
        txtYear = new javax.swing.JTextField();
        btnOkGenerateCode = new javax.swing.JButton();
        btnVerifyCode = new javax.swing.JButton();
        btnPay = new javax.swing.JButton();
        lblGeneratedCode = new javax.swing.JLabel();
        txtVerifyCode = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        taReceipt = new javax.swing.JTextArea();
        btnInvoice = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnLookup.setText("jButton1");
        btnLookup.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLookupActionPerformed(evt);
            }
        });

        lblEmail.setText("jLabel2");

        lblNIC.setText("jLabel3");

        btnOpenBankPage.setText("jButton1");
        btnOpenBankPage.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOpenBankPageActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout bankLogosPanelLayout = new javax.swing.GroupLayout(bankLogosPanel);
        bankLogosPanel.setLayout(bankLogosPanelLayout);
        bankLogosPanelLayout.setHorizontalGroup(
            bankLogosPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 171, Short.MAX_VALUE)
        );
        bankLogosPanelLayout.setVerticalGroup(
            bankLogosPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 149, Short.MAX_VALUE)
        );

        txtBankName.setText("jTextField1");

        txtCardNo.setText("jTextField1");

        txtMonth.setText("jTextField1");

        txtYear.setText("jTextField1");

        btnOkGenerateCode.setText("jButton1");
        btnOkGenerateCode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOkGenerateCodeActionPerformed(evt);
            }
        });

        btnVerifyCode.setText("jButton1");
        btnVerifyCode.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerifyCodeActionPerformed(evt);
            }
        });

        btnPay.setText("jButton1");
        btnPay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPayActionPerformed(evt);
            }
        });

        lblGeneratedCode.setText("jLabel1");

        txtVerifyCode.setText("jTextField1");

        taReceipt.setColumns(20);
        taReceipt.setRows(5);
        jScrollPane1.setViewportView(taReceipt);

        btnInvoice.setText("jButton1");
        btnInvoice.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnInvoiceActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(layout.createSequentialGroup()
                            .addGap(20, 20, 20)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGroup(layout.createSequentialGroup()
                                    .addComponent(txtStuNo, javax.swing.GroupLayout.PREFERRED_SIZE, 171, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(18, 18, 18)
                                    .addComponent(btnOpenBankPage))))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(21, 21, 21)
                            .addComponent(bankLogosPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtCardNo, javax.swing.GroupLayout.DEFAULT_SIZE, 210, Short.MAX_VALUE)
                                    .addComponent(txtMonth))
                                .addComponent(txtYear, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(layout.createSequentialGroup()
                            .addGap(261, 261, 261)
                            .addComponent(txtBankName, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(282, 282, 282)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtVerifyCode, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(btnVerifyCode)
                                    .addComponent(btnPay))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnOkGenerateCode))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(59, 59, 59)
                        .addComponent(btnInvoice)))
                .addGap(63, 63, 63)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 40, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(40, 40, 40)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnLookup)
                        .addGap(535, 535, 535))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(lblEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(67, 67, 67)
                        .addComponent(lblNIC, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(204, 204, 204)))
                .addComponent(lblGeneratedCode, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(39, 39, 39)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtStuNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnLookup)
                            .addComponent(btnOpenBankPage))
                        .addGap(34, 34, 34)
                        .addComponent(lblName, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(lblEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblNIC)
                        .addComponent(lblGeneratedCode)))
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(bankLogosPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnPay)
                            .addComponent(btnOkGenerateCode))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnInvoice)
                        .addGap(3, 3, 3)
                        .addComponent(btnVerifyCode))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(txtBankName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtCardNo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtYear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addComponent(txtVerifyCode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(180, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLookupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLookupActionPerformed
        // TODO add your handling code here:
        lookupStudent();
    }//GEN-LAST:event_btnLookupActionPerformed

    private void btnOpenBankPageActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOpenBankPageActionPerformed
        // TODO add your handling code here:
        openBankPaymentPage();
    }//GEN-LAST:event_btnOpenBankPageActionPerformed

    private void btnOkGenerateCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOkGenerateCodeActionPerformed
        // TODO add your handling code here:
        onGenerateCode();
    }//GEN-LAST:event_btnOkGenerateCodeActionPerformed

    private void btnVerifyCodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerifyCodeActionPerformed
        // TODO add your handling code here:
        onVerifyAndStore();
    }//GEN-LAST:event_btnVerifyCodeActionPerformed

    private void btnPayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPayActionPerformed
        // TODO add your handling code here:
        onPayGenerateReport();
    }//GEN-LAST:event_btnPayActionPerformed

    private void btnInvoiceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnInvoiceActionPerformed
        // TODO add your handling code here:
        if (currentStuNo == null) {
            JOptionPane.showMessageDialog(this, "Lookup student first");
            return;
        }
 
       // --- Database connection ---
    try {
        Class.forName("com.mysql.cj.jdbc.Driver");
        Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/uokdatabase",
                "root",
                "mlsp20021020"
        );

        String sql = "SELECT stuno, fullname, nic, phoneno, email, gender " +
                     "FROM student INNER JOIN gender " +
                     "ON student.gender_gender_id = gender.gender_id " +
                     "WHERE stuno = ?";
        PreparedStatement ps = con.prepareStatement(sql);
        List<Map<String, ?>> dataList = new ArrayList<>();
        ps.setString(1, currentStuNo);
        ResultSet rs = ps.executeQuery();

        if (!rs.next()) {
            JOptionPane.showMessageDialog(this, "Student not found!");
            con.close();
            return;
        }
  // --- Extract student data ---
        String stuno = rs.getString("stuno");
        String fullname = rs.getString("fullname");
        String nic = rs.getString("nic");
        String phoneno = rs.getString("phoneno");
        String email = rs.getString("email");
        String gender = rs.getString("gender");

       
        
        ps.executeBatch();
        JOptionPane.showMessageDialog(this, "Verified Successfully!");

        InputStream reportStream = getClass().getResourceAsStream("/report/Student.jrxml");
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // Prepare data for JasperReport
        Map<String, Object> parameters = new HashMap<>();
      
        parameters.put("stuno", stuno);
        parameters.put("fullname", fullname);
        parameters.put("nic", nic);
        parameters.put("phoneno", phoneno);
        parameters.put("email", email);
        parameters.put("gender", gender);
        dataList.add(parameters);
        
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(dataList);
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), dataSource);
         

        
        // View report at 50% zoom
       JasperViewer viewer = new JasperViewer(jasperPrint, false);
        viewer.setZoomRatio(0.5f);
        viewer.setVisible(true);
        
        //JasperExportManager.exportReportToPdfFile(jasperPrint, "StudentReport.pdf");
        
    // --- Save as PDF only ---
          String pdfPath = "C:\\UOKPhotos\\StudentReport_" + stuno.replace("/", "_") + ".pdf";
          JasperExportManager.exportReportToPdfFile(jasperPrint, pdfPath);
        //  JasperExportManager.exportReportToPdfFile(jasperPrint, "StudentReport.pdf");
         
         JOptionPane.showMessageDialog(this, "Report saved successfully at:\n" + pdfPath);

        // --- Optional: open the saved PDF automatically ---
         try {
            java.awt.Desktop.getDesktop().open(new java.io.File(pdfPath));
       } catch (Exception ex) {
           JOptionPane.showMessageDialog(this, "Saved but couldn't open automatically: " + ex.getMessage());
       }

        rs.close();
        ps.close();
        con.close();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Error generating report: " + e.getMessage());
        e.printStackTrace();
    }
    }//GEN-LAST:event_btnInvoiceActionPerformed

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
            java.util.logging.Logger.getLogger(YearRegistration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(YearRegistration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(YearRegistration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(YearRegistration.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
    //    java.awt.EventQueue.invokeLater(new Runnable() {
        //    public void run() {
                  SwingUtilities.invokeLater(() -> {
            YearRegistration win = new YearRegistration();
            win.setVisible(true);
      //  });
    
               // new YearRegistration().setVisible(true);
            
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bankLogosPanel;
    private javax.swing.JButton btnInvoice;
    private javax.swing.JButton btnLookup;
    private javax.swing.JButton btnOkGenerateCode;
    private javax.swing.JButton btnOpenBankPage;
    private javax.swing.JButton btnPay;
    private javax.swing.JButton btnVerifyCode;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblEmail;
    private javax.swing.JLabel lblGeneratedCode;
    private javax.swing.JLabel lblNIC;
    private javax.swing.JLabel lblName;
    private javax.swing.JTextArea taReceipt;
    private javax.swing.JTextField txtBankName;
    private javax.swing.JTextField txtCardNo;
    private javax.swing.JTextField txtMonth;
    private javax.swing.JTextField txtStuNo;
    private javax.swing.JTextField txtVerifyCode;
    private javax.swing.JTextField txtYear;
    // End of variables declaration//GEN-END:variables
}
