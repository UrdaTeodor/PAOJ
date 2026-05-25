package ro.unibuc.fitness.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalDouble;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.BodyMeasurement;
import ro.unibuc.fitness.repository.BodyMeasurementRepository;
import ro.unibuc.fitness.repository.MemberRepository;

public class MeasurementService {

    private final BodyMeasurementRepository repository;

    private final MemberRepository memberRepository;

    private final AuditService audit;

    public MeasurementService(BodyMeasurementRepository repository,
                              MemberRepository memberRepository,
                              AuditService audit) {
        this.repository = repository;
        this.memberRepository = memberRepository;
        this.audit = audit;
    }

    public void addMeasurement(int memberId, LocalDate date, double weightKg, Double bodyFatPct) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        if (date == null) {
            throw new ValidationException("Measurement date is required.");
        }
        if (weightKg <= 0) {
            throw new ValidationException("Weight must be positive.");
        }
        if (bodyFatPct != null && (bodyFatPct < 0 || bodyFatPct > 100)) {
            throw new ValidationException("Body fat percentage must be between 0 and 100.");
        }

        repository.create(new BodyMeasurement(memberId, date, weightKg, bodyFatPct));
        audit.log("ADD_MEASUREMENT");
    }

    public List<BodyMeasurement> getMeasurementsForMember(int memberId) {
        audit.log("LIST_MEASUREMENTS_FOR_MEMBER");
        return repository.findByMemberId(memberId).stream()
                .sorted(Comparator.comparing(BodyMeasurement::getMeasurementDate))
                .toList();
    }

    public OptionalDouble getAverageWeightForMember(int memberId) {
        audit.log("REPORT_AVERAGE_WEIGHT");
        return repository.findByMemberId(memberId).stream()
                .mapToDouble(BodyMeasurement::getWeightKg)
                .average();
    }
}
