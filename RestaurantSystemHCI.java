import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RestaurantSystemHCI extends JFrame {

    private static class MenuItem {
        final String id;
        final String name;
        final String category;
        final double price;
        final String description;

        MenuItem(String id, String name, String category, double price, String description) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.description = description;
        }
    }

    private static class CartEntry {
        final MenuItem item;
        int quantity;

        CartEntry(MenuItem item, int quantity) {
            this.item = item;
            this.quantity = quantity;
        }

        double getSubtotal() {
            return item.price * quantity;
        }
    }

    private static class CompletedOrder {
        final int orderNumber;
        final String tableOrMode;
        final double total;
        final String summary;

        CompletedOrder(int orderNumber, String tableOrMode, double total, String summary) {
            this.orderNumber = orderNumber;
            this.tableOrMode = tableOrMode;
            this.total = total;
            this.summary = summary;
        }
    }

    private static final double TAX_RATE = 0.05;
    private final DecimalFormat moneyFormat = new DecimalFormat("#,##0.00");

    private final List<MenuItem> menuItems = new ArrayList<>();
    private final Map<String, CartEntry> cart = new LinkedHashMap<>();
    private final List<CompletedOrder> completedOrders = new ArrayList<>();
    private int nextOrderNumber = 101;

    private JPanel menuGridPanel;
    private JComboBox<String> categoryFilterBox;
    private JTextField searchField;
    private JComboBox<String> orderTypeBox;
    private DefaultTableModel cartTableModel;
    private JTable cartTable;
    private JLabel subtotalLabel;
    private JLabel taxLabel;
    private JLabel totalLabel;
    private JLabel statusBannerLabel;

    private DefaultTableModel menuAdminTableModel;
    private DefaultTableModel ordersHistoryTableModel;

    public RestaurantSystemHCI() {
        super("نظام إدارة وطلبات المطعم - واجهة HCI (Java Swing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);

        seedDefaultMenu();
        initUI();
        refreshMenuGrid();
        refreshCartView();
        refreshAdminTables();
    }

    private void seedDefaultMenu() {
        menuItems.add(new MenuItem("M01", "برجر لحم كلاسيك", "أطباق رئيسية", 8.50, "لحم بقري مشوي، جبن شيدر، خس، صلصة خاصة"));
        menuItems.add(new MenuItem("M02", "شاورما دجاج صاج", "أطباق رئيسية", 6.00, "دجاج متبل مشوي مع ثومية ومخلل"));
        menuItems.add(new MenuItem("M03", "بيتزا مارجريتا", "أطباق رئيسية", 10.00, "عجينة مخبوزة، صلصة طماطم، جبن موزاريلا، ريحان"));
        menuItems.add(new MenuItem("M04", "باستا ألفريدو بالدجاج", "أطباق رئيسية", 9.50, "مكرونة بيني مع صوص كريمي وقطع دجاج"));
        menuItems.add(new MenuItem("A01", "بطاطس مقلية مقرمشة", "مقبلات", 3.00, "بطاطس ذهبية مع رشة ملح وبهارات"));
        menuItems.add(new MenuItem("A02", "حمص بالطحينة", "مقبلات", 3.50, "حمص ناعم بزيت الزيتون مع خبز طازج"));
        menuItems.add(new MenuItem("D01", "عصير ليمون بالنعناع", "مشروبات", 2.50, "ليمون طازج مثلج مع أوراق النعناع"));
        menuItems.add(new MenuItem("D02", "مشروب غازي بارد", "مشروبات", 1.75, "علبة باردة منعشة"));
        menuItems.add(new MenuItem("S01", "تشيز كيك فراولة", "حلويات", 4.50, "طبقة بسكويت وكريمة جبن مع صوص الفراولة"));
    }

    private void initUI() {
        JPanel rootPanel = new JPanel(new BorderLayout(10, 10));
        rootPanel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel topHeader = new JPanel(new BorderLayout(10, 0));
        topHeader.setBorder(new EmptyBorder(6, 10, 6, 10));
        topHeader.setBackground(new Color(242, 246, 250));

        JLabel titleLabel = new JLabel("مطعم الواحة — نظام نقاط البيع والطلبات التفاعلي");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 17));

        statusBannerLabel = new JLabel("جاهز لاستقبال الطلبات");
        statusBannerLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusBannerLabel.setForeground(new Color(22, 101, 52));

        topHeader.add(titleLabel, BorderLayout.WEST);
        topHeader.add(statusBannerLabel, BorderLayout.EAST);
        rootPanel.add(topHeader, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 13));
        tabbedPane.addTab("نقطة الطلب والبيع (POS)", buildOrderTab());
        tabbedPane.addTab("إدارة القائمة وسجل الطلبات", buildManagementTab());

        rootPanel.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    private JPanel buildOrderTab() {
        JPanel orderTab = new JPanel(new BorderLayout(12, 0));
        orderTab.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel leftPanel = new JPanel(new BorderLayout(8, 8));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterBar.add(new JLabel("الفئة:"));
        categoryFilterBox = new JComboBox<>(new String[]{
                "الكل", "أطباق رئيسية", "مقبلات", "مشروبات", "حلويات"
        });
        categoryFilterBox.addActionListener(e -> refreshMenuGrid());
        filterBar.add(categoryFilterBox);

        filterBar.add(new JLabel("بحث:"));
        searchField = new JTextField(16);
        searchField.setToolTipText("ابحث باسم الصنف أو المكونات");
        searchField.addActionListener(e -> refreshMenuGrid());
        filterBar.add(searchField);

        JButton searchBtn = new JButton("تحديث");
        searchBtn.addActionListener(e -> refreshMenuGrid());
        filterBar.add(searchBtn);

        leftPanel.add(filterBar, BorderLayout.NORTH);

        menuGridPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        menuGridPanel.setBorder(new EmptyBorder(4, 4, 4, 4));

        JScrollPane menuScroll = new JScrollPane(menuGridPanel);
        menuScroll.getVerticalScrollBar().setUnitIncrement(16);
        menuScroll.setBorder(BorderFactory.createTitledBorder("قائمة الطعام (اضغط لإضافة الصنف للطلب)"));
        leftPanel.add(menuScroll, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
        rightPanel.setPreferredSize(new Dimension(430, 0));
        rightPanel.setBorder(BorderFactory.createTitledBorder("الطلب الحالي"));

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        modePanel.add(new JLabel("نوع الطلب / الطاولة:"));
        orderTypeBox = new JComboBox<>(new String[]{
                "داخل المطعم - طاولة 1",
                "داخل المطعم - طاولة 2",
                "داخل المطعم - طاولة 3",
                "داخل المطعم - طاولة 4",
                "استلام سريع (Takeaway)"
        });
        modePanel.add(orderTypeBox);
        rightPanel.add(modePanel, BorderLayout.NORTH);

        cartTableModel = new DefaultTableModel(
                new Object[]{"الصنف", "الكمية", "سعر الوحدة", "الإجمالي"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        cartTable.setRowHeight(26);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        JPanel bottomCartPanel = new JPanel(new BorderLayout(6, 8));
        bottomCartPanel.setBorder(new EmptyBorder(6, 6, 4, 6));

        JPanel qtyControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        JButton incBtn = new JButton("+ زيادة");
        JButton decBtn = new JButton("- إنقاص");
        JButton removeBtn = new JButton("حذف الصنف");
        JButton clearBtn = new JButton("تفريغ الطلب");

        incBtn.addActionListener(e -> adjustSelectedQuantity(1));
        decBtn.addActionListener(e -> adjustSelectedQuantity(-1));
        removeBtn.addActionListener(e -> removeSelectedItem());
        clearBtn.addActionListener(e -> clearCartWithConfirmation());

        qtyControls.add(incBtn);
        qtyControls.add(decBtn);
        qtyControls.add(removeBtn);
        qtyControls.add(clearBtn);
        bottomCartPanel.add(qtyControls, BorderLayout.NORTH);

        JPanel summaryPanel = new JPanel(new GridLayout(3, 2, 4, 4));
        subtotalLabel = new JLabel("0.00", SwingConstants.RIGHT);
        taxLabel = new JLabel("0.00", SwingConstants.RIGHT);
        totalLabel = new JLabel("0.00", SwingConstants.RIGHT);
        totalLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        summaryPanel.add(new JLabel("المجموع الفرعي:"));
        summaryPanel.add(subtotalLabel);
        summaryPanel.add(new JLabel("الضريبة (5%):"));
        summaryPanel.add(taxLabel);
        summaryPanel.add(new JLabel("الإجمالي النهائي:"));
        summaryPanel.add(totalLabel);
        bottomCartPanel.add(summaryPanel, BorderLayout.CENTER);

        JButton checkoutBtn = new JButton("تأكيد وإصدار الفاتورة");
        checkoutBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        checkoutBtn.setBackground(new Color(22, 101, 52));
        checkoutBtn.setForeground(Color.WHITE);
        checkoutBtn.setFocusPainted(false);
        checkoutBtn.setPreferredSize(new Dimension(0, 40));
        checkoutBtn.addActionListener(e -> processCheckout());

        bottomCartPanel.add(checkoutBtn, BorderLayout.SOUTH);
        rightPanel.add(bottomCartPanel, BorderLayout.SOUTH);

        orderTab.add(leftPanel, BorderLayout.CENTER);
        orderTab.add(rightPanel, BorderLayout.EAST);
        return orderTab;
    }

    private JPanel buildManagementTab() {
        JPanel mgmtTab = new JPanel(new GridLayout(2, 1, 10, 10));
        mgmtTab.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel menuMgmtPanel = new JPanel(new BorderLayout(6, 6));
        menuMgmtPanel.setBorder(BorderFactory.createTitledBorder("إدارة أصناف القائمة"));

        menuAdminTableModel = new DefaultTableModel(
                new Object[]{"الرمز", "اسم الصنف", "الفئة", "السعر", "الوصف"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable menuAdminTable = new JTable(menuAdminTableModel);
        menuAdminTable.setRowHeight(24);
        menuMgmtPanel.add(new JScrollPane(menuAdminTable), BorderLayout.CENTER);

        JPanel addForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JTextField nameInput = new JTextField(12);
        JComboBox<String> catInput = new JComboBox<>(new String[]{
                "أطباق رئيسية", "مقبلات", "مشروبات", "حلويات"
        });
        JTextField priceInput = new JTextField(6);
        JTextField descInput = new JTextField(16);
        JButton addItemBtn = new JButton("إضافة صنف للقائمة");

        addItemBtn.addActionListener(e -> {
            String name = nameInput.getText().trim();
            String category = (String) catInput.getSelectedItem();
            String priceText = priceInput.getText().trim();
            String desc = descInput.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "يرجى إدخال اسم الصنف.", "تنبيه إدخال", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double price;
            try {
                price = Double.parseDouble(priceText);
                if (price <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "يرجى إدخال سعر رقمي صحيح أكبر من الصفر.", "خطأ في السعر", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String newId = "M" + (menuItems.size() + 10);
            menuItems.add(new MenuItem(
                    newId,
                    name,
                    category,
                    price,
                    desc.isEmpty() ? "صنف طازج من إعداد المطعم" : desc
            ));

            nameInput.setText("");
            priceInput.setText("");
            descInput.setText("");
            refreshMenuGrid();
            refreshAdminTables();
            setStatus("تمت إضافة الصنف: " + name);
        });

        addForm.add(new JLabel("الاسم:"));
        addForm.add(nameInput);
        addForm.add(new JLabel("الفئة:"));
        addForm.add(catInput);
        addForm.add(new JLabel("السعر:"));
        addForm.add(priceInput);
        addForm.add(new JLabel("الوصف:"));
        addForm.add(descInput);
        addForm.add(addItemBtn);

        menuMgmtPanel.add(addForm, BorderLayout.SOUTH);

        JPanel ordersPanel = new JPanel(new BorderLayout(6, 6));
        ordersPanel.setBorder(BorderFactory.createTitledBorder("سجل الطلبات المؤكدة"));

        ordersHistoryTableModel = new DefaultTableModel(
                new Object[]{"رقم الطلب", "نوع الطلب / الطاولة", "الإجمالي", "تفاصيل الأصناف"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable ordersTable = new JTable(ordersHistoryTableModel);
        ordersTable.setRowHeight(24);
        ordersPanel.add(new JScrollPane(ordersTable), BorderLayout.CENTER);

        mgmtTab.add(menuMgmtPanel);
        mgmtTab.add(ordersPanel);
        return mgmtTab;
    }

    private void refreshMenuGrid() {
        menuGridPanel.removeAll();
        String selectedCategory = (String) categoryFilterBox.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();

        for (MenuItem item : menuItems) {
            boolean matchesCategory = "الكل".equals(selectedCategory) || item.category.equals(selectedCategory);
            boolean matchesQuery = query.isEmpty()
                    || item.name.toLowerCase().contains(query)
                    || item.description.toLowerCase().contains(query);

            if (matchesCategory && matchesQuery) {
                menuGridPanel.add(createMenuCard(item));
            }
        }

        if (menuGridPanel.getComponentCount() == 0) {
            JLabel emptyLabel = new JLabel("لا توجد أصناف مطابقة للبحث أو الفئة المختارة.", SwingConstants.CENTER);
            emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 14));
            menuGridPanel.add(emptyLabel);
        }

        menuGridPanel.revalidate();
        menuGridPanel.repaint();
    }

    private JPanel createMenuCard(MenuItem item) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        card.setBackground(Color.WHITE);

        JLabel nameLbl = new JLabel(item.name);
        nameLbl.setFont(new Font("SansSerif", Font.BOLD, 14));

        JLabel priceLbl = new JLabel(moneyFormat.format(item.price) + " د.ع");
        priceLbl.setFont(new Font("SansSerif", Font.BOLD, 13));
        priceLbl.setForeground(new Color(30, 64, 175));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);
        topRow.add(nameLbl, BorderLayout.WEST);
        topRow.add(priceLbl, BorderLayout.EAST);

        JTextArea descArea = new JTextArea(item.description);
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setFocusable(false);
        descArea.setOpaque(false);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 12));
        descArea.setForeground(new Color(71, 85, 105));

        JButton addBtn = new JButton("إضافة إلى الطلب");
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> addItemToCart(item));

        card.add(topRow, BorderLayout.NORTH);
        card.add(descArea, BorderLayout.CENTER);
        card.add(addBtn, BorderLayout.SOUTH);
        return card;
    }

    private void addItemToCart(MenuItem item) {
        CartEntry entry = cart.get(item.id);
        if (entry == null) {
            cart.put(item.id, new CartEntry(item, 1));
        } else {
            entry.quantity++;
        }
        refreshCartView();
        setStatus("تمت إضافة: " + item.name);
    }

    private List<CartEntry> getCartEntriesInOrder() {
        return new ArrayList<>(cart.values());
    }

    private void adjustSelectedQuantity(int delta) {
        int selectedRow = cartTable.getSelectedRow();
        List<CartEntry> entries = getCartEntriesInOrder();
        if (selectedRow < 0 || selectedRow >= entries.size()) {
            JOptionPane.showMessageDialog(this, "يرجى تحديد صنف من جدول الطلب أولاً.", "تنبيه", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        CartEntry target = entries.get(selectedRow);
        int newQty = target.quantity + delta;
        if (newQty <= 0) {
            cart.remove(target.item.id);
            setStatus("تم حذف الصنف: " + target.item.name);
        } else {
            target.quantity = newQty;
            setStatus("تم تحديث كمية " + target.item.name + " إلى " + newQty);
        }

        refreshCartView();
        if (delta > 0 && selectedRow < cartTable.getRowCount()) {
            cartTable.setRowSelectionInterval(selectedRow, selectedRow);
        }
    }

    private void removeSelectedItem() {
        int selectedRow = cartTable.getSelectedRow();
        List<CartEntry> entries = getCartEntriesInOrder();
        if (selectedRow < 0 || selectedRow >= entries.size()) {
            JOptionPane.showMessageDialog(this, "يرجى تحديد صنف لحذفه.", "تنبيه", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        CartEntry target = entries.get(selectedRow);
        cart.remove(target.item.id);
        refreshCartView();
        setStatus("تمت إزالة: " + target.item.name);
    }

    private void clearCartWithConfirmation() {
        if (cart.isEmpty()) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "هل أنت متأكد من تفريغ جميع الأصناف من الطلب الحالي؟",
                "تأكيد التفريغ",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            cart.clear();
            refreshCartView();
            setStatus("تم تفريغ الطلب الحالي.");
        }
    }

    private void refreshCartView() {
        cartTableModel.setRowCount(0);
        double subtotal = 0.0;

        for (CartEntry entry : cart.values()) {
            double lineTotal = entry.getSubtotal();
            subtotal += lineTotal;
            cartTableModel.addRow(new Object[]{
                    entry.item.name,
                    entry.quantity,
                    moneyFormat.format(entry.item.price),
                    moneyFormat.format(lineTotal)
            });
        }

        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax;

        subtotalLabel.setText(moneyFormat.format(subtotal));
        taxLabel.setText(moneyFormat.format(tax));
        totalLabel.setText(moneyFormat.format(total));
    }

    private void processCheckout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "الطلب فارغ حالياً. أضف صنفاً واحداً على الأقل قبل التأكيد.",
                    "طلب فارغ",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        double subtotal = 0.0;
        StringBuilder receipt = new StringBuilder();
        StringBuilder summary = new StringBuilder();
        String orderMode = (String) orderTypeBox.getSelectedItem();

        receipt.append("=== إيصال طلب المطعم ===\n");
        receipt.append("رقم الطلب: #").append(nextOrderNumber).append("\n");
        receipt.append("النوع: ").append(orderMode).append("\n");
        receipt.append("-----------------------------\n");

        for (CartEntry entry : cart.values()) {
            double lineTotal = entry.getSubtotal();
            subtotal += lineTotal;
            receipt.append(entry.item.name)
                    .append(" x").append(entry.quantity)
                    .append(" = ").append(moneyFormat.format(lineTotal)).append("\n");

            if (summary.length() > 0) {
                summary.append("، ");
            }
            summary.append(entry.item.name).append(" (").append(entry.quantity).append(")");
        }

        double tax = subtotal * TAX_RATE;
        double total = subtotal + tax;

        receipt.append("-----------------------------\n");
        receipt.append("المجموع الفرعي: ").append(moneyFormat.format(subtotal)).append("\n");
        receipt.append("الضريبة (5%): ").append(moneyFormat.format(tax)).append("\n");
        receipt.append("الإجمالي المستحق: ").append(moneyFormat.format(total)).append("\n");

        int choice = JOptionPane.showConfirmDialog(
                this,
                receipt + "\nهل تريد تأكيد الطلب وتسجيله؟",
                "تأكيد الطلب #" + nextOrderNumber,
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            completedOrders.add(new CompletedOrder(nextOrderNumber, orderMode, total, summary.toString()));
            setStatus("تم تأكيد الطلب رقم #" + nextOrderNumber + " بنجاح.");
            nextOrderNumber++;
            cart.clear();
            refreshCartView();
            refreshAdminTables();
        }
    }

    private void refreshAdminTables() {
        menuAdminTableModel.setRowCount(0);
        for (MenuItem item : menuItems) {
            menuAdminTableModel.addRow(new Object[]{
                    item.id,
                    item.name,
                    item.category,
                    moneyFormat.format(item.price),
                    item.description
            });
        }

        ordersHistoryTableModel.setRowCount(0);
        for (CompletedOrder order : completedOrders) {
            ordersHistoryTableModel.addRow(new Object[]{
                    "#" + order.orderNumber,
                    order.tableOrMode,
                    moneyFormat.format(order.total),
                    order.summary
            });
        }
    }

    private void setStatus(String message) {
        statusBannerLabel.setText(message);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new RestaurantSystemHCI().setVisible(true);
        });
    }
}
