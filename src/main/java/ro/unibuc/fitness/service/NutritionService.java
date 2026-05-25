package ro.unibuc.fitness.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.NutritionLog;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.NutritionLogRepository;

public class NutritionService {

    private final NutritionLogRepository repository;

    private final MemberRepository memberRepository;

    private final AuditService audit;

    public NutritionService(NutritionLogRepository repository,
                            MemberRepository memberRepository,
                            AuditService audit) {
        this.repository = repository;
        this.memberRepository = memberRepository;
        this.audit = audit;
    }

    public void addEntry(int memberId, LocalDate date, int calories,
                         Double proteinG, Double carbsG, Double fatsG) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        if (date == null) {
            throw new ValidationException("Log date is required.");
        }
        if (calories < 0) {
            throw new ValidationException("Calories cannot be negative.");
        }

        repository.create(new NutritionLog(memberId, date, calories, proteinG, carbsG, fatsG));
        audit.log("ADD_NUTRITION_ENTRY");
    }

    public List<NutritionLog> getEntriesForMember(int memberId) {
        audit.log("LIST_NUTRITION_FOR_MEMBER");
        return repository.findByMemberId(memberId);
    }

    public TreeMap<LocalDate, Integer> getCaloriesByDate(int memberId) {
        audit.log("REPORT_CALORIES_BY_DATE");
        return repository.findByMemberId(memberId).stream()
                .collect(Collectors.groupingBy(
                        NutritionLog::getLogDate,
                        TreeMap::new,
                        Collectors.summingInt(NutritionLog::getCalories)
                ));
    }

    public Map<Integer, Double> getAverageCaloriesPerMember() {
        audit.log("REPORT_AVG_CALORIES_PER_MEMBER");
        return repository.findAll().stream()
                .collect(Collectors.groupingBy(
                        NutritionLog::getMemberId,
                        Collectors.averagingInt(NutritionLog::getCalories)
                ));
    }
}
