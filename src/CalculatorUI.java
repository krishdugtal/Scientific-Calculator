import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

/**
 * Swing-based UI for the Calculator engine.
 */
public class CalculatorUI extends JFrame {
    private final JTextField display = new JTextField();
    private final JTextArea historyArea = new JTextArea();

    public CalculatorUI() {
        super("Scientific Calculator");
        initUI();
        setSize(420, 600);
        setMinimumSize(new Dimension(360, 520));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void initUI() {
        setLayout(new BorderLayout(8,8));
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(8,8,0,8));

        display.setFont(new Font(Font.MONOSPACED, Font.BOLD, 24));
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setBackground(Color.WHITE);
        display.setPreferredSize(new Dimension(0, 60));

        historyArea.setEditable(false);
        historyArea.setBackground(new Color(250,250,250));
        historyArea.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        historyArea.setRows(4);

        top.add(display, BorderLayout.NORTH);
        top.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        JPanel buttons = buildButtonsPanel();
        add(buttons, BorderLayout.CENTER);

        // Key bindings
        setupKeyBindings();
    }

    private JPanel buildButtonsPanel() {
        String[][] layout = new String[][]{
            {"sin","cos","tan","(",")","clr"},
            {"7","8","9","/","^","sqrt"},
            {"4","5","6","*","%","log"},
            {"1","2","3","-","pi","ln"},
            {"0",".","+/-","+","e","ans"},
            {"hist","=","del","abs","exp","exit"}
        };

        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(8,8,8,8));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1; c.weighty = 1;

        for (int r=0; r<layout.length; r++) {
            for (int col=0; col<layout[r].length; col++) {
                String key = layout[r][col];
                JButton btn = new JButton(key);
                btn.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
                btn.setFocusPainted(false);
                btn.addActionListener(e -> onButton(key));
                c.gridx = col; c.gridy = r;
                p.add(btn, c);
            }
        }
        return p;
    }

    private String lastAns = "";

    private void onButton(String key) {
        switch (key) {
            case "clr": display.setText(""); break;
            case "del": { String t = display.getText(); if (!t.isEmpty()) display.setText(t.substring(0, t.length()-1)); break; }
            case "=": evaluateDisplay(); break;
            case "ans": display.setText(display.getText() + lastAns); break;
            case "pi": display.setText(display.getText() + "pi"); break;
            case "e": display.setText(display.getText() + "e"); break;
            case "(+/-)": toggleSign(); break;
            case "+/-": toggleSign(); break;
            case "hist": toggleHistory(); break;
            case "exit": System.exit(0); break;
            case "sqrt": display.setText(display.getText() + "sqrt("); break;
            case "log": display.setText(display.getText() + "log("); break;
            case "ln": display.setText(display.getText() + "ln("); break;
            case "sin": case "cos": case "tan": case "abs": case "exp":
            case "acos": case "asin": case "atan": display.setText(display.getText() + key + "("); break;
            default: display.setText(display.getText() + key); break;
        }
    }

    private void toggleSign() {
        String s = display.getText();
        if (s.isEmpty()) return;
        try {
            double v = Double.parseDouble(s);
            v = -v;
            display.setText(Double.toString(v));
        } catch (Exception ex) {
            // try to add unary minus
            display.setText("(" + s + ")*-1");
        }
    }

    private void toggleHistory() {
        historyArea.setVisible(!historyArea.isVisible());
        validate();
    }

    private void evaluateDisplay() {
        String expr = display.getText();
        if (expr.trim().isEmpty()) return;
        try {
            double res = Calculator.evaluate(expr);
            lastAns = Double.toString(res);
            historyArea.append(expr + " = " + lastAns + "\n");
            display.setText(lastAns);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Evaluation error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setupKeyBindings() {
        KeyAdapter ka = new KeyAdapter() {
            @Override public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (c == '\n' || c == '=') evaluateDisplay();
                else if (c == '\b') {
                    String t = display.getText(); if (!t.isEmpty()) display.setText(t.substring(0,t.length()-1));
                } else if (c == 'c') { display.setText(""); }
                else if ((Character.isDigit(c) || "+-*/().%^".indexOf(c) >= 0 || c=='.')) display.setText(display.getText() + c);
            }
        };
        addKeyListener(ka);
        // ensure focusable
        setFocusable(true);
        requestFocusInWindow();
    }

    public static void showUI() {
        SwingUtilities.invokeLater(() -> {
            CalculatorUI ui = new CalculatorUI();
            ui.setVisible(true);
        });
    }
}
