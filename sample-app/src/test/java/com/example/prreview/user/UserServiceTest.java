package com.example.prreview.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.prreview.common.NotFoundException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void 존재하는_사용자를_조회하면_사용자를_반환한다() {
        // given
        User user = UserFixture.user("dev@example.com", "홍길동");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserService userService = new UserService(userRepository);

        // when
        User found = userService.findById(1L);

        // then
        assertThat(found.getEmail()).isEqualTo("dev@example.com");
    }

    @Test
    void 존재하지_않는_사용자를_조회하면_NotFoundException을_던진다() {
        // given
        when(userRepository.findById(999L)).thenReturn(Optional.empty());
        UserService userService = new UserService(userRepository);

        // when & then
        assertThatThrownBy(() -> userService.findById(999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("999");
    }
}
