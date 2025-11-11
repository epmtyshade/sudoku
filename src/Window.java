import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.JFrame;
import javax.swing.JMenuBar;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import java.awt.Color;
import javax.swing.*;
import java.io.*;
import java.util.*;

public class Window extends JFrame {
    private static final long serialVersionUID = 1L; // Уникальный идентификатор для сериализации
    private JMenuBar jJMenuBar = null; // Главная строка меню
    private JMenu gameMenu = null; // Меню "Игра"
    private JMenu levelMenu = null; // Меню "Уровень"
    private JMenu statsMenu = null; // Меню "Статистика"
    private JMenu helpMenu = null; // Меню "Помощь"
    private MyPanel myPanel = null; // Панель с игровым полем
    
    private static Map<String, GameStats> statistics = new HashMap<>(); // Статистика по уровням
    private static final String STATS_FILE = "bin/sudoku_stats.dat"; // Файл статистики в папке bin

    // Главный метод - точка входа в программу
    public static void main(String[] args) {
        loadStatistics(); // Загружаем статистику при запуске
        SwingUtilities.invokeLater(() -> { // Запускаем в потоке EDT
            Window window = new Window(); // Создаем главное окно
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Закрытие программы
            window.setVisible(true); // Делаем окно видимым
        });
    }

    // Конструктор главного окна
    public Window() {
        super();
        initialize(); // Инициализация интерфейса
    }

    // Инициализация компонентов окна
    private void initialize() {
        this.setSize(550, 600); // Размер окна
        this.setMaximumSize(new Dimension(550, 600)); // Максимальный размер
        this.setJMenuBar(getJJMenuBar()); // Устанавливаем строку меню
        this.setTitle("Sudoku - Easy"); // Заголовок окна
        
        // Создаем главную панель с рамкой
        JPanel cp = new JPanel(new BorderLayout());
        cp.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 5, 5, 5), // Внутренние отступы
                BorderFactory.createLineBorder(new Color(0, 100, 0)))); // Темно-зеленая рамка
        myPanel = new MyPanel("Easy", statistics); // Создаем панель игры
        myPanel.setBackground(Color.white); // Белый фон
        cp.add(myPanel, BorderLayout.CENTER); // Добавляем в центр
        setContentPane(cp); // Устанавливаем как главную панель
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // Закрытие программы
        setLocationRelativeTo(null); // Центрирование окна
    }

    // Создание строки меню
    private JMenuBar getJJMenuBar() {
        if (jJMenuBar == null) {
            jJMenuBar = new JMenuBar(); // Создаем строку меню
            jJMenuBar.add(getGameMenu()); // Добавляем меню "Игра"
            jJMenuBar.add(getLevelMenu()); // Добавляем меню "Уровень"
            jJMenuBar.add(getStatsMenu()); // Добавляем меню "Статистика"
            jJMenuBar.add(getHelpMenu()); // Добавляем меню "Помощь"
        }
        return jJMenuBar;
    }

    // Создание меню "Игра"
    private JMenu getGameMenu() {
        if (gameMenu == null) {
            gameMenu = new JMenu("Game"); // Создаем меню
            
            // Пункт "Новая игра"
            JMenuItem newGame = new JMenuItem("New");
            newGame.addActionListener(e -> {
                myPanel.NewSudoku(); // Создаем новую игру
                repaint(); // Перерисовываем
            });
            
            // Пункт "Решить"
            JMenuItem solve = new JMenuItem("Solve");
            solve.addActionListener(e -> {
                boolean solved = myPanel.InSolved(); // Пытаемся решить судоку
                FrameMessage form2 = new FrameMessage(solved); // Показываем результат
                form2.setTitle("Message!");
                form2.setLocationRelativeTo(this);
                form2.setVisible(true);
                if (solved) {
                    myPanel.stopTimer(); // Останавливаем таймер
                    updateStatistics(myPanel.getLevel(), myPanel.getTime(), myPanel.getScore()); // Обновляем статистику
                }
            });
            
            // Пункт "Очистить"
            JMenuItem clear = new JMenuItem("Clear");
            clear.addActionListener(e -> {
                myPanel.ClearField(); // Очищаем поле
                repaint(); // Перерисовываем
            });
            
            // Пункт "Сохранить игру"
            JMenuItem save = new JMenuItem("Save Game");
            save.addActionListener(e -> {
                if (myPanel.saveGame()) { // Сохраняем игру
                    JOptionPane.showMessageDialog(this, "Game saved successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save game!");
                }
            });
            
            // Пункт "Загрузить игру"
            JMenuItem load = new JMenuItem("Load Game");
            load.addActionListener(e -> {
                if (myPanel.loadGame()) { // Загружаем игру
                    setTitle("Sudoku - " + myPanel.getLevel()); // Обновляем заголовок
                    repaint(); // Перерисовываем
                    JOptionPane.showMessageDialog(this, "Game loaded successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to load game!");
                }
            });
            
            // Пункт "Выход"
            JMenuItem exit = new JMenuItem("Exit");
            exit.addActionListener(e -> System.exit(0)); // Выход из программы
            
            // Добавляем пункты в меню
            gameMenu.add(newGame);
            gameMenu.add(solve);
            gameMenu.add(clear);
            gameMenu.addSeparator(); // Разделитель
            gameMenu.add(save);
            gameMenu.add(load);
            gameMenu.addSeparator(); // Разделитель
            gameMenu.add(exit);
        }
        return gameMenu;
    }

    // Создание меню "Уровень"
    private JMenu getLevelMenu() {
        if (levelMenu == null) {
            levelMenu = new JMenu("Level"); // Создаем меню
            
            String[] levels = {"Easy", "Medium", "Hard", "Expert"}; // Доступные уровни
            for (String level : levels) {
                JMenuItem item = new JMenuItem(level); // Создаем пункт для каждого уровня
                item.addActionListener(e -> changeLevel(level)); // Обработчик смены уровня
                levelMenu.add(item); // Добавляем в меню
            }
        }
        return levelMenu;
    }

    // Создание меню "Статистика"
    private JMenu getStatsMenu() {
        if (statsMenu == null) {
            statsMenu = new JMenu("Statistics"); // Создаем меню
            
            // Пункт "Просмотр статистики"
            JMenuItem viewStats = new JMenuItem("View Statistics");
            viewStats.addActionListener(e -> showStatistics()); // Показываем статистику
            
            // Пункт "Сброс статистики"
            JMenuItem resetStats = new JMenuItem("Reset Statistics");
            resetStats.addActionListener(e -> resetStatistics()); // Сбрасываем статистику
            
            statsMenu.add(viewStats);
            statsMenu.add(resetStats);
        }
        return statsMenu;
    }

    // Создание меню "Помощь"
    private JMenu getHelpMenu() {
        if (helpMenu == null) {
            helpMenu = new JMenu("Help"); // Создаем меню
            
            // Пункт "Правила"
            JMenuItem rulesItem = new JMenuItem("Rules");
            rulesItem.addActionListener(e -> showRules()); // Показываем правила
            
            helpMenu.add(rulesItem);
        }
        return helpMenu;
    }

    // Показ окна с правилами
    private void showRules() {
        RulesMessage rulesMessage = new RulesMessage(); // Создаем окно правил
        rulesMessage.setLocationRelativeTo(this); // Центрируем относительно главного окна
        rulesMessage.setVisible(true); // Показываем окно
    }

    // Смена уровня сложности
    private void changeLevel(String level) {
        myPanel.stopTimer(); // Останавливаем текущий таймер
        myPanel = new MyPanel(level, statistics); // Создаем новую панель с выбранным уровнем
        myPanel.setBackground(Color.white);
        getContentPane().removeAll(); // Удаляем старую панель
        getContentPane().add(myPanel, BorderLayout.CENTER); // Добавляем новую панель
        setTitle("Sudoku - " + level); // Обновляем заголовок
        revalidate(); // Перевалидируем
        repaint(); // Перерисовываем
    }

    // Показ статистики в диалоговом окне
    private void showStatistics() {
        StringBuilder statsText = new StringBuilder();
        statsText.append("=== Game Statistics ===\n\n"); // Заголовок
        
        String[] levels = {"Easy", "Medium", "Hard", "Expert"}; // Все уровни
        for (String level : levels) {
            GameStats stats = statistics.getOrDefault(level, new GameStats()); // Получаем статистику
            statsText.append(level).append(":\n");
            statsText.append("  Games Played: ").append(stats.gamesPlayed).append("\n"); // Сыграно игр
            statsText.append("  Best Time: ").append(stats.bestTime == Integer.MAX_VALUE ? "N/A" : formatTime(stats.bestTime)).append("\n"); // Лучшее время
            statsText.append("  Best Score: ").append(stats.bestScore).append("\n"); // Лучший счет
            statsText.append("  Average Time: ").append(stats.gamesPlayed == 0 ? "N/A" : String.format("%.1f sec", stats.getAverageTime())).append("\n\n"); // Среднее время
        }
        
        JOptionPane.showMessageDialog(this, statsText.toString(), "Statistics", JOptionPane.INFORMATION_MESSAGE); // Показываем диалог
    }

    // Сброс статистики
    private void resetStatistics() {
        int result = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to reset all statistics?", // Подтверждение
            "Reset Statistics", 
            JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            statistics.clear(); // Очищаем статистику
            saveStatistics(); // Сохраняем изменения
            JOptionPane.showMessageDialog(this, "Statistics reset successfully!"); // Сообщение
        }
    }

    // Обновление статистики после завершения игры
    private void updateStatistics(String level, int time, int score) {
        GameStats stats = statistics.getOrDefault(level, new GameStats()); // Получаем статистику
        stats.gamesPlayed++; // Увеличиваем счетчик игр
        stats.bestTime = Math.min(stats.bestTime, time); // Обновляем лучшее время
        stats.bestScore = Math.max(stats.bestScore, score); // Обновляем лучший счет
        stats.totalTime += time; // Добавляем к общему времени
        statistics.put(level, stats); // Сохраняем обратно
        saveStatistics(); // Сохраняем в файл
    }

    // Форматирование времени в мм:сс
    private String formatTime(int seconds) {
        int minutes = seconds / 60; // Минуты
        int secs = seconds % 60; // Секунды
        return String.format("%02d:%02d", minutes, secs); // Форматируем с ведущими нулями
    }

    // Сохранение статистики в файл
    private static void saveStatistics() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(STATS_FILE))) {
            new File("bin").mkdirs(); // Создаем папку bin если её нет
            oos.writeObject(statistics); // Записываем объект статистики
        } catch (IOException e) {
            System.err.println("Error saving statistics: " + e.getMessage()); // Ошибка сохранения
        }
    }

    // Загрузка статистики из файла
    @SuppressWarnings("unchecked")
    private static void loadStatistics() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(STATS_FILE))) {
            statistics = (Map<String, GameStats>) ois.readObject(); // Читаем объект статистики
        } catch (IOException | ClassNotFoundException e) {
            statistics = new HashMap<>(); // Если файла нет, создаем пустую статистику
        }
    }

    // Внутренний класс для хранения статистики
    static class GameStats implements Serializable {
        private static final long serialVersionUID = 1L;
        int gamesPlayed = 0; // Количество сыгранных игр
        int bestTime = Integer.MAX_VALUE; // Лучшее время (минимальное)
        int bestScore = 0; // Лучший счет (максимальный)
        int totalTime = 0; // Общее время всех игр

        // Расчет среднего времени
        public double getAverageTime() {
            return gamesPlayed > 0 ? (double) totalTime / gamesPlayed : 0; // Избегаем деления на ноль
        }
    }
}