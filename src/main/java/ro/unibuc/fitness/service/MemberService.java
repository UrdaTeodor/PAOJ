package ro.unibuc.fitness.service;

import java.util.List;

import ro.unibuc.fitness.exception.DeleteNotAllowedException;
import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Member;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.WorkoutRepository;

public class MemberService {

    private final MemberRepository repository;

    private final WorkoutRepository workoutRepository;

    private final AuditService audit;

    public MemberService(MemberRepository repository,
                         WorkoutRepository workoutRepository,
                         AuditService audit) {
        this.repository = repository;
        this.workoutRepository = workoutRepository;
        this.audit = audit;
    }

    public void addMember(String name, String email, int age, Double heightCm) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required.");
        }

        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required.");
        }

        if (!email.contains("@")) {
            throw new ValidationException("Email is invalid.");
        }

        if (age <= 0 || age > 120) {
            throw new ValidationException("Age must be between 1 and 120.");
        }

        if (heightCm != null && heightCm <= 0) {
            throw new ValidationException("Height must be positive.");
        }

        repository.create(new Member(name, email, age, heightCm));
        audit.log("ADD_MEMBER");
    }

    public List<Member> getAllMembers() {
        audit.log("LIST_MEMBERS");
        return repository.findAll();
    }

    public Member getMemberById(int id) {
        Member member = repository.findById(id);
        if (member == null) {
            throw new EntityNotFoundException("Member with id " + id + " not found.");
        }
        return member;
    }

    public void deleteMember(int id) {
        if (id <= 0) {
            throw new ValidationException("Member id is invalid.");
        }

        if (repository.findById(id) == null) {
            throw new EntityNotFoundException("Member with id " + id + " not found.");
        }

        if (!workoutRepository.findByMemberId(id).isEmpty()) {
            throw new DeleteNotAllowedException("Member cannot be deleted because it has workouts.");
        }

        repository.delete(id);
        audit.log("DELETE_MEMBER");
    }
}
