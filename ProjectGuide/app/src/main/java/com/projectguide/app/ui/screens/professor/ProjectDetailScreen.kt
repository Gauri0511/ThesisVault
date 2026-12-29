package com.projectguide.app.ui.screens.professor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.projectguide.app.data.model.Project
import com.projectguide.app.ui.components.CommonComponents
import com.projectguide.app.utils.DateUtils

@Composable
fun OverviewCard(
    project: Project,
    modifier: Modifier = Modifier
) {
    // OverviewCard without displaying description under Team members
    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Added " + DateUtils.formatDate(project.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            CommonComponents.CountdownBadge(project = project)
        }

        Spacer(modifier = Modifier.height(16.dp))

        CommonComponents.SectionHeader(
            title = "Team (${project.memberEmails.size})"
        )

        Spacer(modifier = Modifier.height(10.dp))

        CommonComponents.MemberChips(
            members = project.memberDisplayNames
        )
    }
}
