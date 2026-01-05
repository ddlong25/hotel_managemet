/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.AccountDAO;
import Model.Employee;
import Model.EmployeeDAO;
import View.AddEmployee;
import View.EmployeeView;
import View.TableModelEmployee;
import View.UpdateEmployee;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author quoct
 */
public class EmployeeController {

    private TableModelEmployee model;
    private EmployeeView view;
    private EmployeeDAO data;
    private UpdateEmployee updateEmployee;
    private AddEmployee addEmployee;
    private AccountDAO accountDAO;

    public EmployeeController(EmployeeView view) {
        this.view = view;
        data = new EmployeeDAO();
        model = new TableModelEmployee();
        accountDAO = new AccountDAO();
        refreshTable();
        view.searchClick(new DocumentListener() {
            @Override
            public void changedUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                filterData();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterData();
            }
        });
        getTableSelectedUpdate();
    }

    public void refreshTable() {
        List<Employee> list = data.getListNhanVien();
        model.setData(list);
        view.setTable(model);
    }

    private void filterData() {
        String searchText = view.getTextChange();
        if (searchText != null && !searchText.isEmpty()) {
            List<Employee> searchList = data.searchEmployee(searchText);
            model.setData(searchList);
            view.setTable(model);

        } else {
            refreshTable();
        }
    }

    public int getMonth() {
        LocalDate currentDate = LocalDate.now();
        return currentDate.getMonthValue();
    }

    public void getTableSelectedUpdate() {
        view.clickInTable(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    view.showPopup(e);
                }
            }
        });
        view.updateItemListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateEmployee = new UpdateEmployee();
                updateEmployee.setOnlyNumberAge(new KeyAdapter() {
                    public void keyTyped(KeyEvent e) {
                        char c = e.getKeyChar();
                        if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                            e.consume();
                        }
                    }
                });
                updateEmployee.setOnlyNumberSalary(new KeyAdapter() {
                    public void keyTyped(KeyEvent e) {
                        char c = e.getKeyChar();
                        if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                            e.consume();
                        }
                    }
                });
                updateEmployee.setOnlyNumberPhone(new KeyAdapter() {
                    public void keyTyped(KeyEvent e) {
                        char c = e.getKeyChar();
                        if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                            e.consume();
                        }
                    }
                });
                showUpdate(updateEmployee);
                Employee employeeGetText = setTableItemSelected();
                // Logic cũ chia lương cho số lần đăng nhập dễ gây lỗi chia cho 0 và sai nghiệp vụ.
                // Giữ nguyên lương gốc để hiển thị.
                employeeGetText.setSalary(employeeGetText.getSalary());

                updateEmployee.setTextUpdate(employeeGetText);
                updateEmployee.clickUpdate(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        Employee employeeUpdateText = updateEmployee.getTextUpdate();
                        if (employeeUpdateText.getAge() == -1 || employeeUpdateText.getSalary() == -1 || employeeUpdateText.getEmployeeID().isEmpty() || employeeUpdateText.getName().isEmpty() || employeeUpdateText.getNumberPhone().isEmpty() || employeeUpdateText.getPosition().isEmpty()) {
                            JOptionPane.showMessageDialog(updateEmployee, "Không được để trống bất kì ô nào", "Thông báo", JOptionPane.WARNING_MESSAGE);
                            return;
                        } else if (employeeUpdateText.getNumberPhone().length() != 10) {
                            JOptionPane.showMessageDialog(updateEmployee, "Số điện thoại phải có 10 số", "Thông báo", JOptionPane.WARNING_MESSAGE);
                            return;
                        } else {
                            data.updateEmployee(employeeUpdateText);
                            refreshTable();
                            JFrame frame = (JFrame) updateEmployee.getRootPane().getParent();
                            frame.dispose();
                            JOptionPane.showMessageDialog(view, "Sửa thông tin nhân viên thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                        }

                    }
                });

            }
        });

        view.deleteItemListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int rowSelected = view.getRowSelected();
                if (rowSelected == -1) {
                    JOptionPane.showMessageDialog(view, "Vui lòng chọn nhân viên cần xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String empID = (String) model.getValueAt(rowSelected, 0);
                int confirm = JOptionPane.showConfirmDialog(view, "Bạn có chắc chắn muốn xóa nhân viên này? Tài khoản liên quan cũng sẽ bị xóa.", "Xác nhận", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    accountDAO.deleteAccount(empID);
                    if (data.deleteEmployee(empID)) {
                        JOptionPane.showMessageDialog(view, "Xóa nhân viên thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                        refreshTable();
                    } else {
                        JOptionPane.showMessageDialog(view, "Không thể xóa nhân viên (có thể do dữ liệu hóa đơn liên quan)", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });
    }

    public void showUpdate(UpdateEmployee updateEmployee) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(290, 500);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Sửa nhân viên");
        jFrame.getContentPane().add(updateEmployee);
        jFrame.setVisible(true);

    }

    public Employee setTableItemSelected() {
        int rowSelected = view.getRowSelected();
        String empID = (String) model.getValueAt(rowSelected, 0);
        String name = (String) model.getValueAt(rowSelected, 1);
        int age = (int) model.getValueAt(rowSelected, 2);
        String gender = (String) model.getValueAt(rowSelected, 3);
        String phone = (String) model.getValueAt(rowSelected, 4);
        String position = (String) model.getValueAt(rowSelected, 5);
        double salary = (double) model.getValueAt(rowSelected, 6);
        Employee employee = new Employee(empID, name, age, gender, phone, position, salary);
        return employee;
    }

    public int getCountLogin() {
        int rowSelected = view.getRowSelected();
        String empID = (String) model.getValueAt(rowSelected, 0);
        return data.getTimeKeeping(empID);
    }
    
    public void setupActions(JFrame parentFrame) {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Thao tác");
        JMenuItem newItem = new JMenuItem("Thêm nhân viên");
        fileMenu.add(newItem);
        menuBar.add(fileMenu);
        parentFrame.setJMenuBar(menuBar);

        newItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAddEmployeeDialog();
            }
        });
    }

    private void showAddEmployeeDialog() {
        addEmployee = new AddEmployee();
        JFrame jFrame = new JFrame("Thêm nhân viên");
        jFrame.setSize(291, 650);
        jFrame.setLocationRelativeTo(null);
        jFrame.getContentPane().add(addEmployee);
        jFrame.setVisible(true);
        jFrame.setResizable(false);

        addEmployee.setOnlyNumberAge(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
        });
        addEmployee.setOnlyNumberSalary(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
        });
        addEmployee.setOnlyNumberPhone(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
        });

        addEmployee.addEmployee(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Employee employee = addEmployee.getTextAll();
                String username = addEmployee.getUsername();
                String password = addEmployee.getPassword();
                if (employee.getAge() == -1 || employee.getSalary() == -1 || employee.getEmployeeID().isEmpty() || employee.getName().isEmpty() || employee.getNumberPhone().isEmpty() || employee.getPosition().isEmpty() || username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(addEmployee, "Không được để trống bất kì ô nào", "Thông báo", JOptionPane.WARNING_MESSAGE);
                } else if (employee.getAge() < 18) {
                    JOptionPane.showMessageDialog(addEmployee, "Nhân viên phải trên 18 tuổi", "Thông báo", JOptionPane.WARNING_MESSAGE);
                } else if (employee.getNumberPhone().length() != 10) {
                    JOptionPane.showMessageDialog(addEmployee, "Số điện thoại chỉ được nhập 10 số", "Thông báo", JOptionPane.WARNING_MESSAGE);
                } else if (data.insertEmployee(employee)) {
                    accountDAO.insertAccount(username, password, employee.getEmployeeID());
                    JOptionPane.showMessageDialog(addEmployee, "Thêm thành công nhân viên " + employee.getName() + " và tài khoản.", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    refreshTable();
                    jFrame.dispose();
                } else {
                    JOptionPane.showMessageDialog(addEmployee, "Đã tồn tại nhân viên với mã " + employee.getEmployeeID(), "Thông báo", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }

}
