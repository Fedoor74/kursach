import javax.swing.*;
import java.awt.*;

public class CaesarApp extends JFrame {
    private JTextArea inputArea;
    private JTextArea outputArea;
    private JTextField keyField;
    private JComboBox<String> languageBox;
    private JLabel statusLabel;

    public CaesarApp() {
        setTitle("Шифратор Цезаря");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        // Верхняя панель: ввод исходного текста
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Исходный текст"));
        inputArea = new JTextArea(5, 40);
        inputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        inputArea.setLineWrap(true);
        inputArea.setWrapStyleWord(true);
        topPanel.add(new JScrollPane(inputArea), BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Центральная панель: управление
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.add(new JLabel("Ключ:"));
        keyField = new JTextField("3", 5);
        controlPanel.add(keyField);

        controlPanel.add(new JLabel("Язык:"));
        languageBox = new JComboBox<>(new String[]{"Английский", "Русский"});
        controlPanel.add(languageBox);

        JButton encryptButton = new JButton("Зашифровать");
        JButton decryptButton = new JButton("Расшифровать");
        JButton clearButton = new JButton("Очистить");

        controlPanel.add(encryptButton);
        controlPanel.add(decryptButton);
        controlPanel.add(clearButton);

        add(controlPanel, BorderLayout.CENTER);

        // ↓↓↓ ВАЖНО: Панель результатов теперь в CENTER, а не в SOUTH ↓↓↓
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Зашифрованный / Расшифрованный текст"));
        outputArea = new JTextArea(5, 40);
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);
        outputArea.setBackground(new Color(245, 245, 245));
        resultPanel.add(new JScrollPane(outputArea), BorderLayout.CENTER);

        // Добавляем панель результатов в отдельную область
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(inputArea),
                resultPanel);
        splitPane.setResizeWeight(0.5); // Равное распределение пространства

        // Убираем старые компоненты и добавляем новую компоновку
        getContentPane().removeAll();
        add(splitPane, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.NORTH); // Панель управления теперь сверху

        // Строка состояния
        statusLabel = new JLabel("Готово");
        statusLabel.setBorder(BorderFactory.createLoweredBevelBorder());
        add(statusLabel, BorderLayout.SOUTH);

        // Обработчики
        encryptButton.addActionListener(e -> processText(true));
        decryptButton.addActionListener(e -> processText(false));
        clearButton.addActionListener(e -> {
            inputArea.setText("");
            outputArea.setText("");
            keyField.setText("3");
            statusLabel.setText("Поля очищены");
        });

        setSize(600, 500);
        setLocationRelativeTo(null);
    }

    private void processText(boolean encrypt) {
        String input = inputArea.getText();
        if (input.trim().isEmpty()) {
            statusLabel.setText("Ошибка: введите текст для обработки");
            outputArea.setText("");
            return;
        }

        int key;
        try {
            key = Integer.parseInt(keyField.getText().trim());
        } catch (NumberFormatException ex) {
            statusLabel.setText("Ошибка: ключ должен быть целым числом");
            outputArea.setText("");
            return;
        }

        boolean isCyrillic = languageBox.getSelectedItem().equals("Русский");

        // Проверка языка
        boolean hasCyrillic = input.chars().anyMatch(c -> (c >= 'А' && c <= 'я') || c == 'Ё' || c == 'ё');
        boolean hasLatin = input.chars().anyMatch(c -> (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z'));

        if (!isCyrillic && hasCyrillic) {
            statusLabel.setText("Предупреждение: выбран английский язык, но введён русский текст");
        } else if (isCyrillic && hasLatin) {
            statusLabel.setText("Предупреждение: выбран русский язык, но введён английский текст");
        }

        CaesarCipher.EncryptionResult result = encrypt
                ? CaesarCipher.encryptWithInfo(input, key, isCyrillic)
                : CaesarCipher.encryptWithInfo(input, -key, isCyrillic);

        if (result.text == null) {
            outputArea.setText("");
            statusLabel.setText("Ошибка: внутренняя ошибка при шифровании");
        } else if (result.text.isEmpty()) {
            outputArea.setText("");
            statusLabel.setText("Результат пустой");
        } else {
            outputArea.setText(result.text);
            if (result.wasModified) {
                statusLabel.setText("Операция выполнена успешно");
            } else {
                statusLabel.setText("Текст не был изменён (нет символов для шифрования)");
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new CaesarApp().setVisible(true);
        });
    }
}