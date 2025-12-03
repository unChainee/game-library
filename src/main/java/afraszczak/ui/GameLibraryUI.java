package afraszczak.ui;

import afraszczak.model.Developer;
import afraszczak.model.Game;
import afraszczak.model.Genre;
import afraszczak.service.GameLibraryService;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class GameLibraryUI extends JFrame {

    private final GameLibraryService service;

    private JTable table;
    private DefaultTableModel tableModel;

    public GameLibraryUI(GameLibraryService service) {
        this.service = service;
        initUI();
    }

    private void initUI() {
        setTitle("Game Library");
        setSize(800, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        String[] columns = {"Title", "Genre", "Developer", "Country", "Release Year", "Rating"};
        tableModel = new DefaultTableModel(columns, 0) {
            //blokada edycji komórek
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); //tylko jeden zaznaczony wiersz na raz
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setAutoCreateRowSorter(true); //potrzebny do sortowania i filtrów
        table.getTableHeader().setReorderingAllowed(false); //blokada przestawiania kolumn

        DefaultTableModel model = (DefaultTableModel) table.getModel();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        JPanel menu = new JPanel(new GridLayout(1, 2));

        JButton addGame = new JButton("Add game");
        JButton removeGame = new JButton("Remove selected game");

        menu.add(addGame);
        menu.add(removeGame);
        add(menu, BorderLayout.SOUTH);

        addGame.addActionListener(e -> showAddGameDialog());
        removeGame.addActionListener(e -> removeSelectedGame());

        JPanel filterPanel = new JPanel(new GridLayout(1, table.getColumnCount(), 1, 0));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 15));
        JTextField[] filterFields = new JTextField[table.getColumnCount()];

        DefaultComboBoxModel<Genre> genreModel = new DefaultComboBoxModel<>();
        genreModel.addElement(null); // pusta opcja – "All"
        for (Genre g : Genre.values()) {
            genreModel.addElement(g);
        }

        JComboBox<Genre> genreCombo = new JComboBox<>(genreModel);

        for (int i = 0; i < table.getColumnCount(); i++) {
            if (i == 1) {
                for (Genre g : Genre.values()) {
                    genreCombo.addItem(g);
                }
                filterPanel.add(genreCombo);

                genreCombo.addActionListener(e -> updateFilter(genreCombo, sorter));
            } else {
                JTextField field = new JTextField();
                filterFields[i] = field;
                filterPanel.add(field);

                field.getDocument().addDocumentListener(new DocumentListener() {
                    public void insertUpdate(DocumentEvent e) { updateFilter(filterFields, sorter); }
                    public void removeUpdate(DocumentEvent e) { updateFilter(filterFields, sorter); }
                    public void changedUpdate(DocumentEvent e) { updateFilter(filterFields, sorter); }
                });
            }
        }

        add(filterPanel, BorderLayout.NORTH);

        display(service.getAllGames());

        setVisible(true);
    }

    //wersja dla pól tekstowych
    private void updateFilter(JTextField[] filterFields, TableRowSorter<DefaultTableModel> sorter) {
        if (sorter == null) return;

        RowFilter<DefaultTableModel, Object> rf = new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ?> entry) {
                for (int j = 0; j < filterFields.length; j++) {
                    if (filterFields[j] != null) {
                        String text = filterFields[j].getText().trim().toLowerCase();
                        if (!text.isEmpty()) {
                            Object value = entry.getValue(j);
                            if (value == null || !value.toString().toLowerCase().contains(text)) {
                                return false;
                            }
                        }
                    }
                }
                return true;
            }
        };

        sorter.setRowFilter(rf);
    }

    //wersja dla combobox
    private void updateFilter(JComboBox<Genre> genreCombo, TableRowSorter<DefaultTableModel> sorter) {
        if (sorter == null) return;

        RowFilter<DefaultTableModel, Object> rf = new RowFilter<>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ?> entry) {
                if (genreCombo != null && genreCombo.getSelectedItem() != null) {
                    Genre selected = (Genre) genreCombo.getSelectedItem();
                    Object value = entry.getValue(1);
                    return value != null && value.toString().equals(selected.name());
                }
                return true;
            }
        };

        sorter.setRowFilter(rf);
    }

    private void display(List<Game> games) {
        tableModel.setRowCount(0); // czyszczenie tabeli
        for (Game g : games) {
            Object[] row = {
                    g.getTitle(),
                    g.getGenre(),
                    g.getDeveloper().getName(),
                    g.getDeveloper().getCountry(),
                    g.getReleaseYear(),
                    g.getRating()
            };
            tableModel.addRow(row);
        }
    }

    private void showAddGameDialog() {
        JTextField title = new JTextField();
        JTextField year = new JTextField();
        JTextField rating = new JTextField();

        JComboBox<Genre> genreBox = new JComboBox<>(Genre.values());
        JTextField devName = new JTextField();
        JTextField devCountry = new JTextField();

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Title:"));
        panel.add(title);
        panel.add(new JLabel("Genre:"));
        panel.add(genreBox);
        panel.add(new JLabel("Year:"));
        panel.add(year);
        panel.add(new JLabel("Rating (0-10):"));
        panel.add(rating);
        panel.add(new JLabel("Developer name:"));
        panel.add(devName);
        panel.add(new JLabel("Developer country:"));
        panel.add(devCountry);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Add new game", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Developer dev = new Developer(devName.getText(), devCountry.getText());
                Game game = new Game(title.getText(), (Genre) genreBox.getSelectedItem(), dev,
                        Integer.parseInt(year.getText()), Double.parseDouble(rating.getText()));
                service.addGame(game);
                JOptionPane.showMessageDialog(this, "Game added!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeSelectedGame() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "No game selected.", "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String title = table.getValueAt(selectedRow, 0).toString();

        Game toRemove = service.getAllGames().stream().filter(g -> g.getTitle().equals(title))
                .findFirst().orElse(null);

        if (toRemove != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to remove \"" + title + "\"?",
                    "Confirm removal",
                    JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                service.removeGame(toRemove);
                JOptionPane.showMessageDialog(this, "Game removed!");
                display(service.getAllGames());
            }
        }
    }
}