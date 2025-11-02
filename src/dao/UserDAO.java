package dao;

import java.sql.*;
import db.DBConnection;
import model.User;

public class UserDAO {
    public User login(String username, String password){
        try{
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE username=? AND password=?");
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if(rs.next()){
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                u.setRole(rs.getString("role"));
                u.setFullname(rs.getString("fullname"));
                return u;
            }
        }catch(Exception e){ e.printStackTrace(); }
        return null;
    }
}
