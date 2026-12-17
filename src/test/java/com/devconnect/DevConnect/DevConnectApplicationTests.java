package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.ErrorResponseDTO;
import com.devconnect.DevConnect.exception.GlobalExceptionHandler;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.exception.ValidationException;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.persistence.EntityManager;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.PageRequest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class DevConnectApplicationTests {

	@Autowired
	private DeveloperRepository developerRepository;

	@Autowired
	private SkillRepository skillRepository;

	@Autowired
	private ProjectRepository projectRepository;

	@Autowired
	private ProjectMemberRepository projectMemberRepository;

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private DeveloperService developerService;

	@Autowired
	private Validator validator;

	@Test
	void contextLoads() {
	}

	@Test
	void validatesDeveloperCreationAndReturnsDeveloperResponse() {
		CreateDeveloperRequest request = new CreateDeveloperRequest();
		request.setName("Validated Developer");
		request.setEmail("validated@example.test");
		request.setPhoneNumber("+1-1234567890");
		request.setBio("A valid developer profile");
		request.setYearsOfExperience(5);
		request.setGithubUrl("https://github.com/example");
		request.setLinkedInUrl("https://linkedin.com/in/example");

		assertThat(validator.validate(request)).isEmpty();
		DeveloperResponse created = developerService.createDeveloper(request);
		assertThat(created.name()).isEqualTo("Validated Developer");
		assertThatThrownBy(() -> developerService.createDeveloper(request))
			.isInstanceOf(DuplicateResourceException.class);
		DeveloperResponse response = developerService.getDeveloperById(created.id());
		assertThat(response.name()).isEqualTo("Validated Developer");
		assertThat(response.skills()).isEmpty();

		UpdateDeveloperRequestDTO update = new UpdateDeveloperRequestDTO();
		update.setCity("Toronto");
		DeveloperResponse updated = developerService.updateDeveloper(created.id(), update);
		assertThat(updated.name()).isEqualTo("Validated Developer");
		assertThat(updated.city()).isEqualTo("Toronto");

		request.setName("x");
		request.setEmail("not-an-email");
		request.setPhoneNumber("invalid");
		request.setYearsOfExperience(-1);
		assertThat(validator.validate(request)).isNotEmpty();
	}

	@Test
	void validatesPartialDeveloperUpdatesAndReturnsStandardErrorBodies() {
		UpdateDeveloperRequestDTO update = new UpdateDeveloperRequestDTO();
		assertThat(validator.validate(update)).isEmpty();
		update.setEmail("invalid");
		update.setYearsOfExperience(-1);
		assertThat(validator.validate(update)).isNotEmpty();

		GlobalExceptionHandler handler = new GlobalExceptionHandler();
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/developers/404");
		ResponseEntity<ErrorResponseDTO> notFound = handler.handleResourceNotFound(
			new ResourceNotFoundException("Developer", "id", 404),
			request
		);
		assertThat(notFound.getStatusCode().value()).isEqualTo(404);
		assertThat(notFound.getBody().getPath()).isEqualTo("/api/v1/developers/404");
		assertThat(notFound.getBody().getCorrelationId()).isNotBlank();
		assertThat(notFound.getBody().getTimestamp()).isNotNull();

		ResponseEntity<ErrorResponseDTO> validation = handler.handleValidation(
			new ValidationException(Map.of("name", "Name is required")),
			request
		);
		assertThat(validation.getStatusCode().value()).isEqualTo(400);
		assertThat(validation.getBody().getErrors()).containsEntry("name", "Name is required");

		ResponseEntity<ErrorResponseDTO> unexpected = handler.handleUnexpected(
			new RuntimeException("secret database connection"),
			request
		);
		assertThat(unexpected.getStatusCode().value()).isEqualTo(500);
		assertThat(unexpected.getBody().getMessage()).doesNotContain("secret");
	}

	@Test
	@Transactional
	void persistsDeveloperSkillsProjectOwnershipAndMembershipRelations() {
		Skill skill = skillRepository.saveAndFlush(new Skill("Java", "Backend"));
		Developer owner = new Developer("Owner", "owner@example.test", "1111111111");
		owner.setBio("Project owner");
		owner.addSkill(skill);
		owner = developerRepository.saveAndFlush(owner);

		Developer member = new Developer("Member", "member@example.test", "2222222222");
		member.setBio("Project member");
		member = developerRepository.saveAndFlush(member);

		Project project = new Project();
		project.setTitle("Relationship test");
		project.setDescription("Verify JPA associations");
		project.setOwner(owner);
		project.setTechStack(java.util.List.of(skill));
		project = projectRepository.saveAndFlush(project);

		Long ownerId = owner.getId();
		Long memberId = member.getId();
		Long projectId = project.getId();
		projectMemberRepository.saveAndFlush(new ProjectMember(project, member, ProjectMemberRole.CONTRIBUTOR));
		entityManager.clear();

		assertThat(developerRepository.getDeveloperBySkill("java"))
			.extracting(Developer::getId)
			.contains(ownerId);
		assertThat(projectRepository.findByDeveloperId(memberId))
			.extracting(Project::getId)
			.contains(projectId);
		assertThat(projectRepository.findByOwner_Id(ownerId))
			.extracting(Project::getId)
			.contains(projectId);
		assertThat(projectRepository.findByTechStack_NameIgnoreCase("java"))
			.extracting(Project::getId)
			.contains(projectId);
		assertThat(projectMemberRepository.findByProject_Id(projectId))
			.singleElement()
			.satisfies(projectMember -> {
				assertThat(projectMember.getDeveloper().getId()).isEqualTo(memberId);
				assertThat(projectMember.getRole()).isEqualTo(ProjectMemberRole.CONTRIBUTOR);
			});
	}

	@Test
	@Transactional
	void paginatesDevelopersAndDeveloperSkillSearch() {
		Skill java = skillRepository.saveAndFlush(new Skill("Java", "Backend"));

		Developer first = new Developer("First", "first-page@example.test", "3111111111");
		first.setBio("First developer");
		first.addSkill(java);
		developerRepository.saveAndFlush(first);

		Developer second = new Developer("Second", "second-page@example.test", "3222222222");
		second.setBio("Second developer");
		developerRepository.saveAndFlush(second);

		var all = developerService.getAllDevelopers(PageRequest.of(0, 1));
		assertThat(all.getContent()).hasSize(1);
		assertThat(all.getTotalElements()).isEqualTo(2);
		assertThat(all.getTotalPages()).isEqualTo(2);
		assertThat(all.isFirst()).isTrue();
		assertThat(all.isLast()).isFalse();

		var search = developerService.getDeveloperBySkill("java", PageRequest.of(0, 10));
		assertThat(search.getContent()).hasSize(1);
		assertThat(search.getContent().get(0).name()).isEqualTo("First");
		assertThat(search.getTotalElements()).isEqualTo(1);
	}
}
