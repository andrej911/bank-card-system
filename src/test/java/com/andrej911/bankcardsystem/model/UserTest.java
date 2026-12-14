package com.andrej911.bankcardsystem.model;

import com.andrej911.bankcardsystem.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void newUser_isEnabledByDefault() {
        assertThat(new User().isEnabled()).isTrue();
    }

    @Test
    void disable_enabledUser_disablesIt() {
        User user = new User();

        user.disable();

        assertThat(user.isEnabled()).isFalse();
    }

    @Test
    void disable_alreadyDisabledUser_throws() {
        User user = new User();
        user.disable();

        assertThatThrownBy(user::disable).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void enable_disabledUser_enablesIt() {
        User user = new User();
        user.disable();

        user.enable();

        assertThat(user.isEnabled()).isTrue();
    }

    @Test
    void enable_alreadyEnabledUser_throws() {
        User user = new User();

        assertThatThrownBy(user::enable).isInstanceOf(BusinessRuleException.class);
    }
}