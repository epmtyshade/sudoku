import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JPanel;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import javax.swing.SwingConstants;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Dimension;

public class RulesMessage extends JFrame {
    private static final long serialVersionUID = 1L; // Уникальный идентификатор для сериализации
    private JPanel jContentPane = null; // Главная панель содержимого
    private JLabel jLabel = null; // Метка для отображения изображений
    private JButton nextButton = null; // Кнопка для перехода вперед
    private JButton backButton = null; // Кнопка для возврата назад
    private JPanel buttonPanel = null; // Панель для кнопок управления
    private ImageIcon[] images = new ImageIcon[5]; // Массив изображений правил
    private int currentIndex = 0; // Индекс текущего изображения

    // Конструктор - создает окно с правилами
    public RulesMessage() {
        super();
        initialize(); // Инициализация интерфейса
    }

    // Инициализация компонентов окна
    private void initialize() {
        this.setSize(550, 600); // Размер окна
        this.setMinimumSize(new Dimension(550, 600)); // Минимальный размер
        Font font = new Font("Verdana", Font.PLAIN, 12); // Шрифт
        this.setContentPane(getJContentPane()); // Установка главной панели
        this.setTitle("Rules"); // Заголовок окна
        this.setFont(font); // Установка шрифта
        this.setResizable(false); // Запрет изменения размеров
        
        loadImages(); // Загрузка изображений из корневой папки
        showCurrentImage(); // Отображение первого изображения
    }

    // Загрузка изображений с правилами
    private void loadImages() {
        try {
            // Загружаем изображения из корневой папки проекта
            images[0] = new ImageIcon("1.gif"); // Первое изображение
            images[1] = new ImageIcon("2.gif"); // Второе изображение
            images[2] = new ImageIcon("3.gif"); // Третье изображение
            images[3] = new ImageIcon("4.gif"); // Четвертое изображение
            images[4] = new ImageIcon("5.gif"); // Пятое изображение
        } catch (Exception e) {
            System.err.println("Error loading images: " + e.getMessage()); // Ошибка загрузки
        }
    }

    // Отображение текущего изображения
    private void showCurrentImage() {
        if (images[currentIndex] != null) { // Если изображение загружено
            jLabel.setIcon(images[currentIndex]); // Устанавливаем изображение
            jLabel.setText(""); // Очищаем текст
        } else {
            jLabel.setIcon(null); // Убираем изображение
            jLabel.setText("Image " + (currentIndex + 1) + " not found"); // Сообщение об ошибке
        }
        jLabel.revalidate(); // Перерасчет layout
        jLabel.repaint(); // Перерисовка
    }

    // Создание главной панели содержимого
    private JPanel getJContentPane() {
        if (jContentPane == null) {
            jContentPane = new JPanel(); // Создаем панель
            jContentPane.setLayout(new BorderLayout()); // BorderLayout для компоновки
            jContentPane.setBackground(Color.WHITE); // Белый фон
            jContentPane.add(getJLabel(), BorderLayout.CENTER); // Метка в центре
            jContentPane.add(getButtonPanel(), BorderLayout.SOUTH); // Кнопки внизу
        }
        return jContentPane;
    }

    // Создание метки для изображений
    private JLabel getJLabel() {
        if (jLabel == null) {
            jLabel = new JLabel("", SwingConstants.CENTER); // Метка с выравниванием по центру
            jLabel.setPreferredSize(new Dimension(500, 470)); // Размер метки
            jLabel.setBackground(Color.WHITE); // Белый фон
            jLabel.setOpaque(true); // Делаем фон видимым
        }
        return jLabel;
    }

    // Создание панели с кнопками управления
    private JPanel getButtonPanel() {
        if (buttonPanel == null) {
            buttonPanel = new JPanel(); // Панель для кнопок
            buttonPanel.setPreferredSize(new Dimension(500, 50)); // Размер панели
            buttonPanel.setBackground(Color.WHITE); // Белый фон
            buttonPanel.add(getBackButton()); // Добавляем кнопку "Назад"
            buttonPanel.add(getNextButton()); // Добавляем кнопку "Вперед"
        }
        return buttonPanel;
    }

    // Создание кнопки "Вперед"
    private JButton getNextButton() {
        if (nextButton == null) {
            nextButton = new JButton(); // Создаем кнопку
            nextButton.setPreferredSize(new Dimension(80, 30)); // Размер кнопки
            nextButton.setText("Next"); // Текст на кнопке
            // Обработчик нажатия - переход к следующему изображению
            nextButton.addActionListener(e -> {
                if (currentIndex < images.length - 1) { // Если есть следующее изображение
                    currentIndex++; // Увеличиваем индекс
                    showCurrentImage(); // Показываем новое изображение
                }
            });
        }
        return nextButton;
    }

    // Создание кнопки "Назад"
    private JButton getBackButton() {
        if (backButton == null) {
            backButton = new JButton(); // Создаем кнопку
            backButton.setPreferredSize(new Dimension(80, 30)); // Размер кнопки
            backButton.setText("Back"); // Текст на кнопке
            // Обработчик нажатия - возврат к предыдущему изображению
            backButton.addActionListener(e -> {
                if (currentIndex > 0) { // Если есть предыдущее изображение
                    currentIndex--; // Уменьшаем индекс
                    showCurrentImage(); // Показываем предыдущее изображение
                }
            });
        }
        return backButton;
    }
}