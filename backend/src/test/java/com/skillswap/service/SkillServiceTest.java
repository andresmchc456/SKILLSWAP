package com.skillswap.service;

import com.skillswap.dto.SkillDtos;
import com.skillswap.entity.*;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.repository.CategoryRepository;
import com.skillswap.repository.SkillRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SkillServiceTest {

    @Mock private SkillRepository skillRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private UserService userService;

    @InjectMocks
    private SkillService skillService;

    @Test
    void create_success_returnsSkillResponse() {
        User user = User.builder().id(1L).name("Laura").email("laura@skillswap.dev").role(Role.ROLE_USER).build();
        Category category = Category.builder().id(1L).name("Programación").build();
        var request = new SkillDtos.SkillRequest(1L, "Spring Boot", "APIs REST", SkillType.OFFER, SkillLevel.ADVANCED, "Noches");

        Skill saved = Skill.builder()
                .id(10L).user(user).category(category).title("Spring Boot")
                .description("APIs REST").type(SkillType.OFFER).level(SkillLevel.ADVANCED).availability("Noches")
                .build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(user);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(skillRepository.save(any(Skill.class))).thenReturn(saved);

        SkillDtos.SkillResponse response = skillService.create("laura@skillswap.dev", request);

        assertEquals(10L, response.id());
        assertEquals("Spring Boot", response.title());
        assertEquals("Programación", response.categoryName());
    }

    @Test
    void reportSkill_ownSkill_throwsBadRequest() {
        User owner = User.builder().id(1L).email("laura@skillswap.dev").role(Role.ROLE_USER).build();
        Skill skill = Skill.builder().id(5L).user(owner).build();

        when(userService.findByEmail("laura@skillswap.dev")).thenReturn(owner);
        when(skillRepository.findById(5L)).thenReturn(Optional.of(skill));

        assertThrows(BadRequestException.class,
                () -> skillService.reportSkill(5L, "laura@skillswap.dev", "Contenido inválido"));
    }

    @Test
    void delete_otherUserWithoutAdmin_throwsForbidden() {
        User owner = User.builder().id(1L).email("laura@skillswap.dev").role(Role.ROLE_USER).build();
        User other = User.builder().id(2L).email("carlos@skillswap.dev").role(Role.ROLE_USER).build();
        Skill skill = Skill.builder().id(5L).user(owner).build();

        when(userService.findByEmail("carlos@skillswap.dev")).thenReturn(other);
        when(skillRepository.findById(5L)).thenReturn(Optional.of(skill));

        assertThrows(ForbiddenException.class, () -> skillService.delete(5L, "carlos@skillswap.dev"));
        verify(skillRepository, never()).delete(any());
    }
}
