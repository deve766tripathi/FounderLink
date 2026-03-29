package in.capgemini.startup_service.service;

import org.springframework.security.core.Authentication;

import in.capgemini.startup_service.dto.CoFounderRequestDTO;
import in.capgemini.startup_service.dto.InvestmentRequestDTO;
import in.capgemini.startup_service.dto.StartupRequestDTO;
import in.capgemini.startup_service.entities.CoFounder;
import in.capgemini.startup_service.entities.Investment;
import in.capgemini.startup_service.entities.Startup;

import java.util.List;

public interface StartupService {

	Startup createStartup(StartupRequestDTO dto, Authentication auth);

	Investment invest(Long startupId, InvestmentRequestDTO dto, Authentication auth);

	CoFounder join(Long startupId, CoFounderRequestDTO dto, Authentication auth);

    List<Startup> getAllStartups();
}