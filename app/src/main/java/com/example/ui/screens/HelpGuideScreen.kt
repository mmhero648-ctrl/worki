package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StepGuideBadgeRow
import com.example.ui.components.TaskyarDivider
import com.example.ui.components.TaskyarFilterPill
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.state.LocalAppSettings
import com.example.ui.theme.TaskyarRadius
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme
import com.example.ui.theme.tabularNums

private enum class HelpCategory(val labelFa: String) {
    ALL("همه"),
    START("شروع سریع"),
    ROLES("نقش‌ها"),
    WORKFLOW("ثبت و کشف"),
    TRUST("وضعیت و ایمنی"),
    SETTINGS("اقتصاد و تنظیمات")
}

private data class HelpGuideTopic(
    val id: String,
    val category: HelpCategory,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val badge: String? = null,
    val summary: String,
    val steps: List<String>
)

private val TaskyarHelpTopics: List<HelpGuideTopic> = listOf(
    HelpGuideTopic(
        id = "overview",
        category = HelpCategory.START,
        icon = Icons.Rounded.Home,
        title = "ورکی چطور کار می‌کند؟",
        subtitle = "آشنایی با ۴ بخش اصلی برنامه",
        badge = "شروع",
        summary = "ورکی یک بازار دو‌طرفه با «یک حساب و دو نقش» است. هر کاربر می‌تواند هم کار بسپارد و هم از انجام کار دیگران درآمد خالص داشته باشد.",
        steps = listOf(
            "فضای کارفرما: منوی اختصاصی شامل میز کار (خط جریان تعامل)، سپردن کار، اقتصاد و پایلوت، و پروفایل است.",
            "فضای مجری: منوی اختصاصی شامل کارهای من (ساعت کاری فعال)، کشف کار (نمودار تعاملی دستمزد ساعتی)، درآمد و سابقه، و پروفایل است.",
            "جابه‌جایی نقش: از تب پروفایل می‌توانید بین دو نقش جابه‌جا شوید؛ منو و چیدمان کل برنامه بلافاصله تغییر می‌کند.",
            "قانون مستقل: در هر دو نقش، وضعیت اجرا، وضعیت پول و اختلاف به‌صورت کاملاً جداگانه ثبت و پیگیری می‌شوند."
        )
    ),
    HelpGuideTopic(
        id = "roles",
        category = HelpCategory.ROLES,
        icon = Icons.Rounded.SwapHoriz,
        title = "جابه‌جایی بین نقش کارفرما و مجری",
        subtitle = "دو فضای کاری کاملاً متمایز در یک حساب",
        summary = "تغییر نقش حساب باعث تغییر کامل منوی پایین، صفحهٔ خانه، ابزارها و اولویت‌ها می‌شود، اما هر دو سابقهٔ پرداخت و اجرا همیشه مستقل باقی می‌مانند.",
        steps = listOf(
            "از تب پروفایل می‌توانید بین «کارفرما» و «مجری» جابه‌جا شوید؛ انتخاب شما روی دستگاه ذخیره می‌شود.",
            "در حالت کارفرما: میز کار با خط جریان تعاملی، سپردن کار ۳ مرحله‌ای و تب مستقل اقتصاد و پایلوت فعال می‌شوند.",
            "در حالت مجری: داشبورد کارهای من با ساعت کاری فعال، کشف کار با جدول زمانی دستمزد ساعتی و تب مستقل درآمد فعال می‌شوند.",
            "هر زمان به بخش‌های مشترک (جزئیات پرونده، تنظیمات و راهنما) دسترسی مستقیم خواهید داشت."
        )
    ),
    HelpGuideTopic(
        id = "create_wizard",
        category = HelpCategory.WORKFLOW,
        icon = Icons.Rounded.AddTask,
        title = "ثبت کار در ویزارد ۳ مرحله‌ای",
        subtitle = "از انتخاب قالب تا توافق‌نامهٔ قابل کپی",
        steps = listOf(
            "گام ۱ (تعریف و AI): یک قالب آماده (فایل فروش، بازدید شعب، کاتالوگ ترکیبی) انتخاب کنید یا توضیح خود را با دستیار هوشمند مرتب کنید.",
            "گام ۲ (زمان و بودجه): مهلت، دستمزد، مخارج عبوری، هزینهٔ شخصی و تصویر زندهٔ مالی (خالص ساعتی و کارمزد ۱۲٪) را ببینید.",
            "گام ۳ (توافق و ریسک): ورودی‌ها، معیار پذیرش، موارد بیرون از تعهد، سطح ریسک و پیش‌نمایش توافق‌نامهٔ نسخهٔ ۱ را بررسی و ثبت کنید."
        ),
        summary = "هر کار از ابتدا با یک توافق شفاف و نسخه‌دار ساخته می‌شود تا ابهام مالی یا اختلاف بعدی به حداقل برسد."
    ),
    HelpGuideTopic(
        id = "discover",
        category = HelpCategory.WORKFLOW,
        icon = Icons.Rounded.Work,
        title = "کشف کار، کف ساعتی و سهمیهٔ تازه‌وارد",
        subtitle = "پذیرش، سؤال شفاف‌سازی یا رد اختیاری",
        summary = "کارت‌های کشف کار تنها اجرت خام را نشان نمی‌دهند؛ کارمزد، هزینهٔ شخصی و خالص ساعتی پیش از تصمیم نمایش داده می‌شوند.",
        steps = listOf(
            "با نوار «تا چه ساعتی وقت داری؟» و فیلتر مسیر (آنلاین، حضوری، ترکیبی) لیست را محدود کنید.",
            "کارت‌هایی که خالص ساعتی آن‌ها برابر یا بالاتر از کف درآمد پروفایل شماست با نشان هم‌تراز مشخص می‌شوند.",
            "از تنظیمات می‌توانید گزینهٔ «باز کردن خودکار اقتصاد هر فرصت» را روشن کنید تا جزئیات مالی همیشه باز باشد.",
            "اگر فرصتی مناسب نیست، با دکمهٔ رد می‌توانید دلیل اختیاری (اجرت کم، شرح مبهم، مسیر، زمان) را ثبت کنید."
        )
    ),
    HelpGuideTopic(
        id = "independent_status",
        category = HelpCategory.TRUST,
        icon = Icons.Rounded.Shield,
        title = "چرا اجرا، پول و اختلاف مستقل هستند؟",
        subtitle = "قانون کلیدی اعتماد در ورکی",
        badge = "مهم",
        summary = "در ورکی ثبت تحویل هرگز به‌معنای واریز تأییدشده نیست و اختلاف روی یک شعبه، دستمزد سایر شعب سالم را قفل نمی‌کند.",
        steps = listOf(
            "وضعیت اجرا: پیش‌نویس ← انتشار ← آمادهٔ شروع ← در حال اجرا ← تحویل و بررسی ← پذیرفته‌شده ← بسته.",
            "وضعیت پول: جدا از اجرا پیگیری می‌شود (در انتظار تأمین، تأمین‌شده، آمادهٔ تسویه، واریز تأییدشده، مورد اختلاف).",
            "تغییرات نسخه‌دار: هر تغییر در مبلغ یا مهلت به‌صورت نسخهٔ جدید ثبت می‌شود و تا تأیید، نسخهٔ قبلی معتبر می‌ماند.",
            "اختلاف و توقف ایمنی: اگر رفتار ناامن یا نقض توافق رخ دهد، می‌توانید گزارش محرمانه و توقف فوری ثبت کنید."
        )
    ),
    HelpGuideTopic(
        id = "ai_boundaries",
        category = HelpCategory.TRUST,
        icon = Icons.Rounded.AutoAwesome,
        title = "نقش و مرزهای دستیار هوشمند (AI)",
        subtitle = "کمک به شفاف‌سازی، نه تصمیم‌گیری قطعی",
        summary = "دستیار هوشمند در ورکی صرفاً نقش مشورتی دارد و برای صرفه‌جویی در زمان نگارش و بررسی اولیه استفاده می‌شود.",
        steps = listOf(
            "در ثبت کار: متن خام شما را به عنوان، شرح و معیار پذیرش مرتب‌تر تبدیل می‌کند.",
            "در تحویل کار: نبود فایل یا مغایرت تعداد تحویلی را برای بررسی سریع‌تر یادآوری می‌کند.",
            "در اختلاف: خلاصهٔ بی‌طرفانه‌ای از شواهد و بندهای مرتبط برای بررسی انسانی آماده می‌کند.",
            "خط قرمز: هوش مصنوعی هرگز به‌تنهایی دربارهٔ قیمت نهایی، رد کیفیت، تعلیق حساب یا حق دریافت پول تصمیم نمی‌گیرد."
        )
    ),
    HelpGuideTopic(
        id = "economics_pilot",
        category = HelpCategory.SETTINGS,
        icon = Icons.Rounded.AccountBalanceWallet,
        title = "اقتصاد هر سفارش و تابلوی پایلوت",
        subtitle = "در زیرتب «اقتصاد و پایلوت» داخل پروفایل",
        summary = "ماشین‌حساب اقتصاد واحد نشان می‌دهد پس از کسر پشتیبانی، جذب، پرداخت و ذخیرهٔ جبران چه حاشیه‌ای باقی می‌ماند.",
        steps = listOf(
            "مبلغ سفارش و نرخ کارمزد را تغییر دهید تا نقطهٔ سربه‌سر و نمودار سهم‌ها فوراً محاسبه شوند.",
            "شاخص‌های پایلوت ۶ هفته‌ای (نرخ واگذاری ≥۷۰٪ و تسویهٔ موفق ≥۸۰٪) از روی پرونده‌های واقعی شما به‌روزرسانی می‌شوند.",
            "تاریخچهٔ پیشنهادها/سؤال‌ها/دلایل رد و صف اختلاف‌ها نیز در همین بخش نمایش داده می‌شوند."
        )
    ),
    HelpGuideTopic(
        id = "settings_privacy",
        category = HelpCategory.SETTINGS,
        icon = Icons.Rounded.Settings,
        title = "تنظیمات نمایش، حریم خصوصی و فضای کار",
        subtitle = "محلی روی دستگاه در برابر حساب گوگل",
        summary = "تمام تنظیمات ظاهری، نمایش ارقام، اعلان‌ها و پیش‌فرض‌های کاری فوراً اعمال و به‌صورت محلی ذخیره می‌شوند.",
        steps = listOf(
            "ظاهر و نمایش: انتخاب تم (سیستم/روشن/تیره)، ارقام فارسی یا انگلیسی، نمایش فشردهٔ مبالغ و کاهش انیمیشن.",
            "حریم خصوصی: گزینهٔ «حفظ محدودهٔ تقریبی پیش از توافق» نشانی کار را تا مرحلهٔ «آمادهٔ شروع» مخفی نگه می‌دارد.",
            "فضای کار محلی: بدون ورود به گوگل تمام امکانات محلی فعال‌اند؛ با اتصال حساب گوگل همگام‌سازی ابری پرونده‌ها فعال می‌شود."
        )
    )
)

@Composable
fun HelpGuideScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val c = TaskyarTheme.colors
    val settings = LocalAppSettings.current
    var query by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf(HelpCategory.ALL) }
    var expandedId by remember { mutableStateOf<String?>("overview") }

    BackHandler(onBack = onBack)

    val filteredTopics = remember(query, activeCategory) {
        val q = query.trim()
        TaskyarHelpTopics.filter { topic ->
            val matchCat = activeCategory == HelpCategory.ALL || topic.category == activeCategory
            val matchQuery = q.isBlank() ||
                topic.title.contains(q, ignoreCase = true) ||
                topic.subtitle.contains(q, ignoreCase = true) ||
                topic.summary.contains(q, ignoreCase = true) ||
                topic.steps.any { it.contains(q, ignoreCase = true) }
            matchCat && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Sticky Architectural Top Bar with 2dp Accent Rule ──
        Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(c.accentFg)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = TaskyarSpace.xs, end = TaskyarSpace.lg, top = TaskyarSpace.xs, bottom = TaskyarSpace.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("help_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "راهنمای ورکی",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "مرکز دانش و آموزش گام‌به‌گام قابلیت‌های واقعی",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )
                }
                Text(
                    text = "${settings.toDisplayDigits(TaskyarHelpTopics.size.toString())} موضوع",
                    style = MaterialTheme.typography.labelSmall.tabularNums(),
                    color = c.accentFg
                )
            }
            TaskyarDivider()
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 40.dp)
        ) {
            // ── Full-bleed Knowledge Center Masthead + 2-Column Role Quick-Start Tiles ──
            item(key = "help_masthead", contentType = "masthead") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = TaskyarSpace.lg, vertical = TaskyarSpace.lg),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "شروع سریع با ورکی",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "یک حساب · دو نقش هم‌زمان · سه وضعیت کاملاً مستقل",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleQuickStartTile(
                            icon = Icons.Rounded.BusinessCenter,
                            title = "فضای کارفرما",
                            subtitle = "ثبت کار، خط جریان و تأیید تحویل",
                            accent = c.copperFg,
                            tintBg = c.copperBg,
                            onClick = {
                                activeCategory = HelpCategory.ROLES
                                expandedId = "roles"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        RoleQuickStartTile(
                            icon = Icons.Rounded.Engineering,
                            title = "فضای مجری",
                            subtitle = "کشف کار، کف ساعتی و درآمد خالص",
                            accent = c.accentFg,
                            tintBg = c.accentBg,
                            onClick = {
                                activeCategory = HelpCategory.WORKFLOW
                                expandedId = "discover"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
                TaskyarDivider()
            }

            // ── Open Search & Filter Strip ──
            item(key = "help_search", contentType = "search") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg, vertical = TaskyarSpace.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TaskyarTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = "جست‌وجو در راهنما (تسویه، نقش، AI، حریم خصوصی)...",
                        leadingIcon = Icons.Rounded.Search,
                        trailing = if (query.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = { query = "" },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جست‌وجو")
                                }
                            }
                        } else null,
                        testTag = "help_search_input"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HelpCategory.entries.forEach { cat ->
                            TaskyarFilterPill(
                                label = cat.labelFa,
                                selected = activeCategory == cat,
                                onClick = { activeCategory = cat },
                                testTag = "help_filter_${cat.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            // ── 3-Column Color-Topped Reference Strip (اجرا / پول / اختلاف) ──
            item(key = "status_reference_strip", contentType = "reference") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg)
                        .padding(bottom = TaskyarSpace.md),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "مرجع سریع سه وضعیت مستقل",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusReferenceTile(
                            label = "اجرا",
                            desc = "پیشرفت واقعی فایل یا مراجعه تا بسته شدن.",
                            accent = c.infoFg,
                            tintBg = c.infoBg,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StatusReferenceTile(
                            label = "پول",
                            desc = "تأمین وجه و تسویه؛ جدا از تحویل.",
                            accent = c.successFg,
                            tintBg = c.successBg,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StatusReferenceTile(
                            label = "اختلاف",
                            desc = "گزارش مستقل بدون حذف سابقه.",
                            accent = c.dangerFg,
                            tintBg = c.dangerBg,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
                TaskyarDivider()
            }

            // ── Section Header for Topic Ledger ──
            item(key = "topics_header", contentType = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = TaskyarSpace.lg, end = TaskyarSpace.lg, top = TaskyarSpace.lg, bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (activeCategory == HelpCategory.ALL) "سرفصل‌های راهنما" else activeCategory.labelFa,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${settings.toDisplayDigits(filteredTopics.size.toString())} مورد",
                        style = MaterialTheme.typography.labelSmall.tabularNums(),
                        color = c.textMuted
                    )
                }
            }

            // ── Open Hairline-Divided Numbered Accordion Ledger ──
            if (filteredTopics.isEmpty()) {
                item(key = "help_empty", contentType = "empty") {
                    Box(modifier = Modifier.padding(horizontal = TaskyarSpace.lg, vertical = TaskyarSpace.md)) {
                        EmptyStatePanel(
                            icon = Icons.Rounded.Search,
                            title = "مطلبی با این عبارت پیدا نشد",
                            body = "عبارت ساده‌تری مثل «نقش»، «تسویه» یا «تنظیمات» را جست‌وجو کنید یا فیلتر دسته‌بندی را پاک کنید.",
                            action = {
                                TaskyarSecondaryButton(
                                    text = "نمایش همهٔ موضوعات",
                                    onClick = {
                                        query = ""
                                        activeCategory = HelpCategory.ALL
                                    }
                                )
                            }
                        )
                    }
                }
            } else {
                itemsIndexed(
                    items = filteredTopics,
                    key = { _, topic -> topic.id },
                    contentType = { _, _ -> "topic" }
                ) { index, topic ->
                    val isExpanded = expandedId == topic.id
                    NumberedTopicRow(
                        indexText = settings.toDisplayDigits((index + 1).toString().padStart(2, '0')),
                        topic = topic,
                        expanded = isExpanded,
                        reduceMotion = settings.reduceMotion,
                        onToggle = { expandedId = if (isExpanded) null else topic.id }
                    )
                    TaskyarDivider(modifier = Modifier.padding(horizontal = TaskyarSpace.lg))
                }
            }

            // ── Open Tonal Settings Shortcut Band ──
            item(key = "help_settings_link", contentType = "callout") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = TaskyarSpace.lg)
                        .padding(top = TaskyarSpace.xl),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TaskyarRadius.md))
                            .background(c.accentBg.copy(alpha = 0.55f))
                            .height(IntrinsicSize.Min)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .fillMaxHeight()
                                .background(c.accentFg)
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "نیاز به تغییر پیش‌فرض‌های برنامه دارید؟",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "تم روشن/تیره، ارقام فارسی، نمایش فشردهٔ مبالغ، حریم خصوصی نشانی و کاهش انیمیشن همه در «تنظیمات برنامه» در دسترس‌اند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    TaskyarSecondaryButton(
                        text = "رفتن به تنظیمات برنامه",
                        icon = Icons.Rounded.Settings,
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "help_note", contentType = "footer") {
                Text(
                    text = "تمامی راهنماهای این صفحه بر اساس قابلیت‌های فعال فعلی ورکی (Worki ${settings.toDisplayDigits("1.0")}) تدوین شده‌اند.",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted,
                    modifier = Modifier
                        .padding(horizontal = TaskyarSpace.lg)
                        .padding(top = TaskyarSpace.lg)
                )
            }
        }
    }
}

@Composable
private fun RoleQuickStartTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tintBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = TaskyarTheme.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(TaskyarRadius.md))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(TaskyarRadius.md),
        color = tintBg.copy(alpha = 0.52f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
        }
    }
}

@Composable
private fun StatusReferenceTile(
    label: String,
    desc: String,
    accent: Color,
    tintBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(TaskyarRadius.sm),
        color = tintBg.copy(alpha = 0.55f)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent)
            )
            Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NumberedTopicRow(
    indexText: String,
    topic: HelpGuideTopic,
    expanded: Boolean,
    reduceMotion: Boolean,
    onToggle: () -> Unit
) {
    val c = TaskyarTheme.colors
    val rowBg = if (expanded) c.surfaceMuted.copy(alpha = 0.65f) else Color.Transparent

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = TaskyarSpace.lg, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = indexText,
                style = MaterialTheme.typography.labelLarge.tabularNums().copy(fontWeight = FontWeight.Bold),
                color = if (expanded) c.accentFg else c.textMuted,
                modifier = Modifier.width(24.dp)
            )
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(TaskyarRadius.sm))
                    .background(if (expanded) c.accentBg else c.surfaceMuted),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = topic.icon,
                    contentDescription = null,
                    tint = if (expanded) c.accentFg else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (!topic.badge.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(TaskyarRadius.pill))
                                .background(c.copperBg)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = topic.badge,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = c.copperFg
                            )
                        }
                    }
                }
                Text(
                    text = topic.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "بستن" else "باز کردن",
                tint = c.textMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        if (reduceMotion) {
            if (expanded) {
                TopicExpandedBody(topic = topic)
            }
        } else {
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                TopicExpandedBody(topic = topic)
            }
        }
    }
}

@Composable
private fun TopicExpandedBody(topic: HelpGuideTopic) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = TaskyarSpace.lg + 36.dp, end = TaskyarSpace.lg, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = topic.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            topic.steps.forEachIndexed { idx, step ->
                StepGuideBadgeRow(number = idx + 1, text = step)
            }
        }
    }
}
