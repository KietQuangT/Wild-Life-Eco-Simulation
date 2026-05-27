package UIandRender.Card;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class Setup extends JPanel {
    private JSlider forestSlider;
    private JSlider lakeSlider;
    
    // THÊM: Nhãn hiển thị tỷ lệ Đồng cỏ
    private JLabel meadowLabel; 
    
    private JSpinner rabbitSpinner;
    private JSpinner wolfSpinner;
    private JSpinner treeSpinner;
    private JSpinner grassSpinner;
    private JSpinner fishSpinner;
    private JSpinner algaSpinner;
    private JSpinner elephantSpinner;
    private JSpinner stoneSpinner;

    private JButton defaultButton;
    private JButton enterButton;
    private JButton returnButton;
    private BufferedImage backgroundImage;
    public Setup() {
        this.setLayout(new GridBagLayout());
        this.setBackground(new Color(35, 35, 35)); 
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        Font font = new Font("Arial", Font.BOLD, 16);
        Color textColor = Color.WHITE;

        // --- TẠO CÁC COMPONENT ---
        forestSlider = createSlider(0, 100, 40);
        lakeSlider = createSlider(0, 100, 20);

        // Khởi tạo nhãn Đồng cỏ (Màu xanh lá cho đúng chất đồng cỏ)
        meadowLabel = new JLabel("Meadow Ratio (%): 40 (100 - Forest - Lake)");
        meadowLabel.setFont(font);
        meadowLabel.setForeground(new Color(116, 195, 101)); 

        // --- LOGIC CHẶN TỶ LỆ VÀ CẬP NHẬT CHỮ ---
        forestSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int forest = forestSlider.getValue();
                int lake = lakeSlider.getValue();
                if (forest + lake > 100) {
                    lakeSlider.setValue(100 - forest);
                }
                updateMeadowLabel(); // Gọi hàm cập nhật chữ
            }
        });
        
        lakeSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int forest = forestSlider.getValue();
                int lake = lakeSlider.getValue();
                if (forest + lake > 100) {
                    forestSlider.setValue(100 - lake);
                }
                updateMeadowLabel(); // Gọi hàm cập nhật chữ
            }
        });

        // Spinners
        rabbitSpinner = new JSpinner(new SpinnerNumberModel(30	, 0, 100, 1));
        wolfSpinner = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
        treeSpinner = new JSpinner(new SpinnerNumberModel(25, 0, 100, 1));
        grassSpinner =new JSpinner(new SpinnerNumberModel(100,0,100,1));
        fishSpinner  = new JSpinner(new SpinnerNumberModel(5, 0, 100, 1));
        algaSpinner  = new JSpinner(new SpinnerNumberModel(10, 0, 200, 1));
        elephantSpinner  = new JSpinner(new SpinnerNumberModel(3, 0, 20, 1));
        stoneSpinner = new JSpinner(new SpinnerNumberModel(10, 0, 100, 1));
        defaultButton = new JButton("As Defaults");
        enterButton = new JButton("Enter");
        returnButton=new JButton("Return");

        // --- XẾP CHÚNG VÀO MÀN HÌNH ---
        int row = 0;
        
        addLabelAndComponent("Forest Ratio (%):", forestSlider, gbc, font, textColor, row++);
        addLabelAndComponent("Lake Ratio (%):", lakeSlider, gbc, font, textColor, row++);
        
        // --- XẾP NHÃN ĐỒNG CỎ VÀO GIỮA ---
        gbc.gridy = row++;
        gbc.gridx = 0;
        gbc.gridwidth = 2; // Cho phép dòng chữ chiếm cả 2 cột cho rộng rãi
        this.add(meadowLabel, gbc);
        gbc.gridwidth = 1; // Trả lại 1 cột cho các thành phần bên dưới
        
        addLabelAndComponent("Rabbit Count:", rabbitSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Wolf Count:", wolfSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Tree Count:", treeSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Grass Count:",grassSpinner,gbc,font,textColor,row++);
        addLabelAndComponent("Fish Count:", fishSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Alga Count:", algaSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Elephant Count:", elephantSpinner, gbc, font, textColor, row++);
        addLabelAndComponent("Stone Count:", stoneSpinner, gbc, font, textColor, row++);
        // Nút bấm
        gbc.gridy = row;
        gbc.gridx = 0;
        this.add(defaultButton, gbc);
        gbc.gridx = 1;
        this.add(enterButton, gbc);
        gbc.gridx=2;
        this.add(returnButton,gbc);
        // --- SỰ KIỆN NÚT DEFAULTS ---
        defaultButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                forestSlider.setValue(40);
                lakeSlider.setValue(20);
                rabbitSpinner.setValue(30);
                wolfSpinner.setValue(5);
                treeSpinner.setValue(25);
                grassSpinner.setValue(100);
                fishSpinner.setValue(5);
                algaSpinner.setValue(10);
                elephantSpinner.setValue(3);
                stoneSpinner.setValue(10);
                updateMeadowLabel(); // Cập nhật lại chữ khi bấm mặc định
            }
        });
    }

    // --- HÀM MỚI: TỰ ĐỘNG TÍNH TOÁN VÀ ĐỔI CHỮ ---
    private void updateMeadowLabel() {
        // Lấy giá trị int từ Slider và ép sang double
        double forest = (double) forestSlider.getValue();
        double lake = (double) lakeSlider.getValue();
        
        // Tính toán tỷ lệ Meadow
        double meadow = 100.0 - forest - lake;
        
        // Định dạng số thành dạng có 2 chữ số thập phân
        // "%.2f" có nghĩa là: f (float/double), .2 (2 số sau dấu phẩy)
        String formattedMeadow = String.format("%.2f", meadow);
        
        meadowLabel.setText("Meadow Ratio (%): " + formattedMeadow + " (100.00 - Forest - Lake)");
    }

    // Hàm phụ trợ tạo Slider
    private JSlider createSlider(int min, int max, int val) {
        JSlider slider = new JSlider(min, max, val);
        slider.setOpaque(false);
        slider.setForeground(Color.WHITE);
        slider.setMajorTickSpacing(20);
        slider.setPaintTicks(true);
        slider.setPaintLabels(true);
        return slider;
    }

    // Hàm phụ trợ xếp Label và Component
    private void addLabelAndComponent(String text, JComponent comp, GridBagConstraints gbc, Font font, Color color, int row) {
        gbc.gridy = row;
        gbc.gridx = 0;
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        this.add(label, gbc);

        gbc.gridx = 1;
        this.add(comp, gbc);
    }
    
    public JButton getReturnButton() {
		return returnButton;
	}

	public JButton getEnterButton() { return enterButton; }
    public double getForestRatio() { return forestSlider.getValue(); }
    public double getLakeRatio() { return lakeSlider.getValue(); }
    public int getRabbitCount() { return (int) rabbitSpinner.getValue(); }
    public int getWolfCount() { return (int) wolfSpinner.getValue(); }
    public int getTreeCount() { return (int) treeSpinner.getValue(); }
    public int getGlassCount() {return (int) grassSpinner.getValue(); }
    public int getFishCount()  { return (int) fishSpinner.getValue(); }
    public int getAlgaCount()  { return (int) algaSpinner.getValue(); }
    public int getElephantCount()  { return (int) elephantSpinner.getValue(); }
    public int getStoneCount() { return (int) stoneSpinner.getValue(); }
}