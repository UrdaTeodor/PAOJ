package ro.unibuc.fitness.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ro.unibuc.fitness.exception.ValidationException;
import ro.unibuc.fitness.repository.MemberRepository;
import ro.unibuc.fitness.repository.WorkoutRepository;

@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    @Mock
    private MemberRepository repository;

    @Mock
    private WorkoutRepository workoutRepository;

    @Mock
    private AuditService audit;

    @InjectMocks
    private MemberService service;

    @Test
    void addMemberShouldThrowExceptionWhenNameIsBlank() {
        assertThrows(ValidationException.class, () ->
                service.addMember("", "ana@test.com", 25, 170.0)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(audit);
    }

    @Test
    void addMemberShouldThrowExceptionWhenEmailIsInvalid() {
        assertThrows(ValidationException.class, () ->
                service.addMember("Ana", "invalid-email", 25, 170.0)
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(audit);
    }

    @Test
    void addMemberShouldThrowExceptionWhenAgeIsZeroOrNegative() {
        assertThrows(ValidationException.class, () ->
                service.addMember("Ana", "ana@test.com", 0, 170.0)
        );
    }

    @Test
    void addMemberShouldThrowExceptionWhenAgeIsTooHigh() {
        assertThrows(ValidationException.class, () ->
                service.addMember("Ana", "ana@test.com", 130, 170.0)
        );
    }

    @Test
    void addMemberShouldThrowExceptionWhenHeightIsNonPositive() {
        assertThrows(ValidationException.class, () ->
                service.addMember("Ana", "ana@test.com", 25, 0.0)
        );
    }

    @Test
    void addMemberShouldPassWhenHeightIsNull() {
        assertDoesNotThrow(() ->
                service.addMember("Ana", "ana@test.com", 25, null)
        );

        verify(repository).create(any());
        verify(audit).log("ADD_MEMBER");
    }

    @Test
    void addMemberShouldPassWithValidData() {
        assertDoesNotThrow(() ->
                service.addMember("Ana", "ana@test.com", 25, 170.0)
        );

        verify(repository).create(any());
        verify(audit).log("ADD_MEMBER");
    }
}
