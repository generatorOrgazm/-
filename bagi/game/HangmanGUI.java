package bagi.game;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import bagi.prefixtree.PrefixTree;

public class HangmanGUI extends JFrame {
    private final PrefixTree trie;
    private String secretWord;
    private char[] display;
    private int attemptsLeft;
    private Set<Character> guessed;

    private final JLabel wordLabel = new JLabel();
    private final JLabel attemptsLabel = new JLabel();
    private final JTextField inputField = new JTextField(2);
    private final JTextArea messageArea = new JTextArea(8, 25);
    private final JTextField newWordField = new JTextField(10);
    private final JTextField deleteWordField = new JTextField(10);

    private final JButton guessButton = new JButton("Угадать");
    private final JButton newGameButton = new JButton("Начать игру");
    private final JButton addWordButton = new JButton("Добавить слово");

    public HangmanGUI() {
        super("🎮 Виселица с Trie");
        trie = new PrefixTree();

        String[] words = {};
        for (String w : words) trie.insert(w);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 580);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 240, 255));

        Font wordFont = new Font("Segoe UI", Font.BOLD, 28);
        wordLabel.setFont(wordFont);
        wordLabel.setHorizontalAlignment(SwingConstants.CENTER);

        attemptsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        attemptsLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.setOpaque(false);
        topPanel.add(wordLabel);
        topPanel.add(attemptsLabel);
        add(topPanel, BorderLayout.NORTH);

        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(messageArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Сообщения"));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomMainPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        bottomMainPanel.setOpaque(false);

        JPanel gamePanel = new JPanel();
        gamePanel.setOpaque(false);
        guessButton.setBackground(new Color(102, 204, 255));
        newGameButton.setBackground(new Color(153, 255, 153));
        gamePanel.add(new JLabel("Введите букву или цифру:"));
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        inputField.setColumns(2);
        gamePanel.add(inputField);
        gamePanel.add(guessButton);
        gamePanel.add(newGameButton);

        JPanel addPanel = new JPanel();
        addPanel.setOpaque(false);
        addPanel.setBorder(BorderFactory.createTitledBorder("Добавление нового слова"));
        addWordButton.setBackground(new Color(255, 204, 102));
        addPanel.add(new JLabel("Новое слово:"));
        addPanel.add(newWordField);
        addPanel.add(addWordButton);

        bottomMainPanel.add(gamePanel);
        bottomMainPanel.add(addPanel);
        add(bottomMainPanel, BorderLayout.SOUTH);

        guessButton.addActionListener(e -> guessLetter());
        newGameButton.addActionListener(e -> startNewGame());
        addWordButton.addActionListener(e -> addNewWord());


        wordLabel.setText("Нажмите 'Начать игру' чтобы сыграть 🎮");
        attemptsLabel.setText("");
        guessButton.setEnabled(false);
        inputField.setEnabled(false);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void startNewGame() {
        List<String> allWords = trie.getWordsWithPrefix("");
        if (allWords.isEmpty()) {
            JOptionPane.showMessageDialog(this, "В словаре нет слов! Добавьте хотя бы одно.");
            return;
        }

        secretWord = allWords.get(new Random().nextInt(allWords.size()));
        display = new char[secretWord.length()];
        Arrays.fill(display, '_');
        attemptsLeft = 6;
        guessed = new HashSet<>();

        guessButton.setEnabled(true);
        inputField.setEnabled(true);

        updateLabels();
        messageArea.setText("✨ Новая игра началась! Угадайте слово.\n");
    }

    private void guessLetter() {
        String text = inputField.getText().toLowerCase().trim();
        inputField.setText("");

        if (text.isEmpty() || text.length() != 1) {
            messageArea.append("Введите только одну букву или цифру!\n");
            return;
        }

        char letter = text.charAt(0);
        if (guessed.contains(letter)) {
            messageArea.append("Вы уже вводили эту букву!\n");
            return;
        }

        guessed.add(letter);

        if (secretWord.indexOf(letter) >= 0) {
            for (int i = 0; i < secretWord.length(); i++) {
                if (secretWord.charAt(i) == letter) display[i] = letter;
            }
            messageArea.append("✅ Есть такая буква!\n");
        } else {
            attemptsLeft--;
            messageArea.append("❌ Нет такой буквы.\n");
        }

        updateLabels();
        checkGameOver();
    }

    private void addNewWord() {
        String newWord = newWordField.getText().toLowerCase().trim();
        if (newWord.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите слово!");
            return;
        }

        if (!newWord.matches("[a-zа-я0-9]+")) {
            JOptionPane.showMessageDialog(this, "Слово может содержать только буквы и цифры.");
            return;
        }

        trie.insert(newWord);
        newWordField.setText("");
        messageArea.append("📚 Слово \"" + newWord + "\" добавлено в словарь!\n");
    }



    private void updateLabels() {
        wordLabel.setText("Слово:  " + String.valueOf(display).replace("", " ").trim());
        attemptsLabel.setText("Осталось попыток: " + attemptsLeft);
    }

    private void checkGameOver() {
        if (!new String(display).contains("_")) {
            messageArea.append("\n🎉 Вы угадали слово: " + secretWord + "\n");
            guessButton.setEnabled(false);
            inputField.setEnabled(false);
        } else if (attemptsLeft == 0) {
            messageArea.append("\n💀 Вы проиграли. Слово было: " + secretWord + "\n");
            guessButton.setEnabled(false);
            inputField.setEnabled(false);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(HangmanGUI::new);
    }
}
