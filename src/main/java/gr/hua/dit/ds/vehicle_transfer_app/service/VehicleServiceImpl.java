package gr.hua.dit.ds.vehicle_transfer_app.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import gr.hua.dit.ds.vehicle_transfer_app.entity.TransferStatus;
import gr.hua.dit.ds.vehicle_transfer_app.entity.User;
import gr.hua.dit.ds.vehicle_transfer_app.entity.Vehicle;
import gr.hua.dit.ds.vehicle_transfer_app.exception.DuplicatePlateNumberException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.InvalidTransferStateException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.InvalidVehicleMotException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.UnauthorizedActionException;
import gr.hua.dit.ds.vehicle_transfer_app.exception.VehicleNotFoundException;
import gr.hua.dit.ds.vehicle_transfer_app.repository.TransferRepository;
import gr.hua.dit.ds.vehicle_transfer_app.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehicleServiceImpl implements VehicleService{

    private final VehicleRepository vehicleRepository;  
    private final TransferRepository transferRepository;

    @Override
    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
            .orElseThrow(()-> new VehicleNotFoundException("Vehicle not found")); 
    }

    @Override
    public List<Vehicle> findByActiveOwner(User owner) {
        return vehicleRepository.findByOwnerAndActiveTrue(owner);
    }

    @Override
    public Vehicle addVehicle(Vehicle vehicle) {
        if (vehicleRepository.existsByPlateNumber(vehicle.getPlateNumber())) {
            throw new DuplicatePlateNumberException("Vehicle with this plate number already exists.");
        }
        return vehicleRepository.save(vehicle);
    }

    @Override
    @Transactional
    public void deleteVehicle(Long id, User currentUser) {

        Vehicle vehicle = findById(id);

        // Check ownership
        if (!vehicle.getOwner().equals(currentUser)) {
            throw new UnauthorizedActionException("You cannot delete this vehicle.");
        }

        // Check if active
        if (!vehicle.isActive()) {
            throw new InvalidTransferStateException("This vehicle is already inactive.");
        }

        // Check for pending transfers
        boolean hasPending = !transferRepository
                .findByVehicleAndStatus(vehicle, TransferStatus.PENDING)
                .isEmpty();

        if (hasPending) {
            throw new InvalidTransferStateException("Cannot delete vehicle with active pending transfers.");
        }

        // Soft-delete
        vehicle.setActive(false);
    }

    @Override
    @Transactional
    public void updateVehicle(Long id, String color, boolean mot, User currentUser) {
        
        Vehicle vehicle = findById(id);

        if (!vehicle.getOwner().equals(currentUser) || !vehicle.isActive()) {
            throw new UnauthorizedActionException("You cannot edit this vehicle.");
        }

        // Check for pending transfers
        boolean hasPending = !transferRepository
                .findByVehicleAndStatus(vehicle, TransferStatus.PENDING)
                .isEmpty();

        if (hasPending) {
            throw new InvalidTransferStateException("Cannot edit this vehicle while a transfer is pending.");
        }

        vehicle.setColor(color);
        vehicle.setMot(mot);
    }

    @Override
    public void validateVehicleForTransfer(Vehicle vehicle) {
        if (!vehicle.getMot()) {
            throw new InvalidVehicleMotException("Cannot transfer vehicle without a valid MOT.");
        }
    }
}