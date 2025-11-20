package gr.hua.dit.ds.vehicle_transfer_app.service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gr.hua.dit.ds.vehicle_transfer_app.entity.Transfer;
import gr.hua.dit.ds.vehicle_transfer_app.entity.TransferStatus;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicatePendingTransferException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.InvalidTransferStateException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.TransferNotFoundException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.UnauthorizedActionException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.UserNotFoundException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.VehicleNotFoundException;
import gr.hua.dit.ds.vehicle_transfer_app.repository.TransferRepository;
import gr.hua.dit.ds.vehicle_transfer_app.repository.UserRepository;
import gr.hua.dit.ds.vehicle_transfer_app.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferServiceImpl implements TransferService{

    private final TransferRepository transferRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleService vehicleService;
    private final EmailService emailService;

    @Override
    public Transfer findById(Long id) {
        return transferRepository.findById(id)
            .orElseThrow(()-> new TransferNotFoundException("Transfer not found"));
    }

    @Override
    public List<Transfer> findIncomingPending(User user) {
        return transferRepository.findByToUserAndStatus(user, TransferStatus.PENDING);
    }

    @Override
    public List<Transfer> findOutgoingPending(User user) {
        return transferRepository.findByFromUserAndStatus(user, TransferStatus.PENDING);

    }

    @Override
    public List<Transfer> findUserHistory(User user) {

        List<Transfer> outgoing = transferRepository.findByFromUser(user).stream()
                .filter(t -> t.getStatus() != TransferStatus.PENDING)
                .toList();

        List<Transfer> incoming = transferRepository.findByToUser(user).stream()
                .filter(t -> t.getStatus() != TransferStatus.PENDING)
                .toList();

        return Stream.concat(outgoing.stream(), incoming.stream())
                .distinct()
                .sorted(Comparator.comparing(
                        Transfer::getProcessedAt,
                        Comparator.nullsLast(Comparator.naturalOrder())
                ).reversed())
                .toList();
    }

    @Override
    @Transactional
    public Transfer createTransfer(Long vehicleId, Long fromUserId, String receiverVat, String region) {

        User fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new UserNotFoundException("Sender not found"));

        User toUser = userRepository.findByVat(receiverVat)
                .orElseThrow(() -> new UserNotFoundException("Receiver not found"));

        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new VehicleNotFoundException("Vehicle not found"));

        if (!vehicle.getOwner().equals(fromUser)) {
            throw new UnauthorizedActionException("You are not the owner of this vehicle.");
        }

        if (transferRepository.findByVehicle(vehicle).stream()
                .anyMatch(t -> t.isPending())) {
            throw new DuplicatePendingTransferException("This vehicle already has a pending transfer.");
        }

        if (!toUser.isActive()){
            throw new UserNotFoundException("User not found.");
        }

        if (fromUserId.equals(toUser.getId())) {
            throw new UnauthorizedActionException("You can't transfer a vehicle to youself.");
        }

        vehicleService.validateVehicleForTransfer(vehicle);

        Transfer transfer = Transfer.builder()
                .vehicle(vehicle)
                .fromUser(fromUser)
                .toUser(toUser)
                .region(region)
                .status(TransferStatus.PENDING)
                .requestedAt(LocalDateTime.now())
                .build();

        emailService.sendEmail(
            toUser.getEmail(),
            "New Vehicle Transfer Awaiting Approval",
            "Hello " + toUser.getFirstName() + ",\n\n" +
            "A new vehicle transfer has been initiated to your account.\n" +
            "Vehicle: " + vehicle.getPlateNumber() + "\n" +
            "Sender: " + fromUser.getFirstName() + " " + fromUser.getLastName() + "\n\n" +
            "Please log into the platform to accept or decline it.\n\n" +
            "V-Transfer System"
        );  

        return transferRepository.save(transfer);
    }

    @Override
    @Transactional
    public Transfer acceptTransfer(Long transferId, Long currentUserId) {
        
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException("Transfer not found."));
        
        if (!transfer.getToUser().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("You cannot accept this transfer.");
        }

        if (!transfer.isPending()) {
            throw new InvalidTransferStateException("Only pending transfers can be accepted.");
        }

        Vehicle vehicle = transfer.getVehicle();
        vehicle.setOwner(transfer.getToUser());

        transfer.setStatus(TransferStatus.ACCEPTED);
        transfer.setProcessedAt(LocalDateTime.now());

        emailService.sendEmail(
            transfer.getFromUser().getEmail(),
            "Transfer Accepted",
            "Your vehicle transfer for plate " + vehicle.getPlateNumber() +
            " has been accepted by " + transfer.getToUser().getFirstName() + "."
        );

        return transfer;
    }

    @Override
    @Transactional
    public Transfer rejectTransfer(Long transferId, Long currentUserId) {
        
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException("Transfer not found."));
        
        if (!transfer.getToUser().getId().equals(currentUserId)) {
            throw new UnauthorizedActionException("You cannot reject this transfer.");
        }

        if (!transfer.isPending()) {
            throw new InvalidTransferStateException("Only pending transfers can be rejected.");
        }

        transfer.setStatus(TransferStatus.REJECTED);
        transfer.setProcessedAt(LocalDateTime.now());

        emailService.sendEmail(
            transfer.getFromUser().getEmail(),
            "Transfer Rejected",
            "Your vehicle transfer for plate " + transfer.getVehicle().getPlateNumber() +
            " was rejected."
        );

        return transfer;
    }

    @Override
    @Transactional
    public Transfer cancelTransfer(Long transferId, Long requesterId) {

        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new TransferNotFoundException("Transfer not found."));
        
        if (!transfer.getFromUser().getId().equals(requesterId)){
            throw new UnauthorizedActionException("Only the sender can cancel this transfer");
        }

        if (!transfer.isPending()) {
            throw new InvalidTransferStateException("Only pending transfers can be cancelled.");
        }

        transfer.setStatus(TransferStatus.CANCELLED);
        transfer.setProcessedAt(LocalDateTime.now());

        emailService.sendEmail(
            transfer.getToUser().getEmail(),
            "Vehicle Transfer Cancelled",
            "The transfer for vehicle " + transfer.getVehicle().getPlateNumber() + 
            " has been cancelled by the sender."
        );
        return transfer;
    }
}