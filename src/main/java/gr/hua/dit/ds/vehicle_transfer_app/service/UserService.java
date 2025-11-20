package gr.hua.dit.ds.vehicle_transfer_app.service;

import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import java.util.List;

public interface UserService {

    User findById(Long id);
    User findByUsername(String username);
    User findByVat(String vat);
    List<User> findAllActiveUsers();
    List<User> findAllActiveNonAdminUsers();
    User createUser(User user);
    void deleteUser(Long id);
    User updateUser(User user);
    void toggleEnabled(Long userId);
}