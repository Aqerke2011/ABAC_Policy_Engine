package kz.abac.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import kz.abac.certificate.CertificateResult;
import kz.abac.certificate.CertificateService;
import kz.abac.engine.DefaultPolicyEngine;
import kz.abac.loader.PolicyLoader;
import kz.abac.model.AccessRequest;
import kz.abac.model.Rule;

/** Swing interface for the demonstration certificate issuing service. */
public final class CertificateWindow {
    private CertificateWindow() {}

    public static void launch() {
        SwingUtilities.invokeLater(() -> new CertificateWindow().show());
    }

    private void show() {
        JFrame frame = new JFrame("Госуслуги — выдача справок (демо ABAC)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(660, 500));
        frame.setLayout(new BorderLayout(10, 10));

        JTextField name = new JTextField("Иванов Иван Иванович");
        JComboBox<String> role = new JComboBox<>(new String[]{"employee", "admin", "guest"});
        JComboBox<String> device = new JComboBox<>(new String[]{"corporate", "personal"});
        JComboBox<String> location = new JComboBox<>(new String[]{"office", "public"});
        JTextField time = new JTextField(LocalTime.now().withSecond(0).withNano(0).toString());
        JComboBox<String> certificateType = new JComboBox<>(new String[]{
                "Справка с места работы", "Справка о доходах", "Справка о регистрации"});
        JTextArea result = new JTextArea();
        result.setEditable(false);
        result.setLineWrap(true);
        result.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Параметры обращения"));
        addRow(form, 0, "ФИО заявителя", name);
        addRow(form, 1, "Роль сотрудника", role);
        addRow(form, 2, "Устройство", device);
        addRow(form, 3, "Местоположение", location);
        addRow(form, 4, "Время HH:mm", time);
        addRow(form, 5, "Тип справки", certificateType);

        JButton issue = new JButton("Проверить доступ и выдать справку");
        issue.addActionListener(event -> {
            try {
                List<Rule> rules = loadBundledRules();
                var engine = new DefaultPolicyEngine(rules);
                var request = new AccessRequest(AccessRequest.fields(
                        String.valueOf(role.getSelectedItem()),
                        String.valueOf(device.getSelectedItem()),
                        String.valueOf(location.getSelectedItem()),
                        time.getText().trim(), "certificate", "issue"));
                var service = new CertificateService(engine);
                CertificateResult certificate = service.issue(request, name.getText().trim(),
                        String.valueOf(certificateType.getSelectedItem()));
                result.setText(format(certificate));
            } catch (Exception exception) {
                result.setText("Ошибка политики: " + exception.getMessage());
            }
        });

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setBorder(BorderFactory.createTitledBorder("Результат"));
        bottom.add(issue, BorderLayout.NORTH);
        bottom.add(new JScrollPane(result), BorderLayout.CENTER);
        frame.add(form, BorderLayout.NORTH);
        frame.add(bottom, BorderLayout.CENTER);
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }

    private static List<Rule> loadBundledRules() throws Exception {
        try (var input = CertificateWindow.class.getResourceAsStream("/policies.json")) {
            if (input == null) throw new IllegalStateException("Missing policies.json");
            return new PolicyLoader().parse(new String(input.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static String format(CertificateResult certificate) {
        StringBuilder text = new StringBuilder();
        text.append("Решение ABAC: ").append(certificate.decision().effect()).append('\n');
        text.append("Причина: ").append(certificate.decision().reason()).append('\n');
        text.append("Правила: ").append(certificate.decision().matchedRules()).append('\n');
        text.append(certificate.message());
        if (certificate.issued()) {
            text.append("\n\nНомер справки: ").append(certificate.certificateNumber());
            text.append("\nЗаявитель: ").append(certificate.applicantName());
            text.append("\nТип: ").append(certificate.certificateType());
            text.append("\n\nЭто учебная демонстрация, не официальный документ.");
        }
        return text.toString();
    }

    private static void addRow(JPanel panel, int row, String label, java.awt.Component field) {
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = row;
        left.anchor = GridBagConstraints.WEST;
        left.insets = new Insets(5, 5, 5, 10);
        panel.add(new JLabel(label), left);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = row;
        right.weightx = 1;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(5, 5, 5, 5);
        panel.add(field, right);
    }
}
