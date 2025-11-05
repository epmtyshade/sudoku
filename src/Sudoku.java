import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Arrays;
import java.io.Serializable;

@SuppressWarnings("unchecked")
public class Sudoku implements Serializable {
    private static final long serialVersionUID = 1L; // Уникальный идентификатор для сериализации
    static final int N = 9; // Размер поля 9x9
    static final int CELLS = N * N; // Всего ячеек
    static Random rnd = new Random(); // Генератор случайных чисел
    List<Cell>[] numbers = (List<Cell>[]) new ArrayList[N]; // Массив ячеек судоку
    private Boolean flag = false; // Флаг для алгоритма решения
    private int cells; // Количество заполненных ячеек
    int pr = 0; // Счетчик попыток

    // Перечисление состояний ячейки
    public enum State { 
        In,        // Исходная цифра (неизменяемая)
        Unknown,   // Неизвестное состояние
        Solved,    // Решенная ячейка
        Used,      // Использованная в алгоритме
        Moved      // Измененная ячейка
    }

    // Внутренний класс ячейки судоку
    class Cell implements Serializable {
        private static final long serialVersionUID = 1L;
        public State state; // Состояние ячейки
        int Value; // Текущее значение (0 - пустая)
        List<Integer> ContainerValue; // Возможные значения

        public Cell() {
            Value = 0; // Пустая ячейка
            ContainerValue = new ArrayList<>(); // Список возможных значений
            state = State.Unknown; // Состояние по умолчанию
        }
    }

    // Конструктор - создает пустое поле судоку
    public Sudoku() {
        flag = false;
        for (int i = 0; i < N; i++) {
            numbers[i] = new ArrayList<>(); // Инициализируем каждую строку
            for (int j = 1; j <= N; j++) {
                Cell c = new Cell(); // Создаем ячейку
                if (i == 0) {
                    c.Value = j; // Первая строка заполняется числами 1-9
                } else {
                    c.Value = 0; // Остальные строки пустые
                }
                numbers[i].add(c); // Добавляем ячейку в строку
            }
        }
        cells = 0; // Изначально все ячейки пустые
        Collections.shuffle(numbers[0]); // Перемешиваем первую строку для случайности
    }

    // Конструктор копирования
    Sudoku(Sudoku prototype) {
        this.pr = prototype.pr;
        this.flag = prototype.flag;
        this.cells = prototype.cells;
        this.numbers = prototype.numbers.clone(); // Копируем массив ячеек
    }

    // Проверка строки на наличие значения
    private boolean checkLine(int line, int value) {
        for (int i = 0; i < N; i++) {
            if (numbers[line].get(i).Value == value) return false; // Значение уже есть
        }
        return true;
    }

    // Проверка столбца на наличие значения
    private boolean checkColumn(int column, int value) {
        for (int i = 0; i < N; i++) {
            if (numbers[i].get(column).Value == value) return false; // Значение уже есть
        }
        return true;
    }

    // Проверка блока 3x3 на наличие значения
    private boolean checkBlock(int line, int column, int value) {
        int startRow = line - (line % 3); // Начальная строка блока
        int startCol = column - (column % 3); // Начальный столбец блока
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (numbers[startRow + i].get(startCol + j).Value == value) return false; // Значение уже есть
            }
        }
        return true;
    }

    // Проверка хода - можно ли поставить значение в ячейку
    public boolean checkMove(int l, int c, int r) {
        // Проверяем строку, столбец и блок
        return checkLine(l, r) && checkColumn(c, r) && checkBlock(l, c, r);
    }

    // Обнуление строки
    public void setNumbersZero(int line) {
        for (int i = 0; i < N; i++) {
            numbers[line].get(i).Value = 0; // Обнуляем все ячейки строки
        }
    }

    // Обновление поля - оставляет только исходные цифры
    public Sudoku refreshField() {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (numbers[i].get(j).state != State.In) { // Если не исходная цифра
                    numbers[i].get(j).state = State.Unknown; // Сбрасываем состояние
                    numbers[i].get(j).Value = 0; // Обнуляем значение
                }
            }
        }
        goContainerValue(); // Пересчитываем возможные значения
        return this;
    }

    // Обновление состояния ячеек
    public void refreshCell() {
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (numbers[i].get(j).state != State.In) { // Если не исходная цифра
                    numbers[i].get(j).state = State.Unknown; // Сбрасываем состояние
                }
            }
        }
    }

    // Генерация нового судоку
    public void generateSudoku(int revealedCells) {
        boolean move = false; // Флаг допустимого хода
        int r = 0, count = 0, count2 = 0;

        // Заполнение поля случайными значениями
        for (int line = 1; line < N; line++) {
            for (int column = 0; column < N; column++) {
                while (!move) {
                    r = rnd.nextInt(9) + 1; // Случайное число от 1 до 9
                    move = checkMove(line, column, r); // Проверяем можно ли поставить
                    count++;
                    if (count > 100) { // Если слишком много попыток
                        setNumbersZero(line); // Обнуляем строку
                        column = 0; // Начинаем столбец заново
                        count2++;
                        if (count2 > 100) { // Если слишком много перезапусков
                            if (line != 0) {
                                line--; // Возвращаемся к предыдущей строке
                                column = 0;
                                setNumbersZero(line); // Обнуляем предыдущую строку
                            } else {
                                Collections.shuffle(numbers[0]); // Перемешиваем первую строку
                            }
                        }
                    }
                }
                count = 0;
                if (move) {
                    Cell c = new Cell(); // Создаем новую ячейку
                    c.Value = r; // Устанавливаем значение
                    numbers[line].set(column, c); // Заменяем ячейку в поле
                    move = false;
                }
            }
        }

        // Открытие части ячеек как исходных
        int k = revealedCells; // Количество открытых ячеек
        int r1 = 0, r2 = 0;
        cells = 0;
        while (cells != k) {
            r1 = rnd.nextInt(8) + 1; // Случайная строка
            r2 = rnd.nextInt(8) + 1; // Случайный столбец
            if (numbers[r1].get(r2).state != State.In) { // Если ячейка еще не открыта
                cells++;
                numbers[r1].get(r2).state = State.In; // Помечаем как исходную
            }
        }

        // Обнуляем неисходные ячейки
        for (int line = 0; line < N; line++) {
            for (int column = 0; column < N; column++) {
                if (numbers[line].get(column).state != State.In) {
                    numbers[line].get(column).Value = 0; // Обнуляем значение
                }
            }
        }
    }

    // Расчет возможных значений для всех ячеек
    public void goContainerValue() {
        int val = 0;
        cells = 0;
        for (int i = 0; i < N; i++) {
            List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9); // Все возможные значения
            for (int j = 0; j < N; j++) {
                if (numbers[i].get(j).state == State.In || numbers[i].get(j).state == State.Solved)
                    cells++; // Увеличиваем счетчик заполненных ячеек
                else {
                    numbers[i].get(j).ContainerValue.clear(); // Очищаем список возможных значений
                    for (int q = 0; q < list.size(); q++) {
                        if (checkMove(i, j, list.get(q))) { // Если значение допустимо
                            val = list.get(q);
                            numbers[i].get(j).ContainerValue.add(val); // Добавляем в возможные
                        }
                    }
                    if (numbers[i].get(j).state != State.Moved && numbers[i].get(j).state != State.Used)
                        numbers[i].get(j).state = State.Unknown; // Устанавливаем состояние
                }
            }
        }
    }

    // Удаление дубликатов из списка (поиск уникальных значений)
    public int removeDuplicate(ArrayList<Integer> list) {
        try {
            Collections.sort(list); // Сортируем список
            ArrayList<Integer> result = new ArrayList<>(); // Список для уникальных значений
            int count = 0;
            for (int i = 0; i < list.size(); i++) {
                count = 0;
                for (int j = 0; j < list.size(); j++)
                    if (list.get(i).equals(list.get(j))) // Считаем количество вхождений
                        count++;
                if (count == 1) // Если значение уникальное
                    result.add(list.get(i)); // Добавляем в результат
            }

            if (result.size() == 1)
                return result.get(0); // Возвращаем уникальное значение
            else return -1; // Уникальное значение не найдено
        } catch (Exception e) {
        }
        return -1;
    }

    // Решение судоку
    public Sudoku Solve() {
        CountCells(); // Подсчитываем заполненные ячейки
        int oldCells;
        do {
            oldCells = cells;
            if (getSingleValue() > 0) { // Если найдены ячейки с единственным значением
                goContainerValue(); // Обновляем возможные значения
            } else if (getUniqueValue() > 0) { // Если найдены уникальные значения
                goContainerValue(); // Обновляем возможные значения
            }
        } while (cells != oldCells); // Пока есть прогресс
        if (cells == CELLS) // Если все ячейки заполнены
            return this;

        // Поиск ячейки с минимальным количеством возможных значений
        int minContainer = 10, row = -1, col = -1;
        ArrayList<Integer> lis = new ArrayList<>();
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                if (minContainer >= numbers[i].get(j).ContainerValue.size() && numbers[i].get(j).state != State.Used && numbers[i].get(j).state != State.In) {
                    minContainer = numbers[i].get(j).ContainerValue.size(); // Обновляем минимум
                }
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                if (minContainer == numbers[i].get(j).ContainerValue.size() && numbers[i].get(j).state != State.Used && numbers[i].get(j).state != State.In) {
                    row = i;
                    col = j;
                    lis.add(i); // Сохраняем координаты кандидатов
                    lis.add(j);
                }
        if (row == -1) // Если подходящая ячейка не найдена
            refreshCell(); // Обновляем состояния
        else {
            int k = rnd.nextInt(lis.size()); // Случайный выбор из кандидатов
            if (k % 2 == 0) {
                row = lis.get(k);
                col = lis.get(k + 1);
            } else {
                row = lis.get(k - 1);
                col = lis.get(k);
            }
            lis.clear();
            int q = -1;
            // Поиск следующего возможного значения
            for (int i = 0; i < numbers[row].get(col).ContainerValue.size(); i++)
                if (numbers[row].get(col).ContainerValue.size() > 0 && numbers[row].get(col).Value < numbers[row].get(col).ContainerValue.get(i)) {
                    q = i;
                    break;
                }
            if (q == -1) {
                numbers[row].get(col).state = State.Used; // Помечаем ячейку как использованную
            } else {
                numbers[row].get(col).Value = numbers[row].get(col).ContainerValue.get(q); // Устанавливаем значение
                numbers[row].get(col).state = State.Moved; // Помечаем как измененную
            }
            Sudoku candidate = new Sudoku(this); // Создаем кандидата для рекурсивного решения
            if ((candidate = candidate.Solve()) != null) { // Рекурсивно решаем
                return candidate;
            } else {
                refreshCell(); // Обновляем состояния если решение не найдено
                goContainerValue(); // Обновляем возможные значения
            }
        }
        return null; // Решение не найдено
    }

    // Поиск ячеек с единственным возможным значением
    public int getSingleValue() {
        int val = -1;
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                if (numbers[i].get(j).Value == 0 && numbers[i].get(j).ContainerValue.size() == 1) { // Если одно возможное значение
                    val = numbers[i].get(j).ContainerValue.get(0); // Получаем значение
                    numbers[i].get(j).Value = val; // Устанавливаем значение
                    if (flag == false)
                        numbers[i].get(j).state = State.Solved; // Помечаем как решенную
                    else
                        numbers[i].get(j).state = State.Used; // Помечаем как использованную
                    cells++; // Увеличиваем счетчик заполненных ячеек
                    return val;
                }
            }
        }
        return val; // Не найдено
    }

    // Поиск уникальных значений в строках и столбцах
    public int getUniqueValue() {
        int remD = -1;
        try {
            ArrayList<Integer> list = new ArrayList<>();
            // Поиск в строках
            for (int i = 0; i < N; i++) {
                for (int j = 0; j < N; j++) {
                    if (numbers[i].get(j).state == State.Unknown) // Если ячейка не решена
                        list.addAll(numbers[i].get(j).ContainerValue); // Добавляем возможные значения
                }
                remD = removeDuplicate(list); // Ищем уникальное значение
                list.clear();
                if (remD != -1) // Если найдено уникальное значение
                    for (int j = 0; j < N; j++) {
                        for (int y = 0; y < N; y++) {
                            if (numbers[i].get(j).ContainerValue.get(y) == remD) { // Если ячейка содержит это значение
                                numbers[i].get(j).Value = remD; // Устанавливаем значение
                                if (flag == false)
                                    numbers[i].get(j).state = State.Solved; // Помечаем как решенную
                                else
                                    numbers[i].get(j).state = State.Used; // Помечаем как использованную
                                cells++; // Увеличиваем счетчик заполненных ячеек
                                return remD;
                            }
                        }
                    }
            }
            // Поиск в столбцах
            for (int j = 0; j < N; j++) {
                for (int i = 0; i < N; i++) {
                    if (numbers[i].get(j).state == State.Unknown) // Если ячейка не решена
                        list.addAll(numbers[i].get(j).ContainerValue); // Добавляем возможные значения
                }
                remD = removeDuplicate(list); // Ищем уникальное значение
                list.clear();
                if (remD != -1) // Если найдено уникальное значение
                    for (int i = 0; i < N; i++) {
                        for (int y = 0; y < N; y++) {
                            if (numbers[i].get(j).ContainerValue.get(y) == remD) { // Если ячейка содержит это значение
                                numbers[i].get(j).Value = remD; // Устанавливаем значение
                                if (flag == false)
                                    numbers[i].get(j).state = State.Solved; // Помечаем как решенную
                                else
                                    numbers[i].get(j).state = State.Used; // Помечаем как использованную
                                cells++; // Увеличиваем счетчик заполненных ячеек
                                return remD;
                            }
                        }
                    }
            }
        } catch (Exception e) {
        }
        return remD; // Не найдено
    }

    // Проверка корректности заполнения поля
    public Boolean CellsWell() {
        cells = 0;
        int v;
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < N; j++) {
                v = numbers[i].get(j).Value; // Сохраняем значение
                numbers[i].get(j).Value = 0; // Временно обнуляем
                if (checkMove(i, j, v) == true) { // Проверяем можно ли поставить значение
                    cells++; // Увеличиваем счетчик корректных ячеек
                    numbers[i].get(j).Value = v; // Восстанавливаем значение
                }
            }
        }
        if (cells == CELLS) // Если все ячейки корректны
            return true;
        else return false;
    }

    // Подсчет заполненных ячеек
    public void CountCells() {
        cells = 0;
        for (int i = 0; i < N; i++)
            for (int j = 0; j < N; j++)
                if (numbers[i].get(j).Value != 0) // Если ячейка не пустая
                    cells++; // Увеличиваем счетчик
    }
}