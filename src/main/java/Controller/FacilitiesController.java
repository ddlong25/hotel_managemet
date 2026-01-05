/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Controller;

import Model.Facilities;
import Model.FacilitiesDAO;
import Model.RoomDao;
import View.AddFacilititesToRoom;
import View.FacilitiesView;
import View.InformationFacilitiesView;
import View.TableFacilities;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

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
                facilitiesView.setAllText(getFacilities);
                facilitiesView.setClickButtonUpdate(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
//                System.out.println("Test upadte");
                        model = new TableFacilities();
                        data = new FacilitiesDAO();
                        Facilities getData = facilitiesView.getAllText();
                        if (data.updateFacilities(getData)) {
                            model.setData(data.getAllFacilities());
                            JOptionPane.showMessageDialog(null, "Sửa thành công!");
                            setTable();
                        } else {
                            JOptionPane.showMessageDialog(null, "Sửa thất bại!");
                        }
                    }
                });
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
        view.setClickPopupDelete(new ActionListener() {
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
