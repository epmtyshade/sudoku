import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JFrame;
import javax.swing.JDesktopPane;
import javax.swing.JButton;
import java.awt.Rectangle;
import javax.swing.JLabel;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.Font;

public class FrameMessage extends JFrame {
	private static final long serialVersionUID = 1L; // Уникальный идентификатор для сериализации
	private JPanel jContentPane = null; // Главная панель содержимого
	private JDesktopPane jDesktopPane = null; // Панель для размещения компонентов
	private JButton jButton = null; // Кнопка OK для закрытия окна
	private JLabel jLabel = null; // Метка для отображения текста сообщения

	// Конструктор - создает окно сообщения о результате решения
	public FrameMessage(boolean b) {
		super();
		initialize(); // Инициализация интерфейса
		// Если решение не найдено, меняем текст сообщения
		if (!b)
			jLabel.setText("Solution not found!");
	}

	// Инициализация компонентов окна
	private void initialize() {
		this.setSize(232, 175); // Установка размеров окна
		Font font = new Font("Verdana", Font.PLAIN, 11); // Шрифт для текста
		this.setMaximumSize(new Dimension(232, 175)); // Максимальный размер
		this.setMinimumSize(new Dimension(232, 175)); // Минимальный размер
		this.setContentPane(getJContentPane()); // Установка главной панели
		this.setTitle("Message"); // Заголовок окна
		this.setFont(font); // Установка шрифта
		this.setDefaultCloseOperation(DISPOSE_ON_CLOSE); // Закрытие только этого окна
		this.setResizable(false); // Запрет изменения размеров
	}

	// Создание главной панели содержимого
	private JPanel getJContentPane() {
		if (jContentPane == null) {
			jContentPane = new JPanel(); // Создаем панель
			jContentPane.setLayout(new BorderLayout()); // Устанавливаем BorderLayout
			jContentPane.add(getJDesktopPane(), BorderLayout.CENTER); // Добавляем центральную панель
		}
		return jContentPane;
	}

	// Создание панели с компонентами (метка и кнопка)
	private JDesktopPane getJDesktopPane() {
		if (jDesktopPane == null) {
			jLabel = new JLabel(); // Создаем метку для текста
			jLabel.setBounds(new Rectangle(36, 36, 158, 16)); // Позиция и размер
			jLabel.setText("Sudoku solved!"); // Текст по умолчанию - решение найдено
			jDesktopPane = new JDesktopPane(); // Создаем панель
			jDesktopPane.add(getJButton(), null); // Добавляем кнопку OK
			jDesktopPane.add(jLabel, null); // Добавляем метку с текстом
		}
		return jDesktopPane;
	}

	// Создание кнопки OK
	private JButton getJButton() {
		if (jButton == null) {
			jButton = new JButton(); // Создаем кнопку
			jButton.setBounds(new Rectangle(35, 66, 144, 45)); // Позиция и размер
			jButton.setText("OK"); // Текст на кнопке
			// Обработчик клика - закрываем окно
			jButton.addMouseListener(new MouseAdapter() {
				@Override
				public void mouseClicked(MouseEvent arg0) {
					dispose(); // Закрываем это окно
				}
			});
		}
		return jButton;
	}
}