/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author quoct
 */
public class FacilitiesDAO {

    private JavaConnection javaConnection;

    public FacilitiesDAO() {
        javaConnection = new JavaConnection();
    }

    public List<Facilities> getAllFacilities() {
        Connection con = javaConnection.getConnection();
        List<Facilities> list = new ArrayList<>();
        String query = "Select * from  facilities";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            ResultSet res = preparedStatement.executeQuery();
            while (res.next()) {
                int id = res.getInt("id");
                String name = res.getString("name");
                double price = res.getDouble("price");
                int quantity = res.getInt("quantity");
                Date date = res.getDate("date_buy");
                String status = res.getString("status");
                list.add(new Facilities(id, name, price, quantity,  date, status));
            }
        } catch (SQLException ex) {
            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            javaConnection.closeConnection(con);
        }
        return list;
    }

    public List<String> getRoom(int id) {
        Connection con = javaConnection.getConnection();
        List<String> list = new ArrayList<>();
        String query = "Select RoomId from room_facilities where facilitiesID = ?";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            preparedStatement.setInt(1, id);
            ResultSet res = preparedStatement.executeQuery();
            while (res.next()) {
                list.add(String.valueOf(res.getInt("RoomId")));
      
            }
        } catch (SQLException ex) {
            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            javaConnection.closeConnection(con);
        }
        return list;
    }
    public List<String> getNameFacilities(){
        Connection con = javaConnection.getConnection();
        List<String> list = new ArrayList<>();
        String query = "Select name from facilities ";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            ResultSet res = preparedStatement.executeQuery();
            while (res.next()) {
                list.add(res.getString("name"));
      
            }
        } catch (SQLException ex) {
            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            javaConnection.closeConnection(con);
        }
        return list;
    }

    public Facilities getFacilityByName(String name) {
        Connection con = javaConnection.getConnection();
        String query = "SELECT * FROM facilities WHERE name = ?";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, name);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next()) {
                    int id = res.getInt("id");
                    double price = res.getDouble("price");
                    int quantity = res.getInt("quantity");
                    Date date = res.getDate("date_buy");
                    String status = res.getString("status");
                    return new Facilities(id, name, price, quantity, date, status);
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    public boolean checkExits(int idRoom,int idFacilities){
        Connection con = javaConnection.getConnection();
        String query = "Select count(*) as total from  room_facilities where RoomId = ? and facilitiesID = ?";
        try{
            PreparedStatement preparedStatement = con.prepareStatement(query);
            preparedStatement.setInt(1, idRoom);
            preparedStatement.setInt(2, idFacilities);
            ResultSet res  = preparedStatement.executeQuery();
            while(res.next()){
                int total = res.getInt("total");
                if(total > 0){
                    return true;
                }
                else{
                    return false;
                }
            }
        }
        catch (SQLException ex) {
            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            javaConnection.closeConnection(con);
        }
        return false;
    }

    public boolean addOrUpdateFacilityInRoom(int idRoom, int idFacilities, int quantity) {
        // First, check if the facility is already in the room
        if (checkExits(idRoom, idFacilities)) {
            // If yes, update the quantity
            String query = "UPDATE room_facilities SET quantity = quantity + ? WHERE RoomId = ? AND facilitiesID = ?";
            try (Connection con = javaConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, quantity);
                ps.setInt(2, idRoom);
                ps.setInt(3, idFacilities);
                return ps.executeUpdate() > 0;
            } catch (SQLException ex) {
                Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        } else {
            // If no, insert a new record
            String query = "INSERT INTO room_facilities(RoomId, facilitiesID, quantity) VALUES (?, ?, ?)";
            try (Connection con = javaConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, idRoom);
                ps.setInt(2, idFacilities);
                ps.setInt(3, quantity);
                return ps.executeUpdate() > 0;
            } catch (SQLException ex) {
                Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
                return false;
            }
        }
    }

    public boolean insertFacilities(Facilities f) {
        Connection con = javaConnection.getConnection();
        String query = "INSERT INTO facilities(name, price, quantity, date_buy, status) VALUES(?,?,?,?,?)";
        try {
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, f.getName());
            ps.setDouble(2, f.getPrice());
            ps.setInt(3, f.getQuantity());
            ps.setDate(4, new java.sql.Date(f.getDate_buy().getTime()));
            ps.setString(5, f.getStatus());
            ps.executeUpdate();
            return true;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        } finally {
            javaConnection.closeConnection(con);
        }
    }
//    public boolean deleteFacilitiesfromRoom(int idRoom,int idFacilities){
//        Connection con = javaConnection.getConnection();
//        String query = "Insert into room_facilities(RoomId,facilitiesID) values (?,?)";
//        try{
//            PreparedStatement preparedStatement = con.prepareStatement(query);
//            preparedStatement.setInt(1, idRoom);
//            preparedStatement.setInt(2, idFacilities);
//            int res = preparedStatement.executeUpdate();
//            if(res > 0){
//                return true;
//            }
//            else{
//                return false;
//            }
//        }
//        catch (SQLException ex) {
//            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
//        } finally {
//            javaConnection.closeConnection(con);
//        }
//        return false;
    
    public boolean updateFacilities(Facilities e) {
        Connection con = javaConnection.getConnection();
        String query = "UPDATE facilities Set price = ?,Quantity=?, status = ? WHERE id = ?";

        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);

            preparedStatement.setDouble(1,  e.getPrice());

            preparedStatement.setInt(2, e.getQuantity());
            preparedStatement.setString(3, e.getStatus());
            preparedStatement.setDouble(4, e.getId());
            preparedStatement.executeUpdate();
            return true;
        } catch (SQLException ex) {
            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } finally {
            javaConnection.closeConnection(con);
        }
    }
    public boolean deleteFacilitiesfromRoom(int id) {
        Connection con = javaConnection.getConnection();
        String query = "DELETE FROM room_facilities WHERE facilitiesID =? ";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            return true;
        } catch (SQLException ex) {
//            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } finally {
            javaConnection.closeConnection(con);
        }
    }
    public boolean deleteFacilities(int id) {
        Connection con = javaConnection.getConnection();
        String query = "Delete from facilities where id = ? ";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            preparedStatement.setInt(1, id);
            preparedStatement.executeUpdate();
            return true;
        } catch (SQLException ex) {
//            Logger.getLogger(EmployeeDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        } finally {
            javaConnection.closeConnection(con);
        }
    }
    public static void main(String[] args) {
     FacilitiesDAO svdao= new FacilitiesDAO();
        for(Facilities sv: svdao.getAllFacilities()){
            System.out.println(sv);
        }
    }

    public int getFacilityCountInRoom(int facilityId, int roomId) {
        Connection con = javaConnection.getConnection();
        String query = "SELECT quantity FROM room_facilities WHERE facilitiesID = ? AND RoomId = ?";
        int count = 0;
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, facilityId);
            ps.setInt(2, roomId);
            try (ResultSet res = ps.executeQuery()) {
                if (res.next()) {
                    count = res.getInt("quantity");
                }
            }
        } catch (SQLException ex) {
            Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
        } finally {
            javaConnection.closeConnection(con);
        }
        return count;
    }

    public int removeFacilityFromRoom(int facilityId, int roomId, int quantityToRemove) {
        int currentQuantity = getFacilityCountInRoom(facilityId, roomId);
        int removedAmount = 0;

        if (quantityToRemove >= currentQuantity) {
            // If removing all or more than available, delete the record and return the actual amount removed
            if (deleteLinkFacilityRoom(facilityId, roomId)) {
                removedAmount = currentQuantity;
            }
        } else {
            // Otherwise, just decrease the quantity
            String query = "UPDATE room_facilities SET quantity = quantity - ? WHERE facilitiesID = ? AND RoomId = ?";
            try (Connection con = javaConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {
                ps.setInt(1, quantityToRemove);
                ps.setInt(2, facilityId);
                ps.setInt(3, roomId);
                if (ps.executeUpdate() > 0) {
                    removedAmount = quantityToRemove;
                }
            } catch (SQLException ex) {
                Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
            }
        }
        return removedAmount;
    }

    private boolean deleteLinkFacilityRoom(int facilityId, int roomId) {
        String query = "DELETE FROM room_facilities WHERE facilitiesID = ? AND RoomId = ?";
        try (Connection con = javaConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, facilityId);
            ps.setInt(2, roomId);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }

    public List<Facilities> getFacilitiesByRoomId(int roomId) {
        Connection con = javaConnection.getConnection();
        List<Facilities> list = new ArrayList<>();
        String query = "SELECT f.id, f.name, f.price, f.quantity, f.date_buy, f.status " +
                       "FROM facilities f JOIN room_facilities rf ON f.id = rf.facilitiesID " +
                       "WHERE rf.RoomId = ?";
        try {
            PreparedStatement preparedStatement = con.prepareStatement(query);
            preparedStatement.setInt(1, roomId);
            ResultSet res = preparedStatement.executeQuery();
            while (res.next()) {
                list.add(new Facilities(res.getInt("id"), res.getString("name"), res.getDouble("price"), res.getInt("quantity"), res.getDate("date_buy"), res.getString("status")));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        } finally {
            javaConnection.closeConnection(con);
        }
        return list;
    }

    public boolean updateFacilityStock(int facilityId, int quantityChange) {
        Connection con = javaConnection.getConnection();
        // quantityChange is negative when adding to a room, positive when removing
        String query = "UPDATE facilities SET quantity = quantity + ? WHERE id = ?";
        try (PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, quantityChange);
            ps.setInt(2, facilityId);
            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException ex) {
            Logger.getLogger(FacilitiesDAO.class.getName()).log(Level.SEVERE, null, ex);
            return false;
        }
    }
    
}
