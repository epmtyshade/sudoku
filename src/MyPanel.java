import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

public class MyPanel extends JPanel {
    private int hx = -1; // X-координата выделенной ячейки
    private int hy = -1; // Y-координата выделенной ячейки
    static final int lw = 9; // Ширина игрового поля в клетках
    static final int lh = 9; // Высота игрового поля в клетках
    boolean flag = false; // Флаг для отладки
    private Sudoku n = new Sudoku(); // Объект логики судоку
    
    private String currentLevel; // Текущий уровень сложности
    private Map<String, Window.GameStats> statistics; // Статистика игры
    private Timer gameTimer; // Таймер для отсчета времени
    private int elapsedTime = 0; // Прошедшее время в секундах
    private int score = 1000; // Текущий счет игрока
    private int mistakes = 0; // Количество ошибок
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("mm:ss"); // Формат времени
    private static final String SAVE_FILE = "bin/sudoku_save.dat"; // Файл сохранения в папке bin

    // Конструктор - инициализирует игровую панель
    public MyPanel(String level, Map<String, Window.GameStats> stats) {
        this.currentLevel = level; // Устанавливаем уровень сложности
        this.statistics = stats; // Сохраняем ссылку на статистику
        addMouseListener(new MouseHandler()); // Обработчик кликов мыши
        addMouseMotionListener(new MouseMotionHandler()); // Обработчик движения мыши
        initializeGame(); // Инициализация новой игры
        startTimer(); // Запуск таймера
    }

    // Инициализация новой игры
    private void initializeGame() {
        int difficulty; // Количество открытых ячеек
        switch (currentLevel) {
            case "Easy": difficulty = 45; break;    // Легкий - 45 открытых ячеек
            case "Medium": difficulty = 35; break;  // Средний - 35 открытых ячеек
            case "Hard": difficulty = 25; break;    // Сложный - 25 открытых ячеек
            case "Expert": difficulty = 20; break;  // Эксперт - 20 открытых ячеек
            default: difficulty = 35; // По умолчанию средний
        }
        n.generateSudoku(difficulty); // Генерация судоку
        n.goContainerValue(); // Расчет возможных значений
        elapsedTime = 0; // Сброс времени
        score = 1000; // Начальный счет
        mistakes = 0; // Сброс ошибок
    }

    // Запуск игрового таймера
    private void startTimer() {
        // Таймер обновляется каждую секунду
        gameTimer = new Timer(1000, e -> {
            elapsedTime++; // Увеличиваем время
            // Пересчитываем счет: начальный - время - штраф за ошибки
            score = Math.max(100, 1000 - elapsedTime - mistakes * 50);
            repaint(); // Перерисовываем для обновления времени
        });
        gameTimer.start(); // Запускаем таймер
    }

    // Остановка таймера
    public void stopTimer() {
        if (gameTimer != null) {
            gameTimer.stop(); // Останавливаем таймер
        }
    }

    // Очистка игрового поля (оставляет только начальные цифры)
    public void ClearField() {
        n.refreshField(); // Обновляем поле
        n.pr = 0; // Сбрасываем счетчик попыток
        mistakes = 0; // Сбрасываем ошибки
        score = 1000 - elapsedTime; // Пересчитываем счет
        repaint(); // Перерисовываем
    }

    // Автоматическое решение судоку
    public boolean InSolved() {
        // Пытаемся решить судоку
        do {
            n.refreshField(); // Обновляем поле
            n.pr++; // Увеличиваем счетчик попыток
            // Если найдено решение и оно корректно - выходим
            if (n.Solve() != null && n.CellsWell()) break;
            if (n.pr >= 200) break; // Прерываем если слишком много попыток
        } while (!n.CellsWell());
        
        if (n.pr >= 200) {
            System.out.println("No solution found: " + n.pr); // Решение не найдено
            return false;
        } else {
            System.out.println("Attempts: " + n.pr); // Количество попыток
            System.out.println("Validation: " + n.CellsWell()); // Проверка корректности
            n.goContainerValue(); // Обновляем возможные значения
            return true;
        }
    }

    // Создание новой игры
    public void NewSudoku() {
        stopTimer(); // Останавливаем таймер
        n = new Sudoku(); // Создаем новый объект судоку
        initializeGame(); // Инициализируем игру
        startTimer(); // Запускаем таймер
        repaint(); // Перерисовываем
    }

    // Сохранение игры в файл
    public boolean saveGame() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SAVE_FILE))) {
            new File("bin").mkdirs(); // Создаем папку bin если её нет
            GameSave save = new GameSave(n, currentLevel, elapsedTime, score, mistakes);
            oos.writeObject(save); // Записываем объект в файл
            return true;
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage()); // Ошибка сохранения
            return false;
        }
    }

    // Загрузка игры из файла
    public boolean loadGame() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(SAVE_FILE))) {
            GameSave save = (GameSave) ois.readObject(); // Читаем объект сохранения
            this.n = save.sudoku; // Восстанавливаем судоку
            this.currentLevel = save.level; // Восстанавливаем уровень
            this.elapsedTime = save.elapsedTime; // Восстанавливаем время
            this.score = save.score; // Восстанавливаем счет
            this.mistakes = save.mistakes; // Восстанавливаем ошибки
            stopTimer(); // Останавливаем текущий таймер
            startTimer(); // Запускаем новый таймер
            repaint(); // Перерисовываем
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading game: " + e.getMessage()); // Ошибка загрузки
            return false;
        }
    }

    // Отрисовка игрового поля и информации
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Вызов родительского метода
        
        // Отрисовка информационной панели сверху
        g.setColor(Color.BLACK);
        g.setFont(new Font("Verdana", Font.BOLD, 14));
        String timeText = "Time: " + timeFormat.format(new Date(elapsedTime * 1000));
        String scoreText = "Score: " + score;
        String levelText = "Level: " + currentLevel;
        String mistakesText = "Mistakes: " + mistakes;
        
        g.drawString(timeText, 20, 25);
        g.drawString(scoreText, 150, 25);
        g.drawString(levelText, 280, 25);
        g.drawString(mistakesText, 400, 25);

        // Выбор размера шрифта для цифр
        Font font = new Font("Verdana", Font.PLAIN, 25);
        if (getWidth() < 400 || getHeight() < 450)
            font = new Font("Verdana", Font.PLAIN, 18);
        
        // Расчет размеров клеток
        double dx = (double) (getWidth() - 40) / lw;
        double dy = (double) (getHeight() - 60) / lh;
        double startY = 50;

        // Отрисовка тонких линий сетки
        g.setColor(Color.darkGray);
        for (int i = 0; i <= lw; i++) {
            g.drawLine((int) (dx * i) + 20, (int) startY, (int) (dx * i) + 20, (int) (startY + dy * lh));
        }
        for (int i = 0; i <= lh; i++) {
            g.drawLine(20, (int) (startY + dy * i), (int) (20 + dx * lw), (int) (startY + dy * i));
        }

        // Отрисовка жирных линий для блоков 3x3
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(0, 100, 0)); // Темно-зеленый цвет
        BasicStroke pen1 = new BasicStroke(3); // Толстая линия
        g2.setStroke(pen1);

        for (int i = 0; i <= 3; i++) {
            g.drawLine((int) (dx * i * 3) + 20, (int) startY, (int) (dx * i * 3) + 20, (int) (startY + dy * lh));
        }
        for (int i = 0; i <= 3; i++) {
            g.drawLine(20, (int) (startY + dy * i * 3), (int) (20 + dx * lw), (int) (startY + dy * i * 3));
        }

        // Отрисовка цифр на поле
        g2.setFont(font);
        for (int i = 0; i < Sudoku.N; i++) {
            for (int j = 0; j < Sudoku.N; j++) {
                if (n.numbers[i].get(j).Value != 0) { // Если ячейка не пустая
                    if (n.numbers[i].get(j).state == Sudoku.State.In) {
                        g2.setColor(new Color(0, 0, 139)); // Темно-синий для исходных цифр
                    } else {
                        g2.setColor(Color.BLACK); // Черный для введенных цифр
                    }
                    g2.drawString(Integer.toString(n.numbers[i].get(j).Value), 
                                 (int) (dx * j + dx/3) + 20, (int) (startY + dy * (i + 0.7)));
                }
            }
        }
        
        // Отрисовка выделения текущей ячейки
        if (hx >= 0 && hy >= 0) {
            g.setColor(new Color(173, 216, 230)); // Светло-голубой цвет выделения
            g.drawRect((int) (hx * dx) + 21, (int) (startY + hy * dy) + 1, (int) dx - 1, (int) dy - 1);
        }
    }

    // Геттеры для получения информации об игре
    public String getLevel() { return currentLevel; }
    public int getTime() { return elapsedTime; }
    public int getScore() { return score; }

    // Обработчик движения мыши для выделения ячеек
    private class MouseMotionHandler extends MouseMotionAdapter {
        @Override
        public void mouseMoved(MouseEvent e) {
            double dx = (double) (getWidth() - 40) / lw;
            double dy = (double) (getHeight() - 60) / lh;
            int startY = 50;
            
            if (e.getY() > startY) {
                // Вычисляем координаты ячейки под курсором
                int nx = (int)((e.getX() - 20) / dx);
                int ny = (int)((e.getY() - startY) / dy);
                if (nx >= 0 && nx < lw && ny >= 0 && ny < lh) {
                    if (nx != hx || ny != hy) { // Если координаты изменились
                        hx = nx; // Обновляем X
                        hy = ny; // Обновляем Y
                        repaint(); // Перерисовываем для нового выделения
                    }
                    return;
                }
            }
            hx = -1; // Сбрасываем выделение если мышь вне поля
            hy = -1;
            repaint(); // Перерисовываем
        }
    }

    // Обработчик кликов мыши для ввода цифр
    private class MouseHandler extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent event) {
            if (hx != -1 && hy != -1) { // Если ячейка выделена
                if (n.numbers[hy].get(hx).state != Sudoku.State.In) { // Если это не исходная цифра
                    if (n.numbers[hy].get(hx).ContainerValue.size() != 0) { // Если есть возможные значения
                        int q = -1;
                        // Ищем следующее возможное значение
                        for (int i = 0; i < n.numbers[hy].get(hx).ContainerValue.size(); i++) {
                            if (n.numbers[hy].get(hx).Value < n.numbers[hy].get(hx).ContainerValue.get(i)) {
                                q = i;
                                break;
                            }
                        }
                        if (q == -1) {
                            n.numbers[hy].get(hx).Value = 0; // Сбрасываем значение
                        } else {
                            int oldValue = n.numbers[hy].get(hx).Value;
                            n.numbers[hy].get(hx).Value = n.numbers[hy].get(hx).ContainerValue.get(q); // Новое значение
                            
                            // Проверяем корректность хода
                            if (oldValue != 0 && !n.checkMove(hy, hx, n.numbers[hy].get(hx).Value)) {
                                mistakes++; // Увеличиваем ошибки
                                score -= 50; // Штрафуем счет
                            }
                        }
                    } else {
                        n.numbers[hy].get(hx).Value = 0; // Сбрасываем значение
                    }
                    n.goContainerValue(); // Обновляем возможные значения
                    
                    // Проверяем, решена ли головоломка
                    if (n.CellsWell()) {
                        stopTimer(); // Останавливаем таймер
                        FrameMessage form2 = new FrameMessage(true); // Сообщение о победе
                        form2.setTitle("Congratulations!");
                        form2.setLocationRelativeTo(MyPanel.this);
                        form2.setVisible(true);
                        
                        // Обновляем статистику
                        if (statistics != null) {
                            Window.GameStats stats = statistics.getOrDefault(currentLevel, new Window.GameStats());
                            stats.gamesPlayed++; // Увеличиваем счетчик игр
                            stats.bestTime = Math.min(stats.bestTime, elapsedTime); // Лучшее время
                            stats.bestScore = Math.max(stats.bestScore, score); // Лучший счет
                            stats.totalTime += elapsedTime; // Общее время
                            statistics.put(currentLevel, stats); // Сохраняем статистику
                            
                            // Сохраняем статистику в файл
                            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("bin/sudoku_stats.dat"))) {
                                oos.writeObject(statistics);
                            } catch (IOException e) {
                                System.err.println("Error saving statistics: " + e.getMessage());
                            }
                        }
                    }
                }
            }
            repaint(); // Перерисовываем после изменения
        }
    }

    // Внутренний класс для сохранения состояния игры
    private static class GameSave implements Serializable {
        private static final long serialVersionUID = 1L;
        Sudoku sudoku; // Состояние судоку
        String level; // Уровень сложности
        int elapsedTime; // Прошедшее время
        int score; // Текущий счет
        int mistakes; // Количество ошибок

        GameSave(Sudoku sudoku, String level, int elapsedTime, int score, int mistakes) {
            this.sudoku = sudoku;
            this.level = level;
            this.elapsedTime = elapsedTime;
            this.score = score;
            this.mistakes = mistakes;
        }
    }
}