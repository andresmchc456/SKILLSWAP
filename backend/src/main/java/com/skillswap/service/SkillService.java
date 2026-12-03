package com.skillswap.service;

import com.skillswap.dto.SkillDtos;
import com.skillswap.entity.Category;
import com.skillswap.entity.Role;
import com.skillswap.entity.Skill;
import com.skillswap.entity.SkillLevel;
import com.skillswap.entity.SkillType;
import com.skillswap.entity.User;
import com.skillswap.exception.BadRequestException;
import com.skillswap.exception.ForbiddenException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.CategoryRepository;
import com.skillswap.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;
    private final CategoryRepository categoryRepository;
    private final UserService userService;

    public List<SkillDtos.SkillResponse> search(Long categoryId, SkillType type, SkillLevel level, String search) {
        String normalizedSearch = (search != null && !search.isBlank()) ? search.trim() : "";
        return skillRepository.searchSkills(categoryId, type, level, normalizedSearch)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<SkillDtos.SkillResponse> findMySkills(String email) {
        User user = userService.findByEmail(email);
        return skillRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<SkillDtos.SkillResponse> findByUserId(Long userId) {
        return skillRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SkillDtos.SkillResponse create(String email, SkillDtos.SkillRequest request) {
        User user = userService.findByEmail(email);
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        Skill skill = Skill.builder()
                .user(user)
                .category(category)
                .title(request.title())
                .description(request.description())
                .type(request.type())
                .level(request.level())
                .availability(request.availability())
                .build();

        return toResponse(skillRepository.save(skill));
    }

    @Transactional
    public SkillDtos.SkillResponse update(Long id, String email, SkillDtos.SkillRequest request) {
        User user = userService.findByEmail(email);
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada"));

        if (!skill.getUser().getId().equals(user.getId()) && user.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenException("No tienes permisos para editar esta habilidad");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada"));

        skill.setCategory(category);
        skill.setTitle(request.title());
        skill.setDescription(request.description());
        skill.setType(request.type());
        skill.setLevel(request.level());
        skill.setAvailability(request.availability());

        return toResponse(skillRepository.save(skill));
    }

    @Transactional
    public void delete(Long id, String email) {
        User user = userService.findByEmail(email);
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada"));

        if (!skill.getUser().getId().equals(user.getId()) && user.getRole() != Role.ROLE_ADMIN) {
            throw new ForbiddenException("No tienes permisos para eliminar esta habilidad");
        }
        skillRepository.delete(skill);
    }

    @Transactional
    public SkillDtos.SkillResponse reportSkill(Long id, String email, String reason) {
        User user = userService.findByEmail(email);
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada"));

        if (skill.getUser().getId().equals(user.getId())) {
            throw new BadRequestException("No puedes reportar tu propia publicación");
        }

        skill.setReported(true);
        skill.setReportReason(reason);
        return toResponse(skillRepository.save(skill));
    }

    public List<SkillDtos.SkillResponse> findReportedSkills() {
        return skillRepository.findReportedSkills().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public SkillDtos.SkillResponse dismissReport(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad no encontrada"));
        skill.setReported(false);
        skill.setReportReason(null);
        return toResponse(skillRepository.save(skill));
    }

    private SkillDtos.SkillResponse toResponse(Skill skill) {
        return new SkillDtos.SkillResponse(
                skill.getId(),
                skill.getTitle(),
                skill.getDescription(),
                skill.getType(),
                skill.getLevel(),
                skill.getAvailability(),
                skill.isReported(),
                skill.getReportReason(),
                skill.getCategory().getId(),
                skill.getCategory().getName(),
                skill.getUser().getId(),
                skill.getUser().getName(),
                skill.getUser().getLocation(),
                skill.getUser().getAvatarUrl(),
                skill.getCreatedAt()
        );
    }
}
