/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.Employee;
import Model.Facilities;
import Model.FacilitiesDAO;
import Model.RoomDao;
import View.AddFacilititesToRoom;
import View.FacilitiesView;
import View.InformationFacilitiesView;
import View.TableFacilities;
import View.UpdateEmployee;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

/**
 *
 * @author quoct
 */
public class FacilitiesController {

    private FacilitiesView view;
    private FacilitiesDAO data;
    private TableFacilities model;
    private InformationFacilitiesView facilitiesView;
    private AddFacilititesToRoom addtoRoom;
    private RoomDao roomDao;
    public FacilitiesController(FacilitiesView view) {
        this.view = view;
        roomDao = new RoomDao();
        model = new TableFacilities();
        data = new FacilitiesDAO();
        setTable();
        view.clickInTable(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    view.showPopup(e);
                }
            }
        });
        view.informationClickListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                facilitiesView = new InformationFacilitiesView();
                showInforFacilities(facilitiesView);
                Facilities getFacilities = setTableItemSelected();
                List<String> roomId = data.getRoom(getFacilities.getId());
                String room = "";
                for(String str : roomId){
                    room += str  + " ";
                }
                System.out.println(room);
                facilitiesView.setAllText(getFacilities, room);

            }
        });
        view.addFacilitiesClickListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
               addtoRoom = new AddFacilititesToRoom();
               showAddFacilitiesToRoom(addtoRoom);
               List<String> listRoom = roomDao.getListRoomToFacilities();
                DefaultComboBoxModel model = new DefaultComboBoxModel();
                for (String room : listRoom) {
                    model.addElement(room);
                }
                addtoRoom.setComboBoxRoom(model);
                
                DefaultComboBoxModel modelNameFacilities = new DefaultComboBoxModel();
                List<String> listNameFacilities = data.getNameFacilities();
                for (String str : listNameFacilities) {
                    modelNameFacilities.addElement(str);
                }
                addtoRoom.setComboBoxIdFacilities(modelNameFacilities);
                
                addtoRoom.clickAddFacilitiesToRoom(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        String selectedRoomItem = addtoRoom.getSelectedRoom();
                        int quantityToAdd = addtoRoom.getQuantity();
                        String nameFacilities = addtoRoom.getSelectedFacility();
                        
                        if (quantityToAdd <= 0) {
                             JOptionPane.showMessageDialog(addtoRoom, "Số lượng phải là số dương.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                             return;
                        }
                        Facilities facility = data.getFacilityByName(nameFacilities);
                        int roomId = Integer.parseInt(selectedRoomItem);
                        
                        if (data.addOrUpdateFacilityInRoom(roomId, facility.getId(), quantityToAdd)) {
                             data.updateFacilityStock(facility.getId(), -quantityToAdd);
                             JOptionPane.showMessageDialog(addtoRoom, "Thêm thành công!");
                             SwingUtilities.getWindowAncestor(addtoRoom).dispose();
                        } else {
                             JOptionPane.showMessageDialog(addtoRoom, "Thêm thất bại!");
                        }
                    }
                });
            }
        });
        view.removeFacilitiesClickListener(new ActionListener(){
            @Override
            public void actionPerformed(ActionEvent e) {
                if (view.getRowSelected() == -1) {
                    JOptionPane.showMessageDialog(view, "Vui lòng chọn một thiết bị.");
                    return;
                }
        
                Facilities selectedFacility = setTableItemSelected();
                List<String> roomIds = data.getRoom(selectedFacility.getId());

                if (roomIds.isEmpty()) {
                    JOptionPane.showMessageDialog(view, "Thiết bị này không được sử dụng trong phòng nào.");
                    return;
                }

                String[] roomChoices = roomIds.toArray(new String[0]);
                
                Object selectedRoomObj = JOptionPane.showInputDialog(
                    view,
                    "Chọn phòng để xóa thiết bị:",
                    "Xóa thiết bị khỏi phòng",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    roomChoices,
                    roomChoices[0]
                );

                if (selectedRoomObj != null) {
                    String selectedRoomStr = selectedRoomObj.toString();
                    int roomIdToRemove = Integer.parseInt(selectedRoomStr);
                    int quantityInRoom = data.getFacilityCountInRoom(selectedFacility.getId(), roomIdToRemove);

                    String quantityStr = JOptionPane.showInputDialog(
                        view,
                        "Phòng " + roomIdToRemove + " đang có " + quantityInRoom + " cái.\nNhập số lượng muốn xóa:",
                        "Xóa thiết bị",
                        JOptionPane.PLAIN_MESSAGE
                    );

                    if (quantityStr != null && !quantityStr.isEmpty()) {
                        try {
                            int quantityToRemove = Integer.parseInt(quantityStr);
                            if (quantityToRemove <= 0 || quantityToRemove > quantityInRoom) {
                                JOptionPane.showMessageDialog(view, "Số lượng xóa không hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                                return;
                            }

                            int removedAmount = data.removeFacilityFromRoom(selectedFacility.getId(), roomIdToRemove, quantityToRemove);
                            if (removedAmount > 0) {
                                data.updateFacilityStock(selectedFacility.getId(), removedAmount); // Increase stock
                                JOptionPane.showMessageDialog(view, "Đã xóa " + removedAmount + " thiết bị khỏi phòng " + roomIdToRemove + " thành công.");
                                setTable(); // Tải lại bảng để cập nhật số lượng
                            } else {
                                JOptionPane.showMessageDialog(view, "Xóa thất bại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                            }
                        } catch (NumberFormatException ex) {
                            JOptionPane.showMessageDialog(view, "Vui lòng nhập một số hợp lệ.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });
        
        // Xử lý nút THÊM
        view.setClickButtonAdd(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                facilitiesView = new InformationFacilitiesView();
                showInforFacilities(facilitiesView);
                facilitiesView.setButtonLabel("Thêm mới"); // Đổi tên nút
                facilitiesView.setEnableName(true); // Cho phép nhập tên
                facilitiesView.clearText(); // Xóa trắng form
                
                facilitiesView.setClickButtonUpdate(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        Facilities f = facilitiesView.getAllText();
                        if(data.insertFacilities(f)){
                            JOptionPane.showMessageDialog(null, "Thêm thành công!");
                            setTable(); // Load lại bảng
                            ((JFrame)facilitiesView.getRootPane().getParent()).dispose(); // Đóng cửa sổ
                        } else {
                            JOptionPane.showMessageDialog(null, "Thêm thất bại!");
                        }
                    }
                });
            }
        });
        
        // Xử lý nút XÓA
        view.setClickButtonDelete(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                 if(view.getRowSelected() == -1){
                    JOptionPane.showMessageDialog(null, "Vui lòng chọn thiết bị cần xóa");
                    return;
                }
                int confirm = JOptionPane.showConfirmDialog(null, "Bạn có chắc chắn muốn xóa vĩnh viễn thiết bị này?\nHành động này sẽ xóa thiết bị khỏi tất cả các phòng đang sử dụng.", "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if(confirm == JOptionPane.YES_OPTION){
                    Facilities f = setTableItemSelected();
                    // Đầu tiên, xóa liên kết khỏi tất cả các phòng
                    data.deleteFacilitiesfromRoom(f.getId());
                    // Sau đó, xóa chính thiết bị đó
                    if(data.deleteFacilities(f.getId())) {
                         JOptionPane.showMessageDialog(null, "Xóa thành công!");
                         setTable();
                    } else {
                         JOptionPane.showMessageDialog(null, "Xóa thất bại! Vui lòng kiểm tra lại.");
                    }
                }
            }
        });
        
        view.setClickButtonEx(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                XSSFWorkbook workbook = new XSSFWorkbook();
                XSSFSheet sheet = workbook.createSheet("Danh sách thiết bị");

                // Create Header
                XSSFRow headerRow = sheet.createRow(0);
                headerRow.createCell(0).setCellValue("Mã thiết bị");
                headerRow.createCell(1).setCellValue("Tên thiết bị");
                headerRow.createCell(2).setCellValue("Số lượng");
                headerRow.createCell(3).setCellValue("Giá tiền");
                headerRow.createCell(4).setCellValue("Ngày mua");
                headerRow.createCell(5).setCellValue("Trạng thái");

                List<Facilities> listPrint = data.getAllFacilities();
                int rowIndex = 1;
                for (Facilities emp : listPrint) {
                    XSSFRow dataRow = sheet.createRow(rowIndex++);
                    dataRow.createCell(0).setCellValue(emp.getId());
                    dataRow.createCell(1).setCellValue(emp.getName());
                    dataRow.createCell(2).setCellValue(emp.getQuantity());
                    dataRow.createCell(3).setCellValue(emp.getPrice());
                    dataRow.createCell(4).setCellValue(String.valueOf(emp.getDate_buy()));
                    dataRow.createCell(5).setCellValue(emp.getStatus());
                }

                String filePath = "E:\\Demo ex\\thiết bị.xlsx";
                try (FileOutputStream fis = new FileOutputStream(filePath)) {
                    File file = new File(filePath);
                    if (file.getParentFile() != null) file.getParentFile().mkdirs();
                    workbook.write(fis);
                    JOptionPane.showMessageDialog(null, "Xuất excel thành công", "Thông báo", JOptionPane.INFORMATION_MESSAGE);
                    workbook.close();
                } catch (IOException ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(null, "Lỗi xuất file: " + ex.getMessage());
                }
            }
        });
    }

    public void setTable() {
        List<Facilities> list = data.getAllFacilities();
        model.setData(list);
        view.setTable(model);
    }

    public void showInforFacilities(InformationFacilitiesView facilitiesView) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(550, 450);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Thông tin chi tiết thiết bị");
        jFrame.getContentPane().add(facilitiesView);
        jFrame.setVisible(true);
        facilitiesView.setClickButtonUpdate(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
//                System.out.println("Test upadte");
                model = new TableFacilities();
                data = new FacilitiesDAO();
                Facilities getData = facilitiesView.getAllText();
               if( data.updateFacilities(getData)){
                model.setData(data.getAllFacilities());
                JOptionPane.showMessageDialog(null, "sưa thành công");
                setTable();
                
               }else{
                   JOptionPane.showMessageDialog(null, "sưa thất bại");
               }
            }
        });
    }
      public void showAddFacilitiesToRoom(AddFacilititesToRoom add) {
        JFrame jFrame = new JFrame();
        jFrame.setSize(312, 312);
        jFrame.setLocationRelativeTo(null);
        jFrame.setTitle("Thêm thiết bị cho phòng");
        jFrame.getContentPane().add(add);
        jFrame.setVisible(true);
    }

    public Facilities setTableItemSelected() {
        int rowSelected = view.getRowSelected();
        int id = (int) model.getValueAt(rowSelected, 0);
        String name = (String) model.getValueAt(rowSelected, 1);
        double price = (double) model.getValueAt(rowSelected, 4);
        int quantity = (int) model.getValueAt(rowSelected, 2);
        Date date_buy = (Date) model.getValueAt(rowSelected, 3);
        String status = (String) model.getValueAt(rowSelected, 5);
        Facilities facilities = new Facilities(id, name, price, quantity, date_buy, status);
        return facilities;
    }
}
