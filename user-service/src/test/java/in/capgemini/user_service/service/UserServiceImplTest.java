package in.capgemini.user_service.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import in.capgemini.user_service.dto.UserRequestDTO;
import in.capgemini.user_service.entity.UserProfile;
import in.capgemini.user_service.exception.ResourceNotFoundException;
import in.capgemini.user_service.messaging.UserEventPublisher;
import in.capgemini.user_service.repository.UserRepository;
import in.capgemini.user_service.service.impl.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserEventPublisher userEventPublisher;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createPersistsUserAndPublishesEvent() {
        UserRequestDTO request = new UserRequestDTO();
        request.setName("Alex");
        request.setEmail("alex@example.com");

        UserProfile saved = new UserProfile();
        saved.setId(1L);
        saved.setName("Alex");
        saved.setEmail("alex@example.com");

        when(userRepository.save(any(UserProfile.class))).thenReturn(saved);

        UserProfile result = userService.create(request);

        assertThat(result.getId()).isEqualTo(1L);
        verify(userRepository).save(any(UserProfile.class));
        verify(userEventPublisher).publish(any());
    }

    @Test
    void getByIdThrowsWhenUserMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("User not found");
    }

    @Test
    void getAllReturnsRepositoryData() {
        UserProfile profile = new UserProfile();
        profile.setId(1L);
        profile.setEmail("alex@example.com");

        when(userRepository.findAll()).thenReturn(List.of(profile));

        List<UserProfile> result = userService.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("alex@example.com");
    }
}
