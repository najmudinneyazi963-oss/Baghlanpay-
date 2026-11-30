package com.example.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PromoBannerEntity
import com.example.model.BannerActionType
import com.example.model.BannerInternalDestination
import com.example.model.BannerPlacement
import com.example.model.BannerPolicy
import com.example.model.BannerPresetDrawable
import com.example.model.BannerScheduleStatus
import com.example.model.BannerStyleMode
import com.example.model.SampleCatalog
import com.example.model.TrackingCodeGenerator
import com.example.ui.components.BannerMediaImportResult
import com.example.ui.components.importBannerMediaFromUri
import com.example.ui.components.loadSampledSlipBitmap
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import com.example.viewmodel.AdminUiState

private enum class AdminBannerFilter(val titleFa: String) {
    ALL("همه بنرها"),
    LIVE("در حال نمایش"),
    VIDEO("ویدیویی"),
    INACTIVE("غیرفعال / منقضی")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBannersSection(
    state: AdminUiState,
    onUpsertBanner: (PromoBannerEntity) -> Unit,
    onToggleBannerActive: (Long) -> Unit,
    onMoveBannerOrder: (Long, Boolean) -> Unit,
    onDeleteBanner: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalBaghlanColors.current
    var filter by remember { mutableStateOf(AdminBannerFilter.ALL) }
    var editingBanner by remember { mutableStateOf<PromoBannerEntity?>(null) }

    val orderedBanners = remember(state.banners, state.searchQuery, filter) {
        val now = System.currentTimeMillis()
        state.banners
            .sortedWith(compareBy<PromoBannerEntity> { it.displayOrder }.thenBy { it.id })
            .filter { banner ->
                val matchesSearch = state.searchQuery.isBlank() ||
                    banner.title.contains(state.searchQuery, ignoreCase = true) ||
                    banner.subtitle.contains(state.searchQuery, ignoreCase = true)
                val status = BannerPolicy.scheduleStatus(banner, now)
                val matchesFilter = when (filter) {
                    AdminBannerFilter.ALL -> true
                    AdminBannerFilter.LIVE -> status == BannerScheduleStatus.LIVE
                    AdminBannerFilter.VIDEO -> BannerPolicy.parseStyleMode(banner.styleMode) == BannerStyleMode.VIDEO
                    AdminBannerFilter.INACTIVE -> status != BannerScheduleStatus.LIVE
                }
                matchesSearch && matchesFilter
            }
    }

    val liveCount = remember(state.banners) {
        val now = System.currentTimeMillis()
        state.banners.count { BannerPolicy.scheduleStatus(it, now) == BannerScheduleStatus.LIVE }
    }
    val totalClicks = remember(state.banners) { state.banners.sumOf { it.clickCount } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "مدیریت بنرهای تبلیغاتی",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "آپلود عکس یا ویدیو، ترتیب اسلایدر و زمان‌بندی نمایش",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        val nextOrder = (state.banners.maxOfOrNull { it.displayOrder } ?: 0) + 1
                        editingBanner = PromoBannerEntity(
                            title = "",
                            subtitle = "",
                            badgeText = "پیشنهاد ویژه",
                            ctaLabel = "مشاهده",
                            styleMode = BannerStyleMode.HYBRID_CTA.name,
                            presetDrawableKey = BannerPresetDrawable.INTERNET_PROMO.key,
                            displayOrder = nextOrder,
                            isActive = true
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("admin_add_banner_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("بنر جدید")
                }
            }
        }

        // Summary KPI Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BannerStatTile(
                    label = "اسلایدهای فعال",
                    value = "$liveCount از ${BannerPolicy.MAX_ACTIVE_SLIDES} اسلاید",
                    container = ext.successContainer,
                    contentColor = ext.onSuccessContainer,
                    modifier = Modifier.weight(1f)
                )
                BannerStatTile(
                    label = "کل بنرها",
                    value = "${state.banners.size} بنر",
                    container = ext.infoContainer,
                    contentColor = ext.info,
                    modifier = Modifier.weight(1f)
                )
                BannerStatTile(
                    label = "کلیک کاربران",
                    value = "$totalClicks کلیک",
                    container = ext.goldContainer,
                    contentColor = ext.onGoldContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminBannerFilter.entries.forEach { itemFilter ->
                    FilterChip(
                        selected = filter == itemFilter,
                        onClick = { filter = itemFilter },
                        label = { Text(itemFilter.titleFa) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }

        itemsIndexed(orderedBanners, key = { _, b -> b.id }) { index, banner ->
            val styleMode = BannerPolicy.parseStyleMode(banner.styleMode)
            val placement = BannerPolicy.parsePlacement(banner.placement)
            val scheduleStatus = BannerPolicy.scheduleStatus(banner)
            val preset = BannerPresetDrawable.fromKey(banner.presetDrawableKey)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_banner_card_${banner.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, ext.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Thumbnail preview
                        Box(
                            modifier = Modifier
                                .size(width = 104.dp, height = 64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            val bmp = remember(banner.localMediaPath) {
                                if (banner.localMediaPath.isNotBlank() && styleMode != BannerStyleMode.VIDEO) {
                                    loadSampledSlipBitmap(banner.localMediaPath, maxDimensionPx = 420)
                                } else null
                            }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = banner.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = preset.drawableRes),
                                    contentDescription = banner.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            if (styleMode == BannerStyleMode.VIDEO) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.35f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayCircle,
                                        contentDescription = "ویدیو",
                                        tint = GoldSecondary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(4.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color.Black.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = "#${banner.displayOrder}",
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = banner.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Switch(
                            checked = banner.isActive,
                            onCheckedChange = { onToggleBannerActive(banner.id) },
                            modifier = Modifier.testTag("admin_banner_switch_${banner.id}")
                        )
                    }

                    // Status + Mode + Placement Pills
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val (statusBg, statusFg) = when (scheduleStatus) {
                            BannerScheduleStatus.LIVE -> ext.successContainer to ext.onSuccessContainer
                            BannerScheduleStatus.SCHEDULED -> ext.warningContainer to ext.warning
                            BannerScheduleStatus.EXPIRED -> ext.errorContainerSoft to ext.errorSoft
                            BannerScheduleStatus.DISABLED -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        SmallTagPill(scheduleStatus.titleFa, statusBg, statusFg)
                        SmallTagPill(styleMode.titleFa, ext.infoContainer, ext.info)
                        SmallTagPill(placement.titleFa, ext.goldContainer, ext.onGoldContainer)
                        SmallTagPill("${banner.clickCount} کلیک", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    // Schedule & Action Destination Summary
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "مقصد: ${BannerPolicy.actionSummaryFa(banner)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val startLabel = TrackingCodeGenerator.formatJalaliDate(banner.startDateMillis)
                        val endLabel = TrackingCodeGenerator.formatJalaliDate(banner.endDateMillis)
                        Text(
                            text = "بازه نمایش: از $startLabel تا $endLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(color = ext.cardBorder)

                    // Order & Edit/Delete Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = { onMoveBannerOrder(banner.id, true) },
                                enabled = index > 0
                            ) {
                                Icon(Icons.Default.ArrowUpward, contentDescription = "انتقال به بالا")
                            }
                            IconButton(
                                onClick = { onMoveBannerOrder(banner.id, false) },
                                enabled = index < orderedBanners.lastIndex
                            ) {
                                Icon(Icons.Default.ArrowDownward, contentDescription = "انتقال به پایین")
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { editingBanner = banner },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("ویرایش")
                            }
                            IconButton(
                                onClick = { onDeleteBanner(banner.id) },
                                modifier = Modifier.testTag("admin_delete_banner_${banner.id}")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "حذف بنر",
                                    tint = ext.errorSoft
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    editingBanner?.let { initial ->
        BannerEditorModalSheet(
            initial = initial,
            state = state,
            onDismiss = { editingBanner = null },
            onSave = { saved ->
                onUpsertBanner(saved)
                editingBanner = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BannerEditorModalSheet(
    initial: PromoBannerEntity,
    state: AdminUiState,
    onDismiss: () -> Unit,
    onSave: (PromoBannerEntity) -> Unit
) {
    val context = LocalContext.current
    val ext = LocalBaghlanColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf(initial.title) }
    var subtitle by remember { mutableStateOf(initial.subtitle) }
    var badgeText by remember { mutableStateOf(initial.badgeText) }
    var ctaLabel by remember { mutableStateOf(initial.ctaLabel.ifBlank { "همین حالا بخر" }) }
    var styleMode by remember { mutableStateOf(BannerPolicy.parseStyleMode(initial.styleMode)) }
    var presetDrawable by remember { mutableStateOf(BannerPresetDrawable.fromKey(initial.presetDrawableKey)) }
    var localMediaPath by remember { mutableStateOf(initial.localMediaPath) }
    var videoDurationSec by remember { mutableIntStateOf(initial.videoDurationSec.coerceIn(10, 20)) }
    var actionType by remember { mutableStateOf(BannerPolicy.parseActionType(initial.actionType)) }
    var actionTarget by remember { mutableStateOf(initial.actionTarget) }
    var placement by remember { mutableStateOf(BannerPolicy.parsePlacement(initial.placement)) }
    var displayOrder by remember { mutableIntStateOf(initial.displayOrder.coerceAtLeast(1)) }
    var startMillis by remember { mutableLongStateOf(initial.startDateMillis) }
    var endMillis by remember { mutableLongStateOf(initial.endDateMillis) }
    var isActive by remember { mutableStateOf(initial.isActive) }
    var mediaError by remember { mutableStateOf<String?>(null) }
    var showTargetDropdown by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val res = importBannerMediaFromUri(context, uri, expectVideo = false)) {
                is BannerMediaImportResult.Success -> {
                    localMediaPath = res.localPath
                    mediaError = null
                }
                is BannerMediaImportResult.Error -> mediaError = res.messageFa
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val res = importBannerMediaFromUri(context, uri, expectVideo = true)) {
                is BannerMediaImportResult.Success -> {
                    localMediaPath = res.localPath
                    mediaError = null
                }
                is BannerMediaImportResult.Error -> mediaError = res.messageFa
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = if (initial.id == 0L) "ایجاد بنر تبلیغاتی جدید" else "ویرایش بنر تبلیغاتی",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // 1. Banner Style Mode
            Text("حالت بنر", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerStyleMode.entries.forEach { mode ->
                    FilterChip(
                        selected = styleMode == mode,
                        onClick = {
                            styleMode = mode
                            mediaError = null
                        },
                        label = { Text(mode.titleFa) }
                    )
                }
            }

            // 2. Upload Image / Video + Curated Preset Templates
            Text("محتوای بصری (آپلود یا انتخاب قالب آماده)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (styleMode == BannerStyleMode.VIDEO) {
                    OutlinedButton(
                        onClick = {
                            videoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("آپلود ویدیو (۱۰–۲۰ ثانیه)")
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("آپلود عکس بنر")
                    }
                }

                if (localMediaPath.isNotBlank()) {
                    OutlinedButton(
                        onClick = { localMediaPath = "" },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("حذف فایل")
                    }
                }
            }

            if (localMediaPath.isNotBlank()) {
                Text(
                    text = "فایل آپلودشده: ${localMediaPath.substringAfterLast('/')}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.success
                )
            }
            mediaError?.let { err ->
                Text(text = err, style = MaterialTheme.typography.labelSmall, color = ext.errorSoft)
            }

            // Preset 16:9 Drawables
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerPresetDrawable.entries.forEach { preset ->
                    val selected = presetDrawable == preset
                    Surface(
                        modifier = Modifier
                            .size(width = 110.dp, height = 62.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { presetDrawable = preset },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            if (selected) 2.5.dp else 1.dp,
                            if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder
                        )
                    ) {
                        Image(
                            painter = painterResource(id = preset.drawableRes),
                            contentDescription = preset.titleFa,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            if (styleMode == BannerStyleMode.VIDEO) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("مدت ویدیو:", style = MaterialTheme.typography.labelMedium)
                    listOf(10, 15, 20).forEach { sec ->
                        FilterChip(
                            selected = videoDurationSec == sec,
                            onClick = { videoDurationSec = sec },
                            label = { Text("$sec ثانیه") }
                        )
                    }
                }
            }

            // 3. Text & CTA
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان تبلیغاتی روی بنر *") },
                placeholder = { Text("مثال: ۵۰٪ تخفیف بسته اینترنت") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("توضیح کوتاه") },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = badgeText,
                    onValueChange = { badgeText = it },
                    label = { Text("برچسب") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (styleMode != BannerStyleMode.SIMPLE_IMAGE) {
                    OutlinedTextField(
                        value = ctaLabel,
                        onValueChange = { ctaLabel = it },
                        label = { Text("متن دکمه فراخوان") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Destination Link (Product / Internal Screen / External URL)
            Text("لینک مقصد هنگام کلیک", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerActionType.entries.forEach { type ->
                    FilterChip(
                        selected = actionType == type,
                        onClick = {
                            actionType = type
                            actionTarget = when (type) {
                                BannerActionType.PRODUCT -> SampleCatalog.digitalProducts.firstOrNull()?.id.orEmpty()
                                BannerActionType.INTERNAL_SCREEN -> BannerInternalDestination.TRANSFER.code
                                BannerActionType.EXTERNAL_URL -> "https://baghlanpay.app"
                            }
                        },
                        label = { Text(type.titleFa) }
                    )
                }
            }

            when (actionType) {
                BannerActionType.PRODUCT -> {
                    val selectedProd = SampleCatalog.digitalProducts.firstOrNull { it.id == actionTarget }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showTargetDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(selectedProd?.titleFa ?: "انتخاب محصول دیجیتال")
                        }
                        DropdownMenu(
                            expanded = showTargetDropdown,
                            onDismissRequest = { showTargetDropdown = false }
                        ) {
                            SampleCatalog.digitalProducts.forEach { prod ->
                                DropdownMenuItem(
                                    text = { Text("${prod.titleFa} (${prod.operatorName})") },
                                    onClick = {
                                        actionTarget = prod.id
                                        showTargetDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
                BannerActionType.INTERNAL_SCREEN -> {
                    val selectedDest = BannerInternalDestination.entries.firstOrNull { it.code == actionTarget }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showTargetDropdown = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(selectedDest?.titleFa ?: "انتخاب صفحه داخلی")
                        }
                        DropdownMenu(
                            expanded = showTargetDropdown,
                            onDismissRequest = { showTargetDropdown = false }
                        ) {
                            BannerInternalDestination.entries.forEach { dest ->
                                DropdownMenuItem(
                                    text = { Text(dest.titleFa) },
                                    onClick = {
                                        actionTarget = dest.code
                                        showTargetDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
                BannerActionType.EXTERNAL_URL -> {
                    OutlinedTextField(
                        value = actionTarget,
                        onValueChange = { actionTarget = it },
                        label = { Text("آدرس لینک خارجی (URL)") },
                        placeholder = { Text("https://baghlanpay.app/promo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 5. Placement Selection
            Text("انتخاب صفحه نمایش", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BannerPlacement.entries.forEach { p ->
                    FilterChip(
                        selected = placement == p,
                        onClick = { placement = p },
                        label = { Text(p.titleFa) }
                    )
                }
            }

            // 6. Display Order & Start/End Date Scheduling
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("ترتیب نمایش در اسلایدر:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { if (displayOrder > 1) displayOrder-- },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("-") }
                    Text("#$displayOrder", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { if (displayOrder < 20) displayOrder++ },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("+") }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("تاریخ شروع و پایان نمایش:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "شروع: ${TrackingCodeGenerator.formatJalaliDate(startMillis)} • پایان: ${TrackingCodeGenerator.formatJalaliDate(endMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val now = System.currentTimeMillis()
                val dayMs = 24L * 3600_000L
                FilterChip(
                    selected = startMillis == 0L && endMillis == 0L,
                    onClick = { startMillis = 0L; endMillis = 0L },
                    label = { Text("همیشگی") }
                )
                FilterChip(
                    selected = endMillis > now && (endMillis - now) <= 8L * dayMs,
                    onClick = { startMillis = now - 60_000L; endMillis = now + 7L * dayMs },
                    label = { Text("۷ روز آینده") }
                )
                FilterChip(
                    selected = endMillis > now + 8L * dayMs,
                    onClick = { startMillis = now - 60_000L; endMillis = now + 30L * dayMs },
                    label = { Text("۳۰ روز آینده") }
                )
                FilterChip(
                    selected = startMillis > now,
                    onClick = { startMillis = now + dayMs; endMillis = now + 15L * dayMs },
                    label = { Text("شروع از فردا") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("وضعیت فعال بودن بنر", fontWeight = FontWeight.Bold)
                Switch(checked = isActive, onCheckedChange = { isActive = it })
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            initial.copy(
                                title = title.trim(),
                                subtitle = subtitle.trim(),
                                badgeText = badgeText.trim(),
                                ctaLabel = if (styleMode == BannerStyleMode.SIMPLE_IMAGE) "" else ctaLabel.trim(),
                                styleMode = styleMode.name,
                                presetDrawableKey = presetDrawable.key,
                                localMediaPath = localMediaPath,
                                videoDurationSec = videoDurationSec,
                                actionType = actionType.name,
                                actionTarget = actionTarget.trim(),
                                placement = placement.name,
                                displayOrder = displayOrder,
                                startDateMillis = startMillis,
                                endDateMillis = endMillis,
                                isActive = isActive
                            )
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("admin_save_banner_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("ذخیره و انتشار بنر", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BannerStatTile(
    label: String,
    value: String,
    container: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = container
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = contentColor.copy(alpha = 0.85f))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = contentColor)
        }
    }
}

@Composable
private fun SmallTagPill(
    text: String,
    bg: Color,
    fg: Color
) {
    Surface(shape = RoundedCornerShape(8.dp), color = bg) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
