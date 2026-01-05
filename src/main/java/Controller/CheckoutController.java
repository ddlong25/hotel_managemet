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
import Model.Room;
import Model.RoomDao;
import Model.ServiceInVoiceDAO;
import Model.ServiceInvoice;
import View.BillView;
import View.DashBoard;
import View.TableModelInvoiceService;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Controller chuyên trách xử lý việc Trả phòng (Checkout)
 */
public class CheckoutController {

    private DashBoard layoutKhachSan;
    private Runnable onCheckoutSuccess; // Callback để báo cho MainController biết khi trả phòng xong
    private BookingDao bookingDao;
    private CustomerDao customerDao;
    private ServiceInVoiceDAO serviceInvoiceDao;
    private RoomDao roomDao;
    private BillDAO billDAO;
    private AccountDAO accountDAO;
    private BillView viewBill;
    private TableModelInvoiceService modelInvoice;

    public CheckoutController(DashBoard layoutKhachSan, Runnable onCheckoutSuccess) {
        this.layoutKhachSan = layoutKhachSan;
        this.onCheckoutSuccess = onCheckoutSuccess;
        
        // Khởi tạo các DAO cần thiết
        this.bookingDao = new BookingDao();
        this.customerDao = new CustomerDao();
        this.serviceInvoiceDao = new ServiceInVoiceDAO();
        this.roomDao = new RoomDao();
        this.billDAO = new BillDAO();
        this.accountDAO = new AccountDAO();
        this.modelInvoice = new TableModelInvoiceService();
    }

    public void showBillForCheckOut(Room room) {
        viewBill = new BillView();
        List<Booking> bookingList = bookingDao.getAllBookingsConditions(room.getIdRoom());
        if (bookingList == null || bookingList.isEmpty()) {
            JOptionPane.showMessageDialog(layoutKhachSan, "Lỗi: Không tìm thấy thông tin đặt phòng cho phòng này (Trạng thái: Có người ở).", "Lỗi dữ liệu", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Booking currentBooking = bookingList.get(0);
        String customerId = currentBooking.getCustomerId();
        List<Customer> customerList = customerDao.getInformationCustomer(Integer.valueOf(customerId));
        String customerName = customerList.isEmpty() ? "Khách vãng lai" : customerList.get(0).getName();
        
        LocalDateTime checkInDate = currentBooking.getCheckInDate();
        LocalDateTime now = LocalDateTime.now();

        long numberOfDays = ChronoUnit.DAYS.between(checkInDate, now);
        double roomPrice = currentBooking.getPrice();

        // Tính tiền dịch vụ
        List<ServiceInvoice> serviceInvoiceList = serviceInvoiceDao.getServiceRoomByRoom(room.getIdRoom());
        double roomServiceTotal = 0;
        for (ServiceInvoice serviceInvoice : serviceInvoiceList) {
            roomServiceTotal += serviceInvoice.getTotalPrice();
        }
        
        setTableInCheckOut(room.getIdRoom());
        
        // Logic tính tiền phòng
        DecimalFormat df = new DecimalFormat("#");
        String durationText;
        
        if (numberOfDays == 0) {
            Duration duration = Duration.between(checkInDate, now);
            long minutes = duration.toMinutes();
            if (minutes < 60) {
                roomPrice = roomPrice / 10;
            } else {
                roomPrice = (roomPrice / 24) * ((double)minutes / 60);
            }
            durationText = "Số giờ ở : " + (minutes / 60);
        } else {
            roomPrice = roomPrice * numberOfDays;
            durationText = "Số ngày ở: " + numberOfDays;
        }
        
        double total = roomPrice + roomServiceTotal;

        viewBill.setTextToLabel(
                customerName, 
                String.valueOf(checkInDate), 
                currentBooking.getBookingId(), 
                layoutKhachSan.getTextEmployee(), 
                room.getNameRoom(), 
                currentBooking.getNumberOfPeople(), 
                durationText, 
                df.format(roomServiceTotal), 
                df.format(total)
        );

        viewBill.setTable(modelInvoice);
        setMoneyBill(total);
        String empId = accountDAO.getEmpId(layoutKhachSan.getNameUser());
        
        viewBill.setClickButton(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String moneyGivenStr = viewBill.getTextMoneyCustomer();
                double moneyGiven = 0;
                try {
                    if (moneyGivenStr != null && !moneyGivenStr.isEmpty()) {
                        moneyGiven = Double.parseDouble(moneyGivenStr);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(viewBill, "Vui lòng nhập số tiền hợp lệ!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (moneyGiven < total) {
                    JOptionPane.showMessageDialog(viewBill, "Khách đưa thiếu tiền!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                // Cập nhật DB
                currentBooking.setCheckOutDate(now);
                bookingDao.updateBooking(currentBooking);
                serviceInvoiceDao.updateStatusRoomCheckOut(room.getIdRoom());
                roomDao.setStatus(room.getIdRoom(), "Trống");
                billDAO.insertBill(Integer.valueOf(currentBooking.getBookingId()), total, empId);
                
                // Gọi callback để cập nhật giao diện chính
                if (onCheckoutSuccess != null) {
                    onCheckoutSuccess.run();
                }
                
                JFrame frame = (JFrame) viewBill.getRootPane().getParent();
                frame.dispose();
                JOptionPane.showMessageDialog(layoutKhachSan, "Trả phòng thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JFrame frame = new JFrame("Trả phòng khách sạn");
        frame.getContentPane().add(viewBill);
        frame.setSize(800, 700);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void setTableInCheckOut(int idRoom) {
        List<ServiceInvoice> list = serviceInvoiceDao.getServiceRoomByRoom(idRoom);
        modelInvoice.setData(list);
        viewBill.setTable(modelInvoice);
    }

    private void setMoneyBill(double total) {
        viewBill.customerMoneyTextField(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                handleMoneyChange(total);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                handleMoneyChange(total);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
            }
        });
    }

    private void handleMoneyChange(double total) {
        String newText = viewBill.getTextMoneyCustomer();
        if (!newText.isEmpty()) {
            try {
                double moneyCustomer = Double.parseDouble(newText);
                double refund = moneyCustomer - total;
                viewBill.setTextFieldMoney(String.valueOf(refund));
            } catch (NumberFormatException e) {
                // Bỏ qua lỗi khi đang nhập
            }
        }
    }
}