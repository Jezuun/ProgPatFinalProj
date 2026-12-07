package com.conference.service;

import com.conference.dao.UserDao;
import com.conference.model.Role;
import com.conference.model.User;
import com.conference.validation.Validate;

/**
 * account rules for sign up
 *
 * @author Jesse
 */
public class UserService {
    private static final String EMAIL = "^[A-Za-z0-9._]+@[A-Za-z0-9.]+\\.[A-Za-z]{2,}$"; // Regex A-z input @ a-z input . a-z input 2 = minimum of 2 letters after the .
                                                                                            // $ = end of text
    private final UserDao dao = new UserDao();

    public void signUp(String name, String email, int age, String password) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) throw new ServiceException("error.fields");
        if (!email.matches(EMAIL)) throw new ServiceException("error.email");
        if (password.length() < 6) throw new ServiceException("error.password");
        if (dao.findByEmail(email) != null) throw new ServiceException("error.emailTaken");
        dao.create(new User(0, name, email, age, Role.PARTICIPANT), Validate.hash(password));
    }

    //Blank fields keep their current value everything is checked before anything is saved
    public User updateProfile(User current, String name, String email, String age, String password) {
        String newName = name.isBlank() ? current.getFullName() : name.trim();
        String newEmail = email.isBlank() ? current.getEmail() : email.trim();
        int newAge = current.getAge();
        if (!age.isBlank()) {
            try {
                newAge = Integer.parseInt(age.trim());
            } catch (NumberFormatException e) {
                throw new ServiceException("error.age");
            }
            if (newAge < 1 || newAge > 100) throw new ServiceException("error.age");
        }
        if (!newEmail.matches(EMAIL)) throw new ServiceException("error.email");
        User other = dao.findByEmail(newEmail);
        if (other != null && other.getUserId() != current.getUserId()) throw new ServiceException("error.emailTaken");
        if (!password.isBlank() && password.length() < 6) throw new ServiceException("error.password");

        User updated = new User(current.getUserId(), newName, newEmail, newAge, current.getRole());
        UserDao.update(updated);
        if (!password.isBlank()) dao.updatePassword(current.getUserId(), Validate.hash(password));
        return updated;
    }
}
