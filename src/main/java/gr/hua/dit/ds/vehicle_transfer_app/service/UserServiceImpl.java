package gr.hua.dit.ds.vehicle_transfer_app.service;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Transfer;
import gr.hua.dit.ds.vehicle_transfer_app.entity.TransferStatus;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateEmailException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateUsernameException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicateVatException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.UserNotFoundException;
import gr.hua.dit.ds.vehicle_transfer_app.repository.TransferRepository;
import gr.hua.dit.ds.vehicle_transfer_app.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final TransferRepository transferRepository;

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(()-> new UserNotFoundException("User not found."));
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
         .orElseThrow(()-> new UsernameNotFoundException("User not found:" + username));
    }

    @Override
    public User findByVat(String vat) {
        return userRepository.findByVat(vat)
             .orElseThrow(()-> new UserNotFoundException("User not found."));
    }

    @Override
    public List<User> findAllActiveUsers() {
        return userRepository.findByActiveTrue();
    }

    @Override
    public List<User> findAllActiveNonAdminUsers() {
        return userRepository.findByActiveTrue().stream()
            .filter(u -> u.getRoles().stream()
                    .noneMatch(r -> r.getName().equals("ROLE_ADMIN")))
            .toList();
    }
    
    @Override
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new DuplicateUsernameException("User with this username already exists");
        }
        if (userRepository.existsByVat(user.getVat())) {
            throw new DuplicateVatException("User with this VAT IN already exists");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateEmailException("User with this email address already exists");
        }
        return userRepository.save(user);
    }

    /*
    * No existence check is required here because thoses two methods (Update and Delete) are only invoked
    * through the admin’s user catalogue, where the user is always selected from a validated list of existing users.
    */

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findById(id);
        LocalDateTime now = LocalDateTime.now();

        List<Transfer> outgoingPending = transferRepository.findByFromUserAndStatus(
                user, TransferStatus.PENDING);

        outgoingPending.forEach(t -> {
            t.setStatus(TransferStatus.CANCELLED);
            t.setProcessedAt(now);
        });

        List<Transfer> incomingPending = transferRepository.findByToUserAndStatus(
                user, TransferStatus.PENDING);

        incomingPending.forEach(t -> {
            t.setStatus(TransferStatus.REJECTED);
            t.setProcessedAt(now);
        });
        user.setActive(false);
    }

    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    @Override
    public void toggleEnabled(Long userId) {
        User user = findById(userId);
        user.setEnabled(!user.isEnabled());
        userRepository.save(user);
    }
}