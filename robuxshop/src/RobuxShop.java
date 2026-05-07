import javax.swing.*;
import java.awt.*;
import java.util.*;

public class RobuxShop {

    private JFrame frame;

    private JTextField usernameField;
    private JLabel balanceLabel;
    private JLabel statsLabel;
    private JLabel saleLabel;

    private DefaultListModel<String> purchaseModel = new DefaultListModel<>();
    private DefaultListModel<String> skinModel = new DefaultListModel<>();

    private JList<String> purchaseList = new JList<>(purchaseModel);
    private JList<String> skinList = new JList<>(skinModel);

    private JButton removeSkinButton;
    private JButton sellSkinButton;
    private JButton refundButton;

    private int balance = 10000;

    private Map<String, Boolean> sub = new HashMap<>();
    private Map<String, Integer> robux = new HashMap<>();
    private Map<String, Integer> spent = new HashMap<>();

    private Random random = new Random();

    // 🎲 DAILY SALE
    private int dailyDiscount;
    private String dailyItem;

    public static void main(String[] args) {
        new RobuxShop();
    }

    public RobuxShop() {

        // 🎲 RANDOM DAILY ITEM + MAX 30% DISCOUNT
        String[] items = {"100", "500", "1000", "2500", "5000", "10000"};
        dailyItem = items[random.nextInt(items.length)];

        // 🔥 20% - 30% ONLY
        dailyDiscount = 20 + random.nextInt(11);

        frame = new JFrame("Robux Shop");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 650);
        frame.setLayout(new BorderLayout(10, 10));

        // TOP
        JPanel top = new JPanel(new GridLayout(4, 1));

        usernameField = new JTextField();
        usernameField.setBorder(BorderFactory.createTitledBorder("Username"));

        balanceLabel = new JLabel("", SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 18));

        saleLabel = new JLabel("", SwingConstants.CENTER);
        saleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        saleLabel.setForeground(Color.RED);

        statsLabel = new JLabel("", SwingConstants.CENTER);

        top.add(usernameField);
        top.add(balanceLabel);
        top.add(saleLabel);
        top.add(statsLabel);

        frame.add(top, BorderLayout.NORTH);

        // CENTER LISTS
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(purchaseList),
                new JScrollPane(skinList)
        );

        frame.add(split, BorderLayout.CENTER);

        // RIGHT BUTTONS
        JPanel right = new JPanel(new GridLayout(3, 1));

        removeSkinButton = new JButton("Remove Skin");
        sellSkinButton = new JButton("Sell Skin");
        refundButton = new JButton("Refund Purchase");

        right.add(removeSkinButton);
        right.add(sellSkinButton);
        right.add(refundButton);

        frame.add(right, BorderLayout.EAST);

        removeSkinButton.addActionListener(e -> removeSkin());
        sellSkinButton.addActionListener(e -> sellSkin());
        refundButton.addActionListener(e -> refundPurchase());

        // SHOP
        JPanel shop = new JPanel(new GridLayout(2, 4, 10, 10));

        shop.add(card("100 Robux", 5, 100));
        shop.add(card("500 Robux", 20, 500));
        shop.add(card("1000 Robux", 35, 1000));
        shop.add(card("2500 Robux", 70, 2500));
        shop.add(card("5000 Robux", 110, 5000));
        shop.add(card("10000 Robux", 150, 10000));

        shop.add(caseCard());
        shop.add(subCard());

        frame.add(shop, BorderLayout.SOUTH);

        frame.setVisible(true);

        updateUI();
    }

    // ---------------- DISCOUNT ----------------

    private int applyDiscount(String itemKey, int price) {

        String u = usernameField.getText().trim();
        int discount = 0;

        // 🎲 DAILY ITEM DISCOUNT
        if (itemKey.equals(dailyItem)) {
            discount += dailyDiscount; // max 30%
        }

        // 👑 SUB DISCOUNT
        if (sub.getOrDefault(u, false)) {
            discount += 20;
        }

        if (discount > 100) discount = 100;

        return price - (price * discount / 100);
    }

    // ---------------- CARDS ----------------

    private JPanel card(String name, int price, int robuxAmount) {
        JPanel p = style();

        JLabel l = new JLabel("<html><center>" + name + "<br>€" + price + "</center></html>");
        l.setHorizontalAlignment(SwingConstants.CENTER);

        p.setLayout(new BorderLayout());
        p.add(l);

        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                buy(robuxAmount, price, String.valueOf(robuxAmount));
            }
        });

        return p;
    }

    private JPanel caseCard() {
        JPanel p = style();

        JLabel l = new JLabel("CASE €25", SwingConstants.CENTER);

        p.setLayout(new BorderLayout());
        p.add(l);

        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (balance < 25) return;
                balance -= 25;
                giveSkin();
                updateUI();
            }
        });

        return p;
    }

    private JPanel subCard() {
        JPanel p = style();

        JLabel l = new JLabel("SUB €50 (-20% ALL)", SwingConstants.CENTER);

        p.setLayout(new BorderLayout());
        p.add(l);

        p.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                String u = usernameField.getText().trim();
                if (u.isEmpty()) return;

                if (sub.getOrDefault(u, false)) return;
                if (balance < 50) return;

                balance -= 50;
                sub.put(u, true);

                for (int i = 0; i < 10; i++) giveSkin();

                updateUI();
            }
        });

        return p;
    }

    private JPanel style() {
        JPanel p = new JPanel();
        p.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        p.setBackground(new Color(180, 220, 255));
        p.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return p;
    }

    // ---------------- BUY ----------------

    private void buy(int robuxAmount, int price, String key) {

        String u = usernameField.getText().trim();
        if (u.isEmpty()) return;

        int finalPrice = applyDiscount(key, price);

        if (balance < finalPrice) return;

        balance -= finalPrice;

        robux.put(u, robux.getOrDefault(u, 0) + robuxAmount);
        spent.put(u, spent.getOrDefault(u, 0) + finalPrice);

        purchaseModel.addElement(
                u + " | +" + robuxAmount +
                        " Robux | €" + finalPrice +
                        (key.equals(dailyItem) ? " (SALE)" : "")
        );

        updateUI();
    }

    // ---------------- SKINS ----------------

    private void giveSkin() {

        String u = usernameField.getText().trim();
        if (u.isEmpty()) return;

        String[] skins = {"Common", "Rare", "Epic", "Legendary"};
        int[] chance = {50, 30, 15, 5};

        int r = random.nextInt(100);
        int sum = 0;
        String skin = skins[0];

        for (int i = 0; i < skins.length; i++) {
            sum += chance[i];
            if (r < sum) {
                skin = skins[i];
                break;
            }
        }

        skinModel.addElement(u + " got " + skin);
    }

    // ---------------- SELL ----------------

    private void sellSkin() {

        int i = skinList.getSelectedIndex();
        if (i == -1) return;

        String item = skinModel.get(i);

        int price = 0;

        if (item.contains("Common")) price = 2;
        else if (item.contains("Rare")) price = 5;
        else if (item.contains("Epic")) price = 15;
        else if (item.contains("Legendary")) price = 40;

        balance += price;

        skinModel.remove(i);

        updateUI();
    }

    // ---------------- REFUND ----------------

    private void refundPurchase() {

        int i = purchaseList.getSelectedIndex();
        if (i == -1) return;

        String item = purchaseModel.get(i);

        if (!item.contains("€")) return;

        int price = Integer.parseInt(item.substring(item.lastIndexOf("€") + 1));

        balance += price;

        purchaseModel.remove(i);

        updateUI();
    }

    // ---------------- REMOVE ----------------

    private void removeSkin() {

        int i = skinList.getSelectedIndex();
        if (i != -1) skinModel.remove(i);
    }

    // ---------------- UI ----------------

    private void updateUI() {

        String u = usernameField.getText().trim();

        balanceLabel.setText("Balance: €" + balance);
        saleLabel.setText("Daily Sale: " + dailyItem + " (-" + dailyDiscount + "%)");

        if (u.isEmpty()) {
            statsLabel.setText("");
            return;
        }

        statsLabel.setText(
                "Robux: " + robux.getOrDefault(u, 0) +
                        " | Spent: €" + spent.getOrDefault(u, 0) +
                        (sub.getOrDefault(u, false) ? " | SUB ACTIVE" : "")
        );
    }
}