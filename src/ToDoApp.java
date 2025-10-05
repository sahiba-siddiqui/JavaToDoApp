import javax.swing.*;
import java.awt.*;
import java.io.*;

        public class ToDoApp {
            private DefaultListModel<String> taskListModel;
            private JList<String> taskList;
            private File file = new File("tasks.txt");

            public ToDoApp() {
                // Frame
                JFrame frame = new JFrame("Enhanced To-Do List");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                frame.setSize(450, 500);
                frame.setLayout(new BorderLayout());

                // Task list
                taskListModel = new DefaultListModel<>();
                taskList = new JList<>(taskListModel);
                taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
                JScrollPane scrollPane = new JScrollPane(taskList);
                frame.add(scrollPane, BorderLayout.CENTER);

                // Load tasks from file
                loadTasks();

                // Input panel
                JTextField taskField = new JTextField(20);
                JButton addButton = new JButton("Add Task");

                JPanel inputPanel = new JPanel();
                inputPanel.add(taskField);
                inputPanel.add(addButton);
                frame.add(inputPanel, BorderLayout.NORTH);

                // Bottom panel with Delete + Toggle
                JButton deleteButton = new JButton("Delete Task");
                JButton toggleButton = new JButton("Toggle Done");

                JPanel bottomPanel = new JPanel();
                bottomPanel.add(deleteButton);
                bottomPanel.add(toggleButton);
                frame.add(bottomPanel, BorderLayout.SOUTH);

                // Add task action
                addButton.addActionListener(e -> {
                    String task = taskField.getText().trim();
                    if (!task.isEmpty()) {
                        taskListModel.addElement(task + "|false"); // false = not done
                        taskField.setText("");
                        saveTasks();
                    }
                });

                // Delete task action
                deleteButton.addActionListener(e -> {
                    int selectedIndex = taskList.getSelectedIndex();
                    if (selectedIndex != -1) {
                        taskListModel.remove(selectedIndex);
                        saveTasks();
                    }
                });

                // Toggle completed action
                toggleButton.addActionListener(e -> {
                    int selectedIndex = taskList.getSelectedIndex();
                    if (selectedIndex != -1) {
                        String item = taskListModel.get(selectedIndex);
                        String[] parts = item.split("\\|");
                        boolean done = Boolean.parseBoolean(parts[1]);
                        parts[1] = String.valueOf(!done); // flip status
                        taskListModel.set(selectedIndex, parts[0] + "|" + parts[1]);
                        saveTasks();
                    }
                });

                // Custom rendering to show [Done] prefix
                taskList.setCellRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list,
                                                                  Object value, int index,
                                                                  boolean isSelected, boolean cellHasFocus) {
                        String[] parts = value.toString().split("\\|");
                        String text = parts[0];
                        boolean done = Boolean.parseBoolean(parts[1]);
                        if (done) text = "[Done] " + text;
                        return super.getListCellRendererComponent(list, text, index, isSelected, cellHasFocus);
                    }
                });

                // Show frame
                frame.setVisible(true);
            }

            private void saveTasks() {
                try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                    for (int i = 0; i < taskListModel.size(); i++) {
                        pw.println(taskListModel.get(i));
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            private void loadTasks() {
                if (!file.exists()) return;
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        taskListModel.addElement(line);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            public static void main(String[] args) {
                SwingUtilities.invokeLater(ToDoApp::new);
            }
        }

