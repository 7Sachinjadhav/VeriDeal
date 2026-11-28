package com.verideal.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.verideal.app.data.model.*
import com.verideal.app.data.repository.AppRepository
import com.verideal.app.data.sample.SampleData
import com.verideal.app.util.RequirementMatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class BuyerDiscoveryViewModel(private val repository: AppRepository) : ViewModel() {

    // Default buyer requirement prompt from Hackfest statement
    var requirementQuery = MutableStateFlow("Build a shopping application using Flutter, with payment integration, push notifications and cloud hosting.")
    
    private val _matchResult = MutableStateFlow<RequirementMatchResult?>(null)
    val matchResult = _matchResult.asStateFlow()

    private val _searchFilter = MutableStateFlow("")
    val searchFilter = _searchFilter.asStateFlow()

    // Agencies catalog (PixelCraft Studios and partner agencies)
    val agencies = listOf(
        repository.organization.value,
        Organization(
            id = "org_cloudscale_02",
            name = "CloudScale Tech Solutions",
            tagline = "Enterprise Cloud & DevOps Architecture",
            industry = "Cloud Infrastructure & SRE",
            size = "50-100 Engineers",
            location = "Seattle, WA",
            website = "https://cloudscale.io",
            type = WorkspaceType.PROVIDER,
            isVerified = true,
            trustScore = 91
        ),
        Organization(
            id = "org_appforge_03",
            name = "AppForge Mobile Labs",
            tagline = "iOS & Android Consumer Experience",
            industry = "Mobile Engineering",
            size = "15-25 Engineers",
            location = "Austin, TX",
            website = "https://appforge.dev",
            type = WorkspaceType.PROVIDER,
            isVerified = false,
            trustScore = 84
        )
    )

    init {
        runMatching()
    }

    fun onQueryChanged(newQuery: String) {
        requirementQuery.value = newQuery
        runMatching()
    }

    fun onFilterChanged(filter: String) {
        _searchFilter.value = filter
    }

    fun runMatching() {
        val result = RequirementMatcher.matchRequirements(
            query = requirementQuery.value,
            agency = repository.organization.value,
            agencySkills = repository.skills.value,
            agencyServiceBlocks = repository.serviceBlocks.value,
            agencyCaseStudies = repository.caseStudies.value
        )
        _matchResult.value = result
    }
}
