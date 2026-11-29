package com.verideal.app.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.verideal.app.data.model.Organization
import com.verideal.app.data.model.WorkspaceType
import com.verideal.app.data.sample.SampleData

class WorkspaceStateManager {
    var currentWorkspace by mutableStateOf(WorkspaceType.PROVIDER)
        private set

    var currentOrg by mutableStateOf<Organization>(SampleData.PixelCraftOrg)
        private set

    fun setOrganization(org: Organization) {
        currentOrg = org
        currentWorkspace = org.type
    }

    fun toggleWorkspace(activeProviderOrg: Organization? = null) {
        if (currentWorkspace == WorkspaceType.PROVIDER) {
            currentWorkspace = WorkspaceType.BUYER
            currentOrg = SampleData.FreshMartOrg
        } else {
            currentWorkspace = WorkspaceType.PROVIDER
            currentOrg = activeProviderOrg ?: SampleData.PixelCraftOrg
        }
    }

    fun switchTo(type: WorkspaceType, org: Organization? = null) {
        currentWorkspace = type
        if (org != null) {
            currentOrg = org
        } else {
            currentOrg = if (type == WorkspaceType.PROVIDER) SampleData.PixelCraftOrg else SampleData.FreshMartOrg
        }
    }
}
