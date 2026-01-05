/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.AccountDAO;
import Model.BillDAO;
import Model.Booking;
import Model.BookingDao;
import Model.Customer;
import Model.CustomerDao;
import Model.EmployeeDAO;
import Model.FacilitiesDAO;
import Model.Room;
import Model.RoomDao;
import Model.ServiceInVoiceDAO;
import View.AddFacilititesToRoom;
import View.BillView;
import View.CustomerView;
import View.DetailRoom;
import View.ItemPanel;
import View.DashBoard;
import View.EmployeeView;
import View.FacilitiesView;
import View.Login;
import View.RoomManagement;
import View.RoomBooking;
import View.RoomTypeManagement;
import View.ServiceManagement;
import View.TableModelRoom;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 *
 * @author quoct
 */
public class MainController {

    private DashBoard layoutKhachSan;
    private RoomDao data;
    private TableModelRoom model;
    private RoomManagement view;
    private DefaultComboBoxModel<String> modelComboBox1;
    private BookingDao bookingDao;
    private ServiceInVoiceDAO serviceInvoiceDao;
    private CustomerDao customerDao;
    private AccountDAO accountDAO;
    private BillDAO dataBill;
    private EmployeeView managementEmployee;
    private EmployeeDAO employeeDAO;
    private EmployeeController employyeContronler;
    private Login login;
    private CustomerView customerView;
    private FacilitiesView facilitiesView;
    private AddFacilititesToRoom addFacilititesToRoom;
    private FacilitiesDAO dataFacilities;

    public MainController(DashBoard layoutKhachSan) {
        this.layoutKhachSan = layoutKhachSan;
        this.data = new RoomDao();
        this.customerDao = new CustomerDao();
        this.bookingDao = new BookingDao();
        this.accountDAO = new AccountDAO();
        this.dataBill = new BillDAO();
        this.employeeDAO = new EmployeeDAO();
        serviceInvoiceDao = new ServiceInVoiceDAO();
        dataFacilities = new FacilitiesDAO();

        getDataRoom();
        layoutKhachSan.clickRoomManagement(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                RoomManagement list = new RoomManagement();
                showRoom(list);

            }
        });
        layoutKhachSan.addClickLogout(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                login = new Login();
                AccountController accountController = new AccountController(login);
                JFrame frame = (JFrame) layoutKhachSan.getRootPane().getParent();
                frame.dispose();
                JFrame jFrame = new JFrame("Đăng nhập");
                jFrame.setSize(1030, 450);
                jFrame.getContentPane().add(login);
                jFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                jFrame.setVisible(true);

            }
        });
        layoutKhachSan.addClickManagementEmployee(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                managementEmployee = new EmployeeView();
                showEmployeeManagement(managementEmployee);
                employyeContronler = new EmployeeController(managementEmployee);
                employyeContronler.setupActions((JFrame) managementEmployee.getRootPane().getParent()); // Setup menu và logic thêm
                LocalDate currentDate = LocalDate.now();
                int dayOfMonth = currentDate.getDayOfMonth();
                if (dayOfMonth == 5) {
                    employeeDAO.updateTimeKeepingReset();
                }
            }
        });
        layoutKhachSan.addClickFacilities(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                facilitiesView = new FacilitiesView();
                FacilitiesController controller = new FacilitiesController(facilitiesView);
                JFrame jFrame = new JFrame("Quản lý thiết bị");
                jFrame.setSize(575, 550);
                jFrame.getContentPane().add(facilitiesView);
                jFrame.setVisible(true);
            }
        });
        layoutKhachSan.addClickCustomerManagement(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                customerView = new CustomerView();
                JFrame jFrame = new JFrame("Quản lý khách hàng");
                jFrame.setSize(580, 580);
                jFrame.setLocationRelativeTo(null);
                jFrame.getContentPane().add(customerView);
                
                CustomerController controller = new CustomerController(customerView);
                controller.setupActions(jFrame); // Setup menu và logic thêm/sửa/xóa
                
                jFrame.setVisible(true);
            }
        });
        getLabelRoomCount();
        showService();
        showTypeRoom();
    }

    public void getDataRoom() {
        List<Room> list = data.getListRoom();
        for (Room room : list) {
            ItemPanel item = new ItemPanel();
            item.setData(room);
            if (room.getLocation().equals("Tầng 2")) {
                layoutKhachSan.setLayoutScrollViewLocationTwo(item);
            } else {
                layoutKhachSan.setLayoutScrollView(item);
            }
            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (SwingUtilities.isRightMouseButton(e)) {
                        item.handleMouseClicked(e);
                    }
                }
            });
            item.actionPerformed(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (room.getStatus().equals("Bảo trì")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang bảo trì ", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    } else if (room.getStatus().equals("Trống")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang trống ", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        DetailRoom detail = new DetailRoom();
                        detail.setIdRoom(room.getIdRoom());
                        showDetailRoom(detail);
                        String nameRoom = room.getNameRoom();
                        detail.setRoom(nameRoom);

                    }

                }

            });
            item.jMenuAddClick(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (room.getStatus().equals("Bảo trì")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang bảo trì ", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    } else if (room.getStatus().equals("Có người ở")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang có người ở ", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        RoomBooking booking = new RoomBooking();
                        showBookingRoom(booking);
                        booking.setText("Phòng " + room.getNameRoom());
                        booking.setPrice(room.getPrice());
                        booking.setRoomId(room.getIdRoom());
                    }

                }
            }
            );
            item.actionClickMenuFixed(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int roomId = room.getIdRoom();
                    if (room.getStatus().equals("Có người ở")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang có người ở ", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    } else {
                        data.setStatus(roomId, "Bảo trì");
                        setStatusInDashBoard();
                    }
                }
            });
            item.actionClickMenuFinish(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int roomId = room.getIdRoom();
                    if (!room.getStatus().equals("Bảo trì")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng có bảo trì đâu?", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    } else {
                        data.setStatus(roomId, "Trống");
                        setStatusInDashBoard();
                    }
                }
            });
            item.actionClickMenuCheckOut(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int roomId = room.getIdRoom();
                    String roomStatus = room.getStatus();
                    if (roomStatus.equals("Có người ở")) {
                        CheckoutController checkoutController = new CheckoutController(layoutKhachSan, new Runnable() {
                            @Override
                            public void run() {
                                setStatusInDashBoard();
                            }
                        });
                        checkoutController.showBillForCheckOut(room);
                    } else {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng đang trống?", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    }
                }
            });
            item.actionClickMenuChangeRoom(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (room.getStatus().equals("Trống")) {
                        JOptionPane.showMessageDialog(layoutKhachSan, "Phòng trống!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    } else {
                        handleChangeRoom(room);
                    }
                }
            });

            layoutKhachSan.revalidate();
            layoutKhachSan.repaint();

        }
    }

    public void showRoom(RoomManagement list) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(953, 635);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Thông tin các phòng có trong khách sạn");
        jFrame.getContentPane().add(list);
        jFrame.setVisible(true);
        jFrame.setResizable(false);
        RoomCrudController controller = new RoomCrudController(list);
        controller.showTable();
        // giao tiếp giữa 2 frame dùng interface
        controller.setRoomAddedListener(new RoomAddedListener() {
            @Override
            public void roomAdded() {
                setStatusInDashBoard();
            }

            @Override
            public void roomAddedTwoFloor() {
                setStatusInDashBoard();
            }

            @Override
            public void roomRemove() {
                setStatusInDashBoard();
            }

            @Override
            public void roomUpdated() {
                setStatusInDashBoard();
            }
        });

    }

    public void showService() {
        layoutKhachSan.addClickServiceManagement(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ServiceManagement();
            }
        });

    }

    public void showTypeRoom() {
        layoutKhachSan.addClickTypeManagement(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new RoomTypeManagement();
            }
        });

    }

    public void showDetailRoom(DetailRoom detail) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(1000, 700);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Chi tiết đặt phòng");
        jFrame.getContentPane().add(detail);
        jFrame.setVisible(true);
        DetailRoomController controller = new DetailRoomController(detail);
        controller.showTable();
        jFrame.setResizable(false);
    }

    public void showEmployeeManagement(EmployeeView employeeView) {
        JFrame jFrame = new JFrame();
        jFrame.setTitle("Quản lý nhân viên");
        jFrame.getContentPane().add(employeeView);
        jFrame.pack();
        jFrame.setLocationRelativeTo(null);
        jFrame.setVisible(true);
         jFrame.setResizable(false);
    }

    public void showBookingRoom(RoomBooking detail) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(329, 700);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Đặt phòng");
        jFrame.getContentPane().add(detail);
        jFrame.setVisible(true);
        BookingController controller = new BookingController(detail);
        controller.setEventClick(new RoomBookingListener() {
            @Override
            public void roomBooking() {
                layoutKhachSan.clearScrollView();
                getDataRoom();
            }
        });
         jFrame.setResizable(false);
    }


    public void getLabelRoomCount() {
        String statusAll = String.valueOf(data.countAllRoom());
        String statusValid = String.valueOf(data.countValidRoom("Trống"));
        String statusInvalid = String.valueOf(data.countInValidRoom("Có Người Ở"));
        String statusFixed = String.valueOf(data.countUnRoom("Bảo trì"));
        layoutKhachSan.setTextRoom(statusAll, statusValid, statusInvalid, statusFixed);
        
    }

    public void setStatusInDashBoard() {
        layoutKhachSan.clearScrollView();
        getDataRoom();
        getLabelRoomCount();
    }

    public void showAddFacilitiesToRoom(AddFacilititesToRoom add) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(312, 312);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Thêm thiết bị cho phòng");
        jFrame.getContentPane().add(add);
        jFrame.setVisible(true);
         jFrame.setResizable(false);
    }

    public void handleChangeRoom(Room room) {
        String roomIdChangeStr = JOptionPane.showInputDialog(layoutKhachSan, "Chọn phòng muốn chuyển (Nhập ID phòng):", "Chuyển phòng", JOptionPane.INFORMATION_MESSAGE);

        if (roomIdChangeStr == null || roomIdChangeStr.trim().isEmpty()) {
            return;
        }

        try {
            int newRoomId = Integer.parseInt(roomIdChangeStr);
            int currentRoomId = room.getIdRoom();

            if (currentRoomId == newRoomId) {
                JOptionPane.showMessageDialog(layoutKhachSan, "Bạn đang ở phòng này rồi!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String newRoomStatus = data.getStatus(newRoomId);
            if (newRoomStatus == null) {
                JOptionPane.showMessageDialog(layoutKhachSan, "Phòng không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!newRoomStatus.equals("Trống")) {
                JOptionPane.showMessageDialog(layoutKhachSan, "Phòng " + newRoomId + " đang " + newRoomStatus + ", không thể chuyển đến.", "Thông báo", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double priceRoomOld = data.getPrice(currentRoomId);
            double priceRoomNew = data.getPrice(newRoomId);

            boolean success = false;
            if (priceRoomOld != priceRoomNew) {
                bookingDao.changeVipRoom(currentRoomId, newRoomId, priceRoomNew);
                success = true;
            } else {
                if (bookingDao.changeRoom(currentRoomId, newRoomId)) {
                    success = true;
                } else {
                    JOptionPane.showMessageDialog(layoutKhachSan, "Lỗi khi cập nhật đặt phòng.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }

            if (success) {
                data.setStatus(currentRoomId, "Trống");
                data.setStatus(newRoomId, "Có người ở");
                serviceInvoiceDao.updateServiceChangeRoom(currentRoomId, newRoomId);
                JOptionPane.showMessageDialog(layoutKhachSan, "Chuyển phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                setStatusInDashBoard();
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(layoutKhachSan, "Mã phòng phải là số!", "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
