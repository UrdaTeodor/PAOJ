package ro.unibuc.fitness.service;

import java.time.LocalDate;
import java.util.List;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Achievement;
import ro.unibuc.fitness.repository.AchievementRepository;
import ro.unibuc.fitness.repository.MemberRepository;

public class AchievementService {

    private final AchievementRepository repository;

    private final MemberRepository memberRepository;

    private final AuditService audit;

    public AchievementService(AchievementRepository repository,
                              MemberRepository memberRepository,
                              AuditService audit) {
        this.repository = repository;
        this.memberRepository = memberRepository;
        this.audit = audit;
    }

    public void awardAchievement(int memberId, String title, LocalDate awardedDate) {
        if (memberRepository.findById(memberId) == null) {
            throw new EntityNotFoundException("Member with id " + memberId + " not found.");
        }
        if (title == null || title.isBlank()) {
            throw new ValidationException("Achievement title is required.");
        }
        if (awardedDate == null) {
            throw new ValidationException("Award date is required.");
        }

        repository.create(new Achievement(memberId, title, awardedDate));
        audit.log("AWARD_ACHIEVEMENT");
    }

    public List<Achievement> getAchievementsForMember(int memberId) {
        audit.log("LIST_ACHIEVEMENTS_FOR_MEMBER");
        return repository.findByMemberId(memberId);
    }

    public long countAchievementsForMember(int memberId) {
        audit.log("REPORT_COUNT_ACHIEVEMENTS");
        return repository.findByMemberId(memberId).stream().count();
    }
}
