package gr.hua.dit.ds.vehicle_transfer_app.service;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Transfer;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;

import java.util.List;

public interface TransferService {

    Transfer findById(Long id); 
    List<Transfer> findIncomingPending(User user);
    List<Transfer> findOutgoingPending(User user);
    List<Transfer> findUserHistory(User user);
    Transfer createTransfer(Long vehicleId, Long fromUserId, String receiverVat, String region);
    Transfer acceptTransfer(Long transferId, Long currentUserId);
    Transfer rejectTransfer(Long transferId, Long currentUserId); 
    Transfer cancelTransfer(Long transferId, Long requesterId); 
}