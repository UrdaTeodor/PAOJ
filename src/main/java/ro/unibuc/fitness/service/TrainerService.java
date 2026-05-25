package ro.unibuc.fitness.service;

import java.util.List;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Trainer;
import ro.unibuc.fitness.repository.TrainerRepository;

public class TrainerService {

    private final TrainerRepository repository;

    private final AuditService audit;

    public TrainerService(TrainerRepository repository, AuditService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    public void addTrainer(String name, String email, String specialty) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required.");
        }

        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new ValidationException("Email is invalid.");
        }

        if (specialty == null || specialty.isBlank()) {
            throw new ValidationException("Specialty is required.");
        }

        repository.create(new Trainer(name, email, specialty));
        audit.log("ADD_TRAINER");
    }

    public List<Trainer> getAllTrainers() {
        audit.log("LIST_TRAINERS");
        return repository.findAll();
    }

    public void deleteTrainer(int id) {
        if (repository.findById(id) == null) {
            throw new EntityNotFoundException("Trainer with id " + id + " not found.");
        }

        repository.delete(id);
        audit.log("DELETE_TRAINER");
    }
}
