package com.drl.serviceimplementation;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery;
import org.springframework.stereotype.Service;

import com.drl.entities.HrEvaluationCampaign;
import com.drl.repositry.HrEvaluationCampaignRepository;
import com.drl.service.HrEvaluationCampaignService;

@Service
public class HrEvaluationCampaignServiceImpl implements HrEvaluationCampaignService {

	@Autowired
	private HrEvaluationCampaignRepository repository;

	@Override
	public HrEvaluationCampaign makeNewEvaluationCampaign(HrEvaluationCampaign campaign) throws Exception {

		LocalDateTime now = LocalDateTime.now();
		campaign.setCreatedDate(now);
		campaign.setModifiedDate(now);

		return repository.save(campaign);
	}

	public boolean isDuplicateEvaluationCampaign(HrEvaluationCampaign campaign) {
		return repository.existsByName(campaign.getName()); // or a better match logic
	}

	@Override
	public HrEvaluationCampaign updateEvaluationCampaign(HrEvaluationCampaign campaign) throws Exception {
		// Step 1: Find the existing campaign by ID
		Optional<HrEvaluationCampaign> existingOptional = repository.findById(campaign.getId());

		if (existingOptional.isEmpty()) {
			throw new RuntimeException("Campaign with ID '" + campaign.getId() + "' not found.");
		}

		HrEvaluationCampaign existing = existingOptional.get();

		// Step 2: Update all fields (including name)
		existing.setName(campaign.getName());
		existing.setDescription(campaign.getDescription());
		existing.setDate(campaign.getDate());
		existing.setStartDate(campaign.getStartDate());
		existing.setEndDate(campaign.getEndDate());
		existing.setStatus(campaign.getStatus());
		existing.setMachineIp(campaign.getMachineIp());
		existing.setModifiedUserId(campaign.getModifiedUserId());
		existing.setModifiedDate(LocalDateTime.now());

		// Step 3: Save and return the updated campaign
		return repository.save(existing);
	}

	@Override
	public HrEvaluationCampaign deleteEvaluationCampaign(HrEvaluationCampaign campaign) throws Exception {
		// Step 1: Find the campaign by name
		Optional<HrEvaluationCampaign> existingOptional = repository.findByName(campaign.getName());

		if (existingOptional.isEmpty()) {
			throw new RuntimeException("Campaign with name '" + campaign.getName() + "' not found.");
		}

		HrEvaluationCampaign existing = existingOptional.get();

		// Step 2: Delete the campaign
		repository.delete(existing);

		// Step 3: Return the deleted campaign (optional)
		return existing;
	}

	@Override
	public String removeEvaluationCampaign(String campaignId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<HrEvaluationCampaign> viewEvaluationCampaignList(HrEvaluationCampaign criteria) throws Exception {
		return repository.findAll();
	}

}
