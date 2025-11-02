package dao;

import db.DBConnection;
import model.Category;
import java.sql.*;
import java.util.*;

public class CategoryDAO {
    public List<Category> getAll(){
        List<Category> list = new ArrayList<>();
        try{
            Connection c = DBConnection.getConnection();
            Statement s = c.createStatement();
            ResultSet rs = s.executeQuery("SELECT * FROM categories");
            while(rs.next()){
                Category cat = new Category();
                cat.setId(rs.getInt("id"));
                cat.setName(rs.getString("name"));
                cat.setDescription(rs.getString("description"));
                list.add(cat);
            }
        }catch(Exception e){ e.printStackTrace(); }
        return list;
    }

    public void insert(Category cat){
        try{
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("INSERT INTO categories(name,description) VALUES(?,?)");
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getDescription());
            ps.executeUpdate();
        }catch(Exception e){ e.printStackTrace(); }
    }

    public void update(Category cat){
        try{
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("UPDATE categories SET name=?, description=? WHERE id=?");
            ps.setString(1, cat.getName());
            ps.setString(2, cat.getDescription());
            ps.setInt(3, cat.getId());
            ps.executeUpdate();
        }catch(Exception e){ e.printStackTrace(); }
    }

    public void delete(int id){
        try{
            Connection c = DBConnection.getConnection();
            PreparedStatement ps = c.prepareStatement("DELETE FROM categories WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
        }catch(Exception e){ e.printStackTrace(); }
    }
}
