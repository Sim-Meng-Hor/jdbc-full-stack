package model.repository;

import model.entities.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// dao - data access object
public class StudentRepository {
    private final String dbUrl = "jdbc:postgresql://localhost:5432/school_db";
    private final String userName = "postgres";
    private final String password = "12345";
    public List<Student> findAll(){
        String sql = """
                SELECT * FROM students;
                """;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);
            List<Student> students = new ArrayList<>();
            while (resultSet.next()){
                Student student = mapStudent(resultSet);
                // add student object to list
                students.add(student);
            }
            return students;
        }catch (Exception exception){
            System.out.println("Error in fetching all students from database: " + exception.getMessage());
        }
        return null;
    }
    public Student save(Student student){
        String sql = """
                INSERT INTO students (uuid, user_name, email, password, card_id, profile, birth_of_date)
                VALUES(?,?,?,?,?,?,?)
                """ ;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1,student.getUuid());
            statement.setString(2,student.getUserName());
            statement.setString(3,student.getEmail());
            statement.setString(4,student.getPassword());
            if(student.getCardId() == null){
                statement.setNull(5, Types.INTEGER);
            }else{
                statement.setString(5,student.getCardId());
            }
            if(student.getProfile() == null){
                statement.setNull(6, Types.VARCHAR);
            }else{
                statement.setString(6,student.getProfile());
            }
            if(student.getBirthOfDate() == null){
                statement.setNull(7, Types.DATE);
            }else{
                statement.setDate(7, Date.valueOf(student.getBirthOfDate()));
            }
            int rowAffected = statement.executeUpdate();
            if(rowAffected>0){
                System.out.println("New student has been added");
                return student;
            }else {
                System.out.println("Insert new student failed.");
            }
        }catch (Exception exception){
            System.out.println("Error during insert student data: " + exception.getMessage());
        }
        return null;
    }
    public Student findById(Integer id){
        String sql = """
                SELECT * FROM students WHERE id = ?;
                """;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1,id);
            ResultSet resultSet = statement.executeQuery();
            Student student = new Student();
            while (resultSet.next()){
                student = mapStudent(resultSet);
                // add student object to list
            }
            return student;
        }catch (Exception exception){
            System.out.println("Error in fetching student by ID from database: " + exception.getMessage());
        }
        return null;
    }
    public int delete(Student student){
        String sql = "DELETE FROM students WHERE id = ?";
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, student.getId());
            return statement.executeUpdate();
        }catch (Exception exception){
            System.out.println("Error in deleting student data: " + exception.getMessage());
        }
        return 0;
    }
    public Student update(Student student){
        String sql = """
                UPDATE students
                SET user_name = ?, email = ?, profile = ?, birth_of_date = ?
                WHERE id = ?
                """;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, student.getUserName());
            statement.setString(2, student.getEmail());
            if(student.getProfile() == null){
                statement.setNull(3, Types.VARCHAR);
            }else{
                statement.setString(3, student.getProfile());
            }
            if(student.getBirthOfDate() == null){
                statement.setNull(4, Types.DATE);
            }else{
                statement.setDate(4, Date.valueOf(student.getBirthOfDate()));
            }
            statement.setInt(5, student.getId());
            int rowAffected = statement.executeUpdate();
            if(rowAffected > 0){
                return student;
            }
        }catch (Exception exception){
            System.out.println("Error in updating student data: " + exception.getMessage());
        }
        return null;
    }

    public Student findByUuid(String uuid){
        String sql = """
                SELECT * FROM students WHERE uuid = ?;
                """;
        try(Connection connection = DriverManager.getConnection(
                dbUrl,userName,password
        )){
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setString(1, uuid);
            ResultSet resultSet = statement.executeQuery();
            if(resultSet.next()){
                return mapStudent(resultSet);
            }
        }catch (Exception exception){
            System.out.println("Error in fetching student by UUID from database: " + exception.getMessage());
        }
        return null;
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        Student student = new Student();
        student.setId(resultSet.getInt("id"));
        student.setUuid(resultSet.getString("uuid"));
        student.setUserName(resultSet.getString("user_name"));
        student.setEmail(resultSet.getString("email"));
        student.setPassword(resultSet.getString("password"));
        student.setProfile(resultSet.getString("profile"));
        student.setCardId(resultSet.getString("card_id"));
        Date birthDate = resultSet.getDate("birth_of_date");
        if(birthDate != null){
            student.setBirthOfDate(birthDate.toLocalDate());
        }
        return student;
    }
}
