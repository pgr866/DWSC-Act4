package dwsc.sampleprojectmicro.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.springframework.stereotype.Service;
import dwsc.sampleprojectmicro.domain.User;
import dwsc.sampleprojectmicro.domain.Users;

@Service
public class UserServiceImpl implements UserService {
	public Users getUsersFromDB() {
		Users users = new Users();
		// Connect to database
		Connection conn = this.connect2DB();
		// Query the users and add them to the list
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("SELECT * FROM sampleusers ORDER BY age");
			while (rs.next()) {
				User user = new User();
				user.setUsername(rs.getString("username"));
				user.setPassword(rs.getString("password"));
				user.setDni(rs.getString("dni"));
				user.setName(rs.getString("name"));
				user.setSurnames(rs.getString("surnames"));
				user.setAge(rs.getInt("age"));
				users.add(user);
			}
			rs.close();
			st.close();
			conn.close();
		} catch (SQLException e) {
			System.err.println("[UserService - getUsersFromDB] SQLException while querying the users");
			System.err.println(e.getMessage());
		}
		return users;
	}

	private Connection connect2DB() {
		Connection conn = null;
		try {
			Class.forName("org.postgresql.Driver");
			String url = "jdbc:postgresql://localhost:5432/dwsc";
			conn = DriverManager.getConnection(url, "estudiante", "estudiante");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return conn;
	}

	@Override
	public User getUserByUsername(String username) {
		User user = null;
		Connection conn = this.connect2DB();
		try {
			// Consulta filtrada por username
			String query = "SELECT * FROM sampleusers WHERE username = '" + username + "'";
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery(query);

			if (rs.next()) {
				user = new User();
				user.setUsername(rs.getString("username"));
				user.setPassword(rs.getString("password"));
				user.setDni(rs.getString("dni"));
				user.setName(rs.getString("name"));
				user.setSurnames(rs.getString("surnames"));
				user.setAge(rs.getInt("age"));
			}
			rs.close();
			st.close();
			conn.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return user;
	}

	@Override
	public boolean insertUser(User user) {
		Connection conn = this.connect2DB();
		try {
			// Validacion de duplicados (Username o DNI)
			String checkQuery = "SELECT COUNT(*) FROM sampleusers WHERE username = ? OR dni = ?";
			PreparedStatement psCheck = conn.prepareStatement(checkQuery);
			psCheck.setString(1, user.getUsername());
			psCheck.setString(2, user.getDni());
			ResultSet rs = psCheck.executeQuery();

			if (rs.next() && rs.getInt(1) > 0) {
				return false; // Ya existe el usuario o el DNI
			}

			// Insercion si no hay duplicados
			String insertQuery = "INSERT INTO sampleusers (username, password, dni, name, surnames, age) VALUES (?, ?, ?, ?, ?, ?)";
			PreparedStatement psInsert = conn.prepareStatement(insertQuery);
			psInsert.setString(1, user.getUsername());
			psInsert.setString(2, user.getPassword());
			psInsert.setString(3, user.getDni());
			psInsert.setString(4, user.getName());
			psInsert.setString(5, user.getSurnames());
			psInsert.setInt(6, user.getAge());

			psInsert.executeUpdate();
			conn.close();
			return true;
		} catch (SQLException e) {
			e.printStackTrace();
			return false;
		}
	}
}
