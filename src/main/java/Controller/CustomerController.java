/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.BookingDao;
import Model.Customer;
import Model.CustomerDao;
import View.CustomerView;
import View.TableModelCustomer;
import View.ThemKhachHang;
import View.UpdateKhachHang;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author quoct
 */
public class CustomerController {

    private CustomerView customerView;
    private CustomerDao dataCustomer;
    private BookingDao bookingDao;
    private TableModelCustomer model;
    private ThemKhachHang themKhachHang;
    private UpdateKhachHang updateKhachHang;

    public CustomerController(CustomerView customerView) {
        this.customerView = customerView;
        dataCustomer = new CustomerDao();
        bookingDao = new BookingDao();
        model = new TableModelCustomer();
        setTable();
        searchTextChange();
    }

    public void setTable() {
        List<Customer> list = dataCustomer.getAllCustomersWithUniquePhoneNumbers();
        model.setData(list);
        customerView.setTable(model);
    }
     public void setTableBookingInHotel() {
        List<Customer> list = dataCustomer.getAllCustomerBookingInRealTime();
        model.setData(list);
        customerView.setTable(model);
    }

    public void searchTextChange() {
        customerView.getClickInTextFieldChange(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                handleTextChange();
            }
            
            @Override
            public void removeUpdate(DocumentEvent e) {
                handleTextChange();
            }
            
            @Override
            public void changedUpdate(DocumentEvent e) {
                
            }
        });
    }

    private void handleTextChange() {
        String newText = customerView.getTextSearch();
        List<Customer> list = dataCustomer.getInformationCustomerByName(newText);
        model.setData(list);
        customerView.setTable(model);
    }
      public Customer setTableItemSelected() {
        int rowSelected = customerView.getRowSelected();
        int id = (int) model.getValueAt(rowSelected, 0);
        String name = (String) model.getValueAt(rowSelected, 1);
        int age = (int) model.getValueAt(rowSelected, 2);
        String cccd = (String) model.getValueAt(rowSelected, 3);
        String gender = (String) model.getValueAt(rowSelected, 4);
        String sdt = (String) model.getValueAt(rowSelected, 5);
        String address = (String) model.getValueAt(rowSelected, 6);
        Customer customer = new Customer(id, name, cccd, sdt, address, gender, age);
        return customer;
    }

    public void setupActions(JFrame parentFrame) {
        // Tạo Menu Bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("Thao tác");
        JMenuItem newItem = new JMenuItem("Danh sách khách hàng đang ở trong khách sạn");
        JMenuItem newItem2 = new JMenuItem("Danh sách khách hàng ");
        JMenuItem newItem3 = new JMenuItem("Thêm khách hàng");
        fileMenu.add(newItem2);
        fileMenu.add(newItem);
        fileMenu.add(newItem3);
        menuBar.add(fileMenu);
        parentFrame.setJMenuBar(menuBar);

        // Sự kiện Menu
        newItem.addActionListener(e -> setTableBookingInHotel());
        newItem2.addActionListener(e -> setTable());
        newItem3.addActionListener(e -> showAddCustomerDialog());

        // Sự kiện chuột phải
        customerView.clickInTable(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    customerView.showPopup(e);
                }
            }
        });

        // Sự kiện Xóa
        customerView.deleteItemListener(e -> {
            int row = customerView.getRowSelected();
            if (row == -1) {
                JOptionPane.showMessageDialog(customerView, "Vui lòng chọn khách hàng cần xóa");
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(customerView, "Bạn có chắc chắn muốn xóa khách hàng này? Tất cả dữ liệu đặt phòng và hóa đơn liên quan sẽ bị xóa vĩnh viễn.", "Cảnh báo xóa dữ liệu", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                Customer customer = setTableItemSelected();
                // Xóa dữ liệu đặt phòng liên quan trước
                bookingDao.deleteBookingByCustomer(customer.getCustomerId());
                
                if (dataCustomer.deleteCustomer(customer.getCustomerId())) {
                    JOptionPane.showMessageDialog(customerView, "Xóa thành công");
                    setTable();
                } else {
                    JOptionPane.showMessageDialog(customerView, "Xóa thất bại! Có lỗi xảy ra.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Sự kiện Sửa
        customerView.updateItemListener(e -> showUpdateCustomerDialog());
    }

    private void showAddCustomerDialog() {
        themKhachHang = new ThemKhachHang();
        JFrame jFrame = new JFrame("Thêm khách hàng");
        jFrame.setSize(326, 510);
        jFrame.setLocationRelativeTo(null);
        jFrame.getContentPane().add(themKhachHang);
        jFrame.setVisible(true);
        jFrame.setResizable(false);

        themKhachHang.setOnlyNumberPhone(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
        });

        themKhachHang.clickAddCustomer(e -> {
            Customer getTextCustomer = themKhachHang.getTextCustomer();
            if (getTextCustomer.getAge() == -1 || getTextCustomer.getAddress().isEmpty() || getTextCustomer.getCCCD().isEmpty() || getTextCustomer.getGender().isEmpty() || getTextCustomer.getPhoneNumber().isEmpty()) {
                JOptionPane.showMessageDialog(themKhachHang, "Vui lòng nhập đủ thông tin");
            } else if (getTextCustomer.getPhoneNumber().length() != 10) {
                JOptionPane.showMessageDialog(themKhachHang, "Số điện thoại phải có 10 số", "Thông báo", JOptionPane.WARNING_MESSAGE);
            } else {
                dataCustomer.insertCustomer(getTextCustomer);
                JOptionPane.showMessageDialog(themKhachHang, "Thêm thành công");
                setTable();
            }
        });
    }

    private void showUpdateCustomerDialog() {
        updateKhachHang = new UpdateKhachHang();
        JFrame jFrame = new JFrame("Sửa khách hàng");
        jFrame.setSize(337, 526);
        jFrame.setLocationRelativeTo(null);
        jFrame.getContentPane().add(updateKhachHang);
        jFrame.setVisible(true);
        jFrame.setResizable(false);

        Customer customer = setTableItemSelected();
        updateKhachHang.setTextCustomer(customer);
        updateKhachHang.setOnlyNumberPhone(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
        });

        updateKhachHang.updateKhachHang(e -> {
            Customer getTextUpdate = updateKhachHang.getTextCustomer();
            if (getTextUpdate.getAge() == -1 || getTextUpdate.getAddress().isEmpty() || getTextUpdate.getCCCD().isEmpty() || getTextUpdate.getGender().isEmpty() || getTextUpdate.getPhoneNumber().isEmpty()) {
                JOptionPane.showMessageDialog(updateKhachHang, "Vui lòng nhập đủ thông tin");
            } else if (getTextUpdate.getPhoneNumber().length() != 10) {
                JOptionPane.showMessageDialog(updateKhachHang, "Số điện thoại phải có 10 số", "Thông báo", JOptionPane.WARNING_MESSAGE);
            } else {
                dataCustomer.updateCustomer(getTextUpdate);
                JOptionPane.showMessageDialog(updateKhachHang, "Sửa thành công");
                setTable();
            }
        });
    }
    
}
