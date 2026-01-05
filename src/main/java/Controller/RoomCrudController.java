/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.Booking;
import Model.BookingDao;
import Model.Facilities;
import Model.FacilitiesDAO;
import Model.Room;
import Model.RoomDao;
import Model.ServiceInVoiceDAO;
import Model.ServiceInvoice;
import View.DashBoard;
import View.RoomManagement;
import View.RoomBooking;
import View.TableModelRoom;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 *
 * @author quoct
 */
public class RoomCrudController {

    private RoomDao data;
    private TableModelRoom model;
    private RoomManagement view;
    private DashBoard layout;
    private DefaultComboBoxModel<String> modelRoomType;
    private DefaultComboBoxModel<String> modelStatus = new DefaultComboBoxModel<>();
    private boolean check = false;
    private RoomAddedListener roomAddedListener;
    private BookingDao bookingDao;
    private ServiceInVoiceDAO serviceDao;
    private FacilitiesDAO facilitiesDao;

    public void setRoomAddedListener(RoomAddedListener listener) {
        this.roomAddedListener = listener;
    }

    public RoomCrudController(RoomManagement view) {

        this.view = view;
        this.data = new RoomDao();
        model = new TableModelRoom();
        this.bookingDao = new BookingDao();
        this.serviceDao = new ServiceInVoiceDAO();
        this.facilitiesDao = new FacilitiesDAO();
        modelRoomType = new DefaultComboBoxModel<>();
        setOnlyNumber();
        List<String> listComboBox = data.getRoomTypeId();
        for (String item : listComboBox) {
            modelRoomType.addElement(item);
        }
        view.setComboBox1(modelRoomType);
        comboBoxStatus();

        view.setClickButtonAddRoom(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Room getData = view.getAllText();
                if(checkEmpty()){
                    JOptionPane.showMessageDialog(view, "Không được để trống", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (data.checkExitst(getData.getIdRoom()) > 0) {
                    JOptionPane.showMessageDialog(view, "Phòng đã tồn tại!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                } 
                else {
                    if (getData.getStatus().equals("Có người ở")) {
                        showBookingRoom(getData, true);
                    } else {
                        view.setTextDefault();
                        data.addRoom(getData);
                        model.setData(data.getListRoom());
                        JOptionPane.showMessageDialog(view, "Phòng đã được thêm thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                        if(getData.getLocation().equals("Tầng 1")){
                            fireRoomAddedEvent();
                        }
                        else if(getData.getLocation().equals("Tầng 2")){
                            fireRoomAddedTwoFloorEvent();
                        }
                    }
                    
                }
            }
        });
        view.setClickButtonUpdateRoom(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Room getData = view.getAllText();
                // Kiểm tra trạng thái phòng
                if (getData.getStatus().equals("Có người ở")) {
                    // Nếu có người ở, mở form nhận phòng
                    showBookingRoom(getData, false);
                } else {
                    // Nếu không, thực hiện cập nhật như bình thường
                    data.updateRoom(getData);
                    model.setData(data.getListRoom());
                    fireRoomUpdatedEvent();
                    JOptionPane.showMessageDialog(view, "Cập nhật thông tin phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        view.setClickButtonDeleteRoom(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Room getData = view.getAllText();
                if (getData.getStatus().equals("Có người ở")) {
                    JOptionPane.showMessageDialog(view, "Phòng đang có người ở không thể xóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                } else {
                    if (data.deleteRoom(getData)) {
                        model.setData(data.getListRoom());
                        view.setTextDefault();
                        fireRoomRemoveEvent();
                        JOptionPane.showMessageDialog(view, "Xóa phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        handleDeleteFailure(getData);
                    }
                }

            }
        });
        view.setClickButtonCancelRoom(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                view.setTextDefault();
            }
        });
        searchTextChange();
    }

    private void handleDeleteFailure(Room room) {
        StringBuilder sb = new StringBuilder();
        sb.append("Không thể xóa phòng ").append(room.getNameRoom()).append(" vì còn dữ liệu liên quan:\n\n");

        List<Booking> bookings = bookingDao.getBookingsByRoomId(room.getIdRoom());
        if (!bookings.isEmpty()) {
            sb.append("--- Lịch sử đặt phòng (").append(bookings.size()).append(") ---\n");
            for (Booking b : bookings) {
                sb.append("- Mã: ").append(b.getBookingId())
                  .append(" | Ngày: ").append(b.getCheckInDate().toLocalDate())
                  .append(" | Khách: ").append(b.getCustomerId()) // Hiển thị ID khách hoặc tên nếu join
                  .append("\n");
            }
            sb.append("\n");
        }

        List<ServiceInvoice> services = serviceDao.getAllServicesByRoomId(room.getIdRoom());
        if (!services.isEmpty()) {
            sb.append("--- Hóa đơn dịch vụ (").append(services.size()).append(") ---\n");
            for (ServiceInvoice s : services) {
                sb.append("- Mã HĐ: ").append(s.getServiceInvoiceId())
                  .append(" | Dịch vụ: ").append(s.getServiceID())
                  .append(" | SL: ").append(s.getQuantity())
                  .append("\n");
            }
            sb.append("\n");
        }

        List<Facilities> facilities = facilitiesDao.getFacilitiesByRoomId(room.getIdRoom());
        if (!facilities.isEmpty()) {
            sb.append("--- Thiết bị trong phòng (").append(facilities.size()).append(") ---\n");
            for (Facilities f : facilities) {
                sb.append("- Tên: ").append(f.getName())
                  .append(" | SL: ").append(f.getQuantity())
                  .append("\n");
            }
            sb.append("\n");
        }

        sb.append("Bạn có muốn XÓA VĨNH VIỄN phòng này và toàn bộ dữ liệu trên không?");

        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setRows(15);
        textArea.setColumns(50);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);

        int option = JOptionPane.showConfirmDialog(view, scrollPane, "Chi tiết dữ liệu ràng buộc", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (option == JOptionPane.YES_OPTION) {
            if (data.forceDeleteRoom(room.getIdRoom())) {
                model.setData(data.getListRoom());
                view.setTextDefault();
                fireRoomRemoveEvent();
                JOptionPane.showMessageDialog(view, "Đã xóa phòng và dữ liệu liên quan thành công!");
            } else {
                JOptionPane.showMessageDialog(view, "Xóa thất bại! Vui lòng kiểm tra lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void showBookingRoom(Room room, boolean isNewRoom) {
        RoomBooking booking = new RoomBooking();
        booking.setText("Phòng " + room.getNameRoom());
        booking.setPrice(room.getPrice());
        booking.setRoomId(room.getIdRoom());
        JFrame jFrame = new JFrame();
        jFrame.setSize(329, 700);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Đặt phòng");
        jFrame.getContentPane().add(booking);
        jFrame.setVisible(true);
        BookingController controller = new BookingController(booking);
        if (isNewRoom) {
            controller.setNewRoomToCreate(room);
        }
        controller.setEventClick(new RoomBookingListener() {
            @Override
            public void roomBooking() {
                // Sau khi đặt phòng thành công, cập nhật lại giao diện chính
                if (isNewRoom) {
                    view.setTextDefault();
                    model.setData(data.getListRoom());
                    if(room.getLocation().equals("Tầng 1")){
                        fireRoomAddedEvent();
                    }
                    else if(room.getLocation().equals("Tầng 2")){
                        fireRoomAddedTwoFloorEvent();
                    }
                    JOptionPane.showMessageDialog(view, "Thêm phòng và đặt phòng thành công!", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    fireRoomUpdatedEvent();
                }
            }
        });
        jFrame.setResizable(false);
    }

    private void fireRoomAddedEvent() {
        if (roomAddedListener != null) {
            roomAddedListener.roomAdded();
        }
    }
    private void fireRoomAddedTwoFloorEvent() {
        if (roomAddedListener != null) {
            roomAddedListener.roomAddedTwoFloor();
        }
    }
     private void fireRoomRemoveEvent() {
        if (roomAddedListener != null) {
            roomAddedListener.roomRemove();
        }
    }
     private void fireRoomUpdatedEvent() {
        if (roomAddedListener != null) {
            roomAddedListener.roomUpdated();
        }
    }

    public void comboBoxStatus() {
        modelStatus.addElement("Trống");
        modelStatus.addElement("Có người ở");
        modelStatus.addElement("Bảo trì");
        view.setComboBox2(modelStatus);
    }

    public void showTable() {
        List<Room> list = data.getListRoom();
        model.setData(list);
        view.setTableModel(model);
    }
    public boolean checkEmpty(){
        Room check = view.getAllText();
        return check.getNameRoom().isEmpty() || check.getArea() == -1 || String.valueOf(check.getDescriptionRoom()).isEmpty() || String.valueOf(check.getLocation()).isEmpty() || check.getPrice() == -1 || check.getQuantity() == -1 || check.getIdRoom() == -1;
    }
    public void setOnlyNumber(){
        view.setOnlyNumber(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    
                    e.consume();
                }
            }
    });
        view.setOnlyNumberArea(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
    });
        view.setOnlyNumberPrice(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
    });
        view.setOnlyNumberQuantity(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                char c = e.getKeyChar();
                if (!(Character.isDigit(c) || (c == KeyEvent.VK_BACK_SPACE) || (c == KeyEvent.VK_DELETE))) {
                    e.consume();
                }
            }
    });
        
}
     public void searchTextChange() {
        view.getClickInTextFieldChange(new DocumentListener() {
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
        String newText = view.textSearch();
        List<Room> list = data.getInformationRoomByName(newText);
        model.setData(list);
        view.setTableModel(model);
    }
}
