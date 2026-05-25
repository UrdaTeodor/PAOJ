package ro.unibuc.fitness.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ro.unibuc.fitness.exception.EntityNotFoundException;
import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.model.Member;
import ro.unibuc.fitness.model.NutritionLog;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.NutritionLogRepository;

@ExtendWith(MockitoExtension.class)
class NutritionServiceTest {

    @Mock
    private NutritionLogRepository repository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private AuditService audit;

    @InjectMocks
    private NutritionService service;

    @Test
    void addEntryShouldThrowWhenMemberMissing() {
        when(memberRepository.findById(99)).thenReturn(null);

        assertThrows(EntityNotFoundException.class, () ->
                service.addEntry(99, LocalDate.now(), 2000, null, null, null)
        );
    }

    @Test
    void addEntryShouldThrowWhenCaloriesNegative() {
        when(memberRepository.findById(1)).thenReturn(new Member(1, "Ana", "ana@test.com", 25, 170.0));

        assertThrows(ValidationException.class, () ->
                service.addEntry(1, LocalDate.now(), -100, null, null, null)
        );
    }

    @Test
    void getCaloriesByDateShouldSumPerDay() {
        NutritionLog l1 = new NutritionLog(1, 1, LocalDate.of(2026, 5, 20), 1500, null, null, null);
        NutritionLog l2 = new NutritionLog(2, 1, LocalDate.of(2026, 5, 20), 500, null, null, null);
        NutritionLog l3 = new NutritionLog(3, 1, LocalDate.of(2026, 5, 21), 2200, null, null, null);

        when(repository.findByMemberId(1)).thenReturn(List.of(l1, l2, l3));

        TreeMap<LocalDate, Integer> result = service.getCaloriesByDate(1);

        assertEquals(2, result.size());
        assertEquals(2000, result.get(LocalDate.of(2026, 5, 20)));
        assertEquals(2200, result.get(LocalDate.of(2026, 5, 21)));
    }
}
