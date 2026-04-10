package dwsc.sampleprojectmicro.service;

import dwsc.sampleprojectmicro.domain.User;
import dwsc.sampleprojectmicro.domain.Users;

public interface UserService {

	public Users getUsersFromDB();

	User getUserByUsername(String username);

	public boolean insertUser(User user);
}