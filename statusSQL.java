import javax.swing.*;
import java.awt.*;
import java.io.*;

public class statusSQL extends JFrame {
    private JLabel statusLabel;
    private JTextArea logArea;

    public statusSQL() {
        setTitle("Control PostgreSQL");
        setSize(400, 250);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel de botones
        JPanel buttonPanel = new JPanel();
        JButton startButton = new JButton("Prender");
        JButton stopButton = new JButton("Apagar");
        JButton refreshButton = new JButton("Refrescar estado");
        buttonPanel.add(startButton);
        buttonPanel.add(stopButton);
        buttonPanel.add(refreshButton);

        // Etiqueta de estado
        statusLabel = new JLabel("Estado: verificando...");
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Area de log
        logArea = new JTextArea(8, 30);
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);

        add(statusLabel, BorderLayout.NORTH);
        add(buttonPanel, BorderLayout.CENTER);
        add(scrollPane, BorderLayout.SOUTH);

        // Acciones de los botones
        startButton.addActionListener(e -> ejecutarComando("net start postgresql-x64-13", "Prender"));
        stopButton.addActionListener(e -> ejecutarComando("net stop postgresql-x64-13", "Apagar"));
        refreshButton.addActionListener(e -> verificarEstado());

        // Verificar estado al iniciar
        verificarEstado();
    }

    private void ejecutarComando(String comando, String accion) {
        try {
            Process proceso = Runtime.getRuntime().exec(comando);
            proceso.waitFor();
            verificarEstado();
            logArea.append("Acción: " + accion + " ejecutada.\n");
        } catch (Exception ex) {
            statusLabel.setText("Error al ejecutar comando");
            logArea.append("Error: " + ex.getMessage() + "\n");
        }
    }

    private void verificarEstado() {
        try {
            Process proceso = Runtime.getRuntime().exec("sc query postgresql-x64-13");
            BufferedReader reader = new BufferedReader(new InputStreamReader(proceso.getInputStream()));
            String line;
            boolean running = false;
            while ((line = reader.readLine()) != null) {
                if (line.contains("RUNNING")) {
                    running = true;
                    break;
                }
            }
            statusLabel.setText("Estado: " + (running ? "ENCENDIDO" : "APAGADO"));
            logArea.append("Estado verificado: " + (running ? "ENCENDIDO" : "APAGADO") + "\n");
        } catch (Exception ex) {
            statusLabel.setText("Error al verificar estado");
            logArea.append("Error al verificar estado: " + ex.getMessage() + "\n");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new statusSQL().setVisible(true));
    }
}
