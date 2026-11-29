package com.verideal.app.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.verideal.app.data.model.*
import com.verideal.app.data.sample.SampleData
import java.io.File

class LocalPersistenceManager(private val context: Context) {
    private val gson = Gson()
    private val baseDir = File(context.filesDir, "verideal_data").apply { mkdirs() }

    private val orgFile = File(baseDir, "organization.json")
    private val skillsFile = File(baseDir, "skills.json")
    private val certsFile = File(baseDir, "certifications.json")
    private val caseStudiesFile = File(baseDir, "case_studies.json")
    private val serviceBlocksFile = File(baseDir, "service_blocks.json")
    private val proposalsFile = File(baseDir, "proposals.json")
    private val buyerProjectsFile = File(baseDir, "buyer_projects.json")
    private val userProfileFile = File(baseDir, "user_profile.json")

    // --- Organization Profile ---
    fun loadOrganization(): Organization {
        return try {
            if (orgFile.exists()) {
                gson.fromJson(orgFile.readText(), Organization::class.java)
            } else {
                saveOrganization(SampleData.PixelCraftOrg)
                SampleData.PixelCraftOrg
            }
        } catch (e: Exception) {
            SampleData.PixelCraftOrg
        }
    }

    fun saveOrganization(org: Organization) {
        try {
            orgFile.writeText(gson.toJson(org))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Skills ---
    fun loadSkills(): List<SkillItem> {
        return try {
            if (skillsFile.exists()) {
                val type = object : TypeToken<List<SkillItem>>() {}.type
                gson.fromJson(skillsFile.readText(), type) ?: SampleData.InitialSkills
            } else {
                saveSkills(SampleData.InitialSkills)
                SampleData.InitialSkills
            }
        } catch (e: Exception) {
            SampleData.InitialSkills
        }
    }

    fun saveSkills(skills: List<SkillItem>) {
        try {
            skillsFile.writeText(gson.toJson(skills))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Certifications ---
    fun loadCertifications(): List<CertificationItem> {
        return try {
            if (certsFile.exists()) {
                val type = object : TypeToken<List<CertificationItem>>() {}.type
                gson.fromJson(certsFile.readText(), type) ?: SampleData.InitialCertifications
            } else {
                saveCertifications(SampleData.InitialCertifications)
                SampleData.InitialCertifications
            }
        } catch (e: Exception) {
            SampleData.InitialCertifications
        }
    }

    fun saveCertifications(certs: List<CertificationItem>) {
        try {
            certsFile.writeText(gson.toJson(certs))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Case Studies ---
    fun loadCaseStudies(): List<CaseStudy> {
        return try {
            if (caseStudiesFile.exists()) {
                val type = object : TypeToken<List<CaseStudy>>() {}.type
                gson.fromJson(caseStudiesFile.readText(), type) ?: SampleData.InitialCaseStudies
            } else {
                saveCaseStudies(SampleData.InitialCaseStudies)
                SampleData.InitialCaseStudies
            }
        } catch (e: Exception) {
            SampleData.InitialCaseStudies
        }
    }

    fun saveCaseStudies(caseStudies: List<CaseStudy>) {
        try {
            caseStudiesFile.writeText(gson.toJson(caseStudies))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Service Blocks ---
    fun loadServiceBlocks(): List<ServiceBlock> {
        return try {
            if (serviceBlocksFile.exists()) {
                val type = object : TypeToken<List<ServiceBlock>>() {}.type
                gson.fromJson(serviceBlocksFile.readText(), type) ?: SampleData.ServiceBlocks
            } else {
                saveServiceBlocks(SampleData.ServiceBlocks)
                SampleData.ServiceBlocks
            }
        } catch (e: Exception) {
            SampleData.ServiceBlocks
        }
    }

    fun saveServiceBlocks(blocks: List<ServiceBlock>) {
        try {
            serviceBlocksFile.writeText(gson.toJson(blocks))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Proposals ---
    fun loadProposals(): List<Proposal> {
        return try {
            if (proposalsFile.exists()) {
                val type = object : TypeToken<List<Proposal>>() {}.type
                gson.fromJson(proposalsFile.readText(), type) ?: SampleData.ActiveProposals
            } else {
                saveProposals(SampleData.ActiveProposals)
                SampleData.ActiveProposals
            }
        } catch (e: Exception) {
            SampleData.ActiveProposals
        }
    }

    fun saveProposals(proposals: List<Proposal>) {
        try {
            proposalsFile.writeText(gson.toJson(proposals))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- Buyer Projects ---
    fun loadBuyerProjects(defaultList: List<BuyerProject>): List<BuyerProject> {
        return try {
            if (buyerProjectsFile.exists()) {
                val type = object : TypeToken<List<BuyerProject>>() {}.type
                val loaded: List<BuyerProject>? = gson.fromJson(buyerProjectsFile.readText(), type)
                if (loaded.isNullOrEmpty()) {
                    saveBuyerProjects(defaultList)
                    defaultList
                } else {
                    val loadedIds = loaded.map { it.id }.toSet()
                    val missingDefaults = defaultList.filter { it.id !in loadedIds }
                    loaded + missingDefaults
                }
            } else {
                saveBuyerProjects(defaultList)
                defaultList
            }
        } catch (e: Exception) {
            defaultList
        }
    }

    fun saveBuyerProjects(projects: List<BuyerProject>) {
        try {
            buyerProjectsFile.writeText(gson.toJson(projects))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // --- User Profile & Session ---
    fun loadUserProfile(): UserProfile? {
        return try {
            if (userProfileFile.exists()) {
                gson.fromJson(userProfileFile.readText(), UserProfile::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun saveUserProfile(profile: UserProfile?) {
        try {
            if (profile != null) {
                userProfileFile.writeText(gson.toJson(profile))
            } else if (userProfileFile.exists()) {
                userProfileFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearUserProfile() {
        try {
            if (userProfileFile.exists()) {
                userProfileFile.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearAllData() {
        try {
            if (orgFile.exists()) orgFile.delete()
            if (skillsFile.exists()) skillsFile.delete()
            if (certsFile.exists()) certsFile.delete()
            if (caseStudiesFile.exists()) caseStudiesFile.delete()
            if (serviceBlocksFile.exists()) serviceBlocksFile.delete()
            if (proposalsFile.exists()) proposalsFile.delete()
            if (buyerProjectsFile.exists()) buyerProjectsFile.delete()
            if (userProfileFile.exists()) userProfileFile.delete()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
