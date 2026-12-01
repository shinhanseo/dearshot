package com.hanseo.dearshot.ui.camera.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.hanseo.dearshot.R
import com.hanseo.dearshot.ui.camera.TemplateSceneSelectionState

private val SceneAccent = Color(0xFF783F4A)

@Composable
fun CameraTemplateSceneSelector(
    state: TemplateSceneSelectionState,
    onSceneSelected: (String) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedScene = state.scenes.find { it.key == state.selectedKey }
    val colors = MaterialTheme.colorScheme
    val canSelect = !state.isLoading && state.scenes.isNotEmpty()
    val isOpen = expanded && canSelect
    val chevronRotation by animateFloatAsState(
        targetValue = if (isOpen) 180f else 0f,
        label = "sceneSelectorChevron",
    )

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, if (isOpen) SceneAccent.copy(alpha = 0.32f) else colors.surfaceVariant),
    ) {
        Column {
            Surface(
                onClick = { expanded = !expanded },
                enabled = canSelect,
                color = SceneAccent.copy(alpha = 0.04f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.template_selection_location_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = selectedScene?.displayName
                                ?: stringResource(R.string.template_selection_choose_scene),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Box(
                        modifier = Modifier.size(32.dp)
                            .background(SceneAccent.copy(alpha = 0.09f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_camera_expand_more),
                            contentDescription = stringResource(R.string.template_selection_change_location),
                            modifier = Modifier.size(20.dp).rotate(chevronRotation),
                            tint = SceneAccent,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = colors.surfaceVariant,
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 210.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        items(state.scenes, key = { it.key }) { scene ->
                            val isSelected = scene.key == state.selectedKey
                            Surface(
                                onClick = {
                                    expanded = false
                                    onSceneSelected(scene.key)
                                },
                                modifier = Modifier.fillMaxWidth().semantics {
                                    selected = isSelected
                                    role = Role.RadioButton
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) SceneAccent.copy(alpha = 0.09f)
                                    else Color.Transparent,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier.size(16.dp).border(
                                            width = 1.dp,
                                            color = if (isSelected) SceneAccent else colors.onSurfaceVariant,
                                            shape = CircleShape,
                                        ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (isSelected) {
                                            Box(Modifier.size(7.dp).background(SceneAccent, CircleShape))
                                        }
                                    }
                                    Text(
                                        text = scene.displayName,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) SceneAccent else colors.onSurface,
                                    )
                                    Text(
                                        text = stringResource(R.string.template_selection_location_count, scene.templateCount),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
