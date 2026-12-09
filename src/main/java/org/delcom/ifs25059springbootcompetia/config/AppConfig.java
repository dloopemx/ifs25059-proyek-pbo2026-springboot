package org.delcom.ifs25059springbootcompetia.config;

import org.delcom.ifs25059springbootcompetia.domain.port.AssistantPort;
import org.delcom.ifs25059springbootcompetia.domain.port.CompetitionRecommendationPort;
import org.delcom.ifs25059springbootcompetia.domain.port.PasswordHasher;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.SavedRecommendationSetRepository;
import org.delcom.ifs25059springbootcompetia.usecase.ChatAssistantUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.RecommendCompetitionsUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.TeamManagementUseCase;
import org.delcom.ifs25059springbootcompetia.usecase.SaveRecommendationsUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Composition root: wires use cases to their output ports and adapters. */
@Configuration
public class AppConfig {
    @Bean StudentAuthUseCase studentAuthUseCase(StudentAccountRepository accounts, PasswordHasher hasher) {
        return new StudentAuthUseCase(accounts, hasher);
    }
    @Bean RecommendCompetitionsUseCase recommendCompetitionsUseCase(CompetitionRecommendationPort port) {
        return new RecommendCompetitionsUseCase(port);
    }
    @Bean ChatAssistantUseCase chatAssistantUseCase(AssistantPort port) {
        return new ChatAssistantUseCase(port);
    }
    @Bean TeamManagementUseCase teamManagementUseCase(TeamPostRepository teams, TeamApplicationRepository applications, StudentAccountRepository accounts) {
        return new TeamManagementUseCase(teams, applications, accounts);
    }
    @Bean SaveRecommendationsUseCase saveRecommendationsUseCase(StudentAccountRepository accounts, SavedRecommendationSetRepository savedSets) {
        return new SaveRecommendationsUseCase(accounts, savedSets);
    }
}
