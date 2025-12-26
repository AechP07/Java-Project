package expensetracker;

import javax.swing.*;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

public class TrackIt extends JFrame{
	//Components
	private JTable transactionTable;
	private JLabel totalLabel, topCatLabel;
	private JComboBox<String> monthSelector;
	private JButton setLimitsButton, summaryButton;

	private ArrayList<String[]> transactions = new ArrayList<>();
	private Map<String, Double> categoryLimits = new HashMap<>();
	
	//constructor for title in frame
	public TrackIt() {
		
		setTitle("TrackIt - Expense Tracker");
		setSize(800, 600);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null); // to control pos of window and doesn't make it visible
		getContentPane().setBackground(new Color(245, 245, 245));
		
		//Top Panel
		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // creates panel and aligns components to left
		monthSelector = new JComboBox<>(new String[] {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"});
		monthSelector.setPreferredSize(new Dimension(170, 26));
		monthSelector.setBackground(new Color(26, 188, 156));   
		monthSelector.setForeground(Color.WHITE); 
		monthSelector.setFont(new Font("Segoe UI", Font.BOLD, 14));
		monthSelector.setFocusable(false);


		summaryButton = new JButton("View Summary");
		setLimitsButton = new JButton("Set Limits");
		JButton annualButton = new JButton("Annual Summary");
		topPanel.add(annualButton);

		annualButton.addActionListener(e -> openAnnualSummary());
		
		topPanel.setBorder(BorderFactory.createCompoundBorder(
		        BorderFactory.createLineBorder(new Color(200,200,200), 1),
		        BorderFactory.createEmptyBorder(10,10,10,10)
		));
		
		summaryButton.setBackground(new Color(26, 188, 156)); 
		summaryButton.setForeground(Color.WHITE);
		summaryButton.setFocusPainted(false);
		summaryButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		summaryButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		
		setLimitsButton.setBackground(new Color(26, 188, 156)); 
		setLimitsButton.setForeground(Color.WHITE);
		setLimitsButton.setFocusPainted(false);
		setLimitsButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		setLimitsButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		
		annualButton.setBackground(new Color(26, 188, 156)); 
		annualButton.setForeground(Color.WHITE);
		annualButton.setFocusPainted(false);
		annualButton.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
		annualButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
		
		topPanel.add(new JLabel("Select Month:"));
		topPanel.add(monthSelector);
		topPanel.add(summaryButton);
		topPanel.add(setLimitsButton);
		annualButton.setPreferredSize(new Dimension(130, 30));
		summaryButton.setPreferredSize(new Dimension(130, 30));
		setLimitsButton.setPreferredSize(new Dimension(130, 30));

		add(topPanel, BorderLayout.NORTH); // added to top of the frame
		
		//Center Panel - Table
		String[] columns = {"Date", "Description", "Amount(Rs.)", "Category"}; // column names
		transactionTable = new JTable(new Object[0][columns.length], columns); // table with 4 columns
		JTableHeader header = transactionTable.getTableHeader();
		header.setBackground(new Color(26, 188, 156));   // teal
		header.setForeground(Color.WHITE);              // white text
		header.setFont(new Font("Segoe UI", Font.BOLD, 14));

		transactionTable.setRowHeight(28);
		transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 16));
		transactionTable.setRowHeight(transactionTable.getFont().getSize() + 12);
		transactionTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
		transactionTable.setShowGrid(true);
		transactionTable.setGridColor(new Color(200,200,200));	
		
		JScrollPane tableScroll = new JScrollPane(transactionTable);
		tableScroll.setPreferredSize(new Dimension(780, 450));
		add(tableScroll, BorderLayout.CENTER);
		
		//Bottom Panel
		JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		totalLabel = new JLabel("Total: Rs.0.00");
		topCatLabel = new JLabel("Top Category: None");
		bottomPanel.add(topCatLabel);
		bottomPanel.add(totalLabel);
		add(bottomPanel, BorderLayout.SOUTH);
		bottomPanel.setBorder(BorderFactory.createCompoundBorder(
		        BorderFactory.createLineBorder(new Color(200,200,200), 1),
		        BorderFactory.createEmptyBorder(10,10,10,10)
		));
		
		topPanel.setBackground(new Color(250, 250, 250));   // very light grey
		transactionTable.setBackground(Color.WHITE);
		bottomPanel.setBackground(new Color(245,245,245));

		
		//Event - Load CSV when month changes
		monthSelector.addActionListener(e -> {
			String month = (String) monthSelector.getSelectedItem();
			loadMonthData(month);
		});
		loadMonthData((String) monthSelector.getSelectedItem());

		
		summaryButton.addActionListener(e -> openSummaryWindow());
		
		setLimitsButton.addActionListener(e -> openSetLimitsDialog());
		
		setVisible(true);
	}
	
	// Load & categorize transactions from CSV based on month
	private void loadMonthData(String month) {
		String filePath = "data/" + month + ".csv";
		transactions.clear();
		categoryLimits.clear();
		
		File csvFile = new File(filePath);
		if(!csvFile.exists()) {
			JOptionPane.showMessageDialog(this, "No data found for " + month + ".");
			refreshTable();
			totalLabel.setText("Total: Rs.0.00");
			topCatLabel.setText("Top Category: None");
			return;
		}
		
		try(BufferedReader br = new BufferedReader(new FileReader(csvFile))){
			String line;
			while((line = br.readLine()) != null) {
				String[] data = line.split(",");
				if(data.length < 3) continue;
				
				String date = data[0].trim();
				String desc = data[1].trim().toLowerCase();
				String amount = data[2].trim();
				String category = categorize(desc);
				
				transactions.add(new String[] {date, data[1].trim(), amount, category});
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error reading file: " +ex.getMessage());
		}
		
		//Load category limits
		loadCategoryLimits(month);
		
		//Refresh table & calculate summary
		refreshTable();
		calculateSummary();
	}
	
	//Automatically categorize the data
	private String categorize(String desc) {
		if(desc.contains("swiggy") || desc.contains("zomato") || desc.contains("dominos"))
			return "Food";
		else if (desc.contains("rapido") || desc.contains("ola") || desc.contains("uber"))
			return "Transport";
		else if (desc.contains("bill") || desc.contains("recharge") || desc.contains("electricity") || desc.contains("jio") || desc.contains("airtel"))
            return "Bills & Utilities";
        else if (desc.contains("rent") || desc.contains("room"))
            return "Rent/Housing";
        else if (desc.contains("amazon") || desc.contains("myntra"))
            return "Shopping";
        else if (desc.contains("netflix") || desc.contains("prime") || desc.contains("hotstar"))
            return "Entertainment";
        else if (desc.contains("school") || desc.contains("fee") || desc.contains("course"))
            return "Education";
        else if (desc.contains("loan") || desc.contains("emi"))
            return "Loans & EMIs";
        else if (desc.contains("insurance"))
            return "Insurance";
        else if (desc.contains("trip") || desc.contains("travel") || desc.contains("vacation"))
            return "Vacation";
        else
            return "Others";
	}
	
	// ==================== ANNUAL SUMMARY WINDOW ====================
	private void openAnnualSummary() {

	    JDialog dialog = new JDialog(this, "Annual Expense Summary", true);
	    dialog.setSize(800, 700);
	    dialog.setLayout(new BorderLayout());
	    dialog.setLocationRelativeTo(this);

	    String[] months = {"January","February","March","April","May","June","July",
	                       "August","September","October","November","December"};

	    Map<String, Double> monthTotals = new HashMap<>();
	    Map<String, Double> yearlyCatTotals = new HashMap<>();

	    // Loop through all months
	    for (String month : months) {
	        File csvFile = new File("data/" + month + ".csv");

	        if (!csvFile.exists()) {
	            monthTotals.put(month, 0.0);
	            continue;
	        }

	        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
	            String line;
	            double total = 0;

	            while ((line = br.readLine()) != null) {
	                String[] data = line.split(",");
	                if (data.length < 3) continue;

	                double amt = Double.parseDouble(data[2].trim());
	                total += amt;

	                // yearly category accumulation
	                String desc = data[1].trim().toLowerCase();
	                String cat = categorize(desc);
	                yearlyCatTotals.put(cat, yearlyCatTotals.getOrDefault(cat, 0.0) + amt);
	            }

	            monthTotals.put(month, total);

	        } catch (Exception ex) {}
	    }

	    // ---------------- TABLE DATA ----------------
	    String[] colNames = {"Month", "Total Spent (₹)"};
	    Object[][] tableData = new Object[12][2];

	    for (int i = 0; i < 12; i++) {
	        tableData[i][0] = months[i];
	        tableData[i][1] = String.format("%.2f", monthTotals.get(months[i]));
	    }

	    JTable table = new JTable(tableData, colNames);
	    table.setRowHeight(22);
	    JScrollPane tableScroll = new JScrollPane(table);

	    // ---------------- PIE CHART ----------------
	    JPanel piePanel = new JPanel() {
	        @Override
	        protected void paintComponent(Graphics g) {
	            super.paintComponent(g);

	            Graphics2D g2 = (Graphics2D) g;
	            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

	            int x = 100, y = 50, width = 300, height = 300;

	            double sum = 0;
	            for (double v : yearlyCatTotals.values()) sum += v;

	            int startAngle = 0;
	            Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, new Color(128, 0, 255),
	                              Color.PINK, Color.CYAN, Color.ORANGE, Color.GRAY, Color.DARK_GRAY};

	            int idx = 0;
	            for (String cat : yearlyCatTotals.keySet()) {
	                double val = yearlyCatTotals.get(cat);
	                int angle = (int)((val / sum) * 360);
	                if (sum == 0) {
	                    g.drawString("No data available to display", 200, 200);
	                    return;
	                }


	                g.setColor(colors[idx % colors.length]);
	                g.fillArc(x, y, width, height, startAngle, angle);
	                startAngle += angle;

	                g.fillRect(450, 80 + idx * 20, 15, 15);
	                g.drawString(cat, 470, 93 + idx * 20);
	                idx++;
	            }
	        }
	    };

	    piePanel.setPreferredSize(new Dimension(600, 400));
	 
	    tableScroll.setPreferredSize(new Dimension(800, 250));

	    dialog.add(tableScroll, BorderLayout.NORTH);
	    dialog.add(piePanel, BorderLayout.SOUTH);

	    dialog.setVisible(true);
	}
	
	// Refresh table with new data
	private void refreshTable() {
		String[] columns = {"Date", "Description", "Amount(Rs.)", "Category"};
		Object[][] data = new Object[transactions.size()][4];
		
		for(int i = 0; i < transactions.size(); i++) {
			data[i] = transactions.get(i);
		}
		
		transactionTable.setModel(new javax.swing.table.DefaultTableModel(data, columns));
	}
	
	private void loadCategoryLimits(String month) {
		File file = new File("data/limits.csv");
		if(!file.exists()) return;
		
		try(BufferedReader br = new BufferedReader(new FileReader(file))){
			String line;
			br.readLine();
			while((line = br.readLine()) != null) {
				String[] parts = line.split(",");
				if(parts.length < 3) continue;
				if(!parts[0].trim().equalsIgnoreCase(month)) continue;
				
				String category = parts[1].trim();
				double limit = Double.parseDouble(parts[2].trim());
				categoryLimits.put(category, limit);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Error reading limits.csv: " + ex.getMessage());
		}
	}
	
	//Calculate summary
	private void calculateSummary() {
		double total = 0;
		HashMap<String, Double> categoryTotals = new HashMap<>();
		
		for(String[] t : transactions) {
			double amt = Double.parseDouble(t[2]);
			total += amt;
			categoryTotals.put(t[3], categoryTotals.getOrDefault(t[3], 0.0) + amt);
		}
		
		//Find top category
		String topCategory = "None";
		double max = 0;
		for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
			if (entry.getValue() > max) {
				max = entry.getValue();
				topCategory = entry.getKey();
			}
		}
		
		totalLabel.setText("Total: Rs." + String.format("%.2f", total));
		topCatLabel.setText("Top Category: " + topCategory);
		
		//Check limits
		for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
			String cat = entry.getKey();
			double spent = entry.getValue();
			if(categoryLimits.containsKey(cat)) {
				double limit = categoryLimits.get(cat);
				if(spent > limit) {
					JOptionPane.showMessageDialog(this, cat + " exceeded its limit(" + limit + ") by Rs." + String.format("%.2f", spent - limit));
				}
			}
		}
	}
	
	// Summary Window
	private void openSummaryWindow() {

	    JDialog summaryDialog = new JDialog(this, "Monthly Summary", true);
	    summaryDialog.setSize(700, 700);
	    summaryDialog.setLayout(new BorderLayout());
	    summaryDialog.setLocationRelativeTo(this);

	    // ---------- CATEGORY TOTALS ----------
	    Map<String, Double> catTotals = new HashMap<>();
	    double total = 0;

	    for (String[] t : transactions) {
	        double amt = Double.parseDouble(t[2]);
	        total += amt;
	       
	        catTotals.put(t[3], catTotals.getOrDefault(t[3], 0.0) + amt);
	    }
	    final double finalTotal = total;

	    // ---------- TABLE DATA ----------
	    String[] colNames = {"Category", "Amount (₹)", "Limit", "Remaining / Exceeded"};
	    Object[][] data = new Object[catTotals.size()][4];

	    int i = 0;
	    for (String cat : catTotals.keySet()) {
	        double spent = catTotals.get(cat);
	        double limit = categoryLimits.getOrDefault(cat, 0.0);

	        String status;
	        if (categoryLimits.containsKey(cat)) {
	            if (spent > limit)
	                status = "Exceeded by ₹" + String.format("%.2f", spent - limit);
	            else
	                status = "Remaining: ₹" + String.format("%.2f", limit - spent);
	        } else {
	            status = "No limit set";
	        }

	        data[i][0] = cat;
	        data[i][1] = String.format("%.2f", spent);
	        data[i][2] = limit == 0 ? "-" : "₹" + limit;
	        data[i][3] = status;
	        i++;
	    }

	    JTable table = new JTable(data, colNames);
	    table.setRowHeight(22);
	    JScrollPane scrollPane = new JScrollPane(table);

	    // ---------- PIE CHART ----------
	    JPanel piePanel = new JPanel() {
	        @Override
	        protected void paintComponent(Graphics g) {
	            super.paintComponent(g);

	            Graphics2D g2 = (Graphics2D) g;
	            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
	            int x = 100, y = 30, width = 300, height = 300;

	            double sum = finalTotal;
	            int startAngle = 0;

	            Color[] colors = { Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, new Color(128, 0, 255),
	                               Color.PINK, Color.CYAN, Color.ORANGE, Color.GRAY, Color.DARK_GRAY };


	            int idx = 0;
	            for (String cat : catTotals.keySet()) {
	                double val = catTotals.get(cat);
	                int angle = (int) Math.round((val / sum) * 360);

	                g.setColor(colors[idx % colors.length]);
	                g.fillArc(x, y, width, height, startAngle, angle);
	                startAngle += angle;

	                // Legend
	                g.fillRect(450, 50 + (idx * 25), 15, 15);
	                g.drawString(cat, 470, 62 + (idx * 25));
	                idx++;
	            }
	        }
	    };
	    piePanel.setPreferredSize(new Dimension(600, 400));

	    // Add to dialog
	 // Create a vertical container
	    JPanel content = new JPanel();
	    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

	    content.add(scrollPane);
	    content.add(piePanel);

	    summaryDialog.add(content, BorderLayout.CENTER);
	    content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));


	    summaryDialog.setVisible(true);
	}

	
	//Open dialog to set limits
	private void openSetLimitsDialog() {
		JDialog dialog = new JDialog(this, "Set Category Limit", true);
        dialog.setSize(400, 250);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setLocationRelativeTo(this);

        JComboBox<String> monthBox = new JComboBox<>(new String[]{
            "January","February","March","April","May","June",
            "July","August","September","October","November","December"
        });
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{
            "Food","Transport","Bills & Utilities","Rent/Housing","Shopping",
            "Entertainment","Education","Loans & EMIs","Insurance","Vacation","Others"
        });
        JTextField limitField = new JTextField();

        dialog.add(new JLabel("Select Month:"));
        dialog.add(monthBox);
        dialog.add(new JLabel("Select Category:"));
        dialog.add(categoryBox);
        dialog.add(new JLabel("Set Limit (₹):"));
        dialog.add(limitField);

        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        dialog.add(saveBtn);
        dialog.add(cancelBtn);
        saveBtn.setBackground(new Color(26, 188, 156));   
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        cancelBtn.setBackground(new Color(26, 188, 156));   
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));


        saveBtn.addActionListener(e -> {
            String month = (String) monthBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            double limit;
            try {
                limit = Double.parseDouble(limitField.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Enter a valid number for limit!");
                return;
            }
            saveLimit(month, category, limit);
            dialog.dispose();
            if (month.equals(monthSelector.getSelectedItem()))
                loadMonthData(month); // reload if current month
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.setVisible(true);
    }

    // Save/update limit in limits.csv
    private void saveLimit(String month, String category, double limit) {
        File file = new File("data/limits.csv");
        ArrayList<String> lines = new ArrayList<>();
        boolean updated = false;

        // read existing lines
        try {
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String header = br.readLine();
                lines.add(header != null ? header : "Month,Category,Limit");

                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length < 3) continue;
                    if (parts[0].equalsIgnoreCase(month) && parts[1].equalsIgnoreCase(category)) {
                        lines.add(month + "," + category + "," + limit);
                        updated = true;
                    } else {
                        lines.add(line);
                    }
                }
                br.close();
            } else {
                lines.add("Month,Category,Limit");
            }

            if (!updated) {
                lines.add(month + "," + category + "," + limit);
            }

            BufferedWriter bw = new BufferedWriter(new FileWriter(file));
            for (String l : lines) {
                bw.write(l);
                bw.newLine();
            }
            bw.close();
            JOptionPane.showMessageDialog(this, "Limit saved successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error saving limit: " + ex.getMessage());
        }
    }

	
	//Main
	public static void main(String[] args) {
		SwingUtilities.invokeLater(TrackIt::new);
	}
}