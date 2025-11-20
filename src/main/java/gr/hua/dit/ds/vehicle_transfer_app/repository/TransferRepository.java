package gr.hua.dit.ds.vehicle_transfer_app.repository;

import org.springframework.stereotype.Repository;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Transfer;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.entity.TransferStatus;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, Long>{

    List<Transfer> findByVehicle(Vehicle vehicle);
    List<Transfer> findByFromUser(User fromUser);
    List<Transfer> findByToUser(User toUser);
    List<Transfer> findByStatus(TransferStatus status);
    List<Transfer> findByToUserAndStatus(User toUser, TransferStatus status);
    List<Transfer> findByFromUserAndStatus(User fromUser, TransferStatus status);
    List<Transfer> findByVehicleAndStatus(Vehicle vehicle, TransferStatus status);
}