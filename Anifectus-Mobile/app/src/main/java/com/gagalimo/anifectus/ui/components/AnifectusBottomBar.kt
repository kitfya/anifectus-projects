package com.gagalimo.anifectus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gagalimo.anifectus.ui.theme.BorderSoft
import com.gagalimo.anifectus.ui.theme.PrimaryColor
import com.gagalimo.anifectus.ui.theme.TextTertiary

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", "Home", Icons.Default.Home)
    object Catalog : BottomNavItem("catalog", "Katalog", Icons.Default.Search)
    object Spk : BottomNavItem("spk", "Match Paw", Icons.Default.AutoAwesome)
    object Adoptions : BottomNavItem("adoptions", "Adopsi", Icons.AutoMirrored.Filled.Assignment)
    object MyAnimals : BottomNavItem("my_animals", "Hewan Saya", Icons.Default.Pets)
    object Forum : BottomNavItem("forum", "Forum", Icons.AutoMirrored.Filled.Chat)
    object Profile : BottomNavItem("profile", "Profil", Icons.Default.Person)
}

@Composable
fun AnifectusBottomBar(
    currentRoute: String?,
    userRole: String?,
    onNavigate: (String) -> Unit
) {
    val items = if (userRole == "pet_owner") {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.MyAnimals,
            BottomNavItem.Adoptions,
            BottomNavItem.Forum,
            BottomNavItem.Profile
        )
    } else {
        listOf(
            BottomNavItem.Home,
            BottomNavItem.Catalog,
            BottomNavItem.Spk,
            BottomNavItem.Adoptions,
            BottomNavItem.Forum,
            BottomNavItem.Profile
        )
    }

    Surface(
        color = Color.White.copy(alpha = 0.97f),
        shadowElevation = 18.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = BorderSoft, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    val isCenter = item.route == "spk"

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onNavigate(item.route) }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isCenter) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = CircleShape,
                                        spotColor = PrimaryColor.copy(alpha = 0.45f),
                                        ambientColor = PrimaryColor.copy(alpha = 0.25f)
                                    )
                                    .clip(CircleShape)
                                    .background(PrimaryColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.title,
                                tint = if (selected) PrimaryColor else TextTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = item.title,
                            fontSize = 10.sp,
                            fontWeight = if (selected || isCenter) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected || isCenter) PrimaryColor else TextTertiary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
