package ir.kidzyland.story.feature.profile

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import ir.kidzyland.domain.models.profile.User
import ir.kidzyland.domain.models.profile.UserType
import ir.kidzyland.domain.models.story.DownloadEntry
import ir.kidzyland.domain.models.story.DownloadEntry.Status
import ir.kidzyland.domain.models.story.LastListenedStory
import ir.kidzyland.domain.models.story.Story
import ir.kidzyland.story.feature.profile.ProfileContract.Confirmation
import ir.kidzyland.story.feature.profile.ProfileContract.State

internal data class ProfilePreviewScenario(val name: String, val state: State)

internal class ProfilePreviewProvider : PreviewParameterProvider<ProfilePreviewScenario> {
    private val child = User(
        ssoId = 1L,
        username = "09120000001",
        name = "مازیار فراهانی",
        avatar = null,
        age = 7,
        gender = null,
        userType = UserType.CHILD,
        isAuthorized = true,
        phoneNumber = "09120000001",
        isCached = false,
    )
    private val parent = User(
        ssoId = 2L,
        username = "09120000002",
        name = "مریم فراهانی",
        avatar = null,
        age = null,
        gender = null,
        userType = UserType.PARENT,
        isAuthorized = false,
        phoneNumber = "09120000002",
        isCached = false,
    )
    private val otherChildren = listOf(
        User(
            ssoId = 3L,
            username = "09120000003",
            name = "آراد فراهانی",
            avatar = null,
            age = 9,
            gender = null,
            userType = UserType.CHILD,
            isAuthorized = true,
            phoneNumber = "09120000003",
            isCached = false,
        ),
        User(
            ssoId = 4L,
            username = "09120000004",
            name = "ترانه فراهانی",
            avatar = null,
            age = 6,
            gender = null,
            userType = UserType.CHILD,
            isAuthorized = true,
            phoneNumber = "09120000004",
            isCached = false,
        ),
    )
    private val favorites = listOf(
        Story(id = 11L, persianName = "قصه مردی که لب نداشت", episode = "قسمت ۱۲"),
        Story(id = 12L, persianName = "شنگول و منگول"),
        Story(id = 14L, persianName = "سفر طولانی گنجشک کوچولو به سرزمین قصه‌ها"),
        Story(id = 13L, persianName = "کدو قلقله‌زن"),
    )
    private val downloads = favorites.map { story ->
        DownloadEntry(
            id = "profile:${child.ssoId}:${story.entityId}",
            entityId = story.entityId,
            title = story.title,
            episode = story.episode,
            status = Status.Completed,
        )
    }
    private val lastListened = LastListenedStory(
        storyId = favorites.first().entityId,
        title = favorites.first().title,
        imageUrl = null,
        playbackPositionMs = 60_000L,
        progress = 0.5f,
    )
    private val empty = State(
        isGuest = false,
        user = child,
        downloadedStories = emptyList(),
        favoriteStories = emptyList(),
        lastListenedStories = emptyList(),
    )
    private val content = empty.copy(
        downloadedStories = downloads,
        favoriteStories = favorites,
        lastListenedStories = listOf(lastListened),
    )
    private val accountsOpen = empty.copy(isChildSelectorExpanded = true, authorizedChildren = otherChildren)

    override val values = sequenceOf(
        ProfilePreviewScenario("مهمان", State(isGuest = true)),
        ProfilePreviewScenario("در انتظار اطلاعات پروفایل", State(isGuest = false)),
        ProfilePreviewScenario("خطای پروفایل", State(isGuest = false, profileError = true)),
        ProfilePreviewScenario("والد با لیست‌های خالی", empty.copy(user = parent)),
        ProfilePreviewScenario("فرزند با لیست‌های خالی", empty),
        ProfilePreviewScenario("بارگذاری اولیه قصه‌ها", State(isGuest = false, user = child)),
        ProfilePreviewScenario(
            "یک دانلود و دو قصه محبوب",
            content.copy(downloadedStories = downloads.take(1), favoriteStories = favorites.take(2)),
        ),
        ProfilePreviewScenario(
            "دو دانلود و یک قصه محبوب",
            content.copy(downloadedStories = downloads.take(2), favoriteStories = favorites.take(1)),
        ),
        ProfilePreviewScenario(
            "سه دانلود و سه قصه محبوب",
            content.copy(downloadedStories = downloads.take(3), favoriteStories = favorites.take(3)),
        ),
        ProfilePreviewScenario("بیش از سه مورد در هر لیست", content),
        ProfilePreviewScenario("دانلودها خالی، محبوب‌ها پر", content.copy(downloadedStories = emptyList())),
        ProfilePreviewScenario("محبوب‌ها خالی، دانلودها پر", content.copy(favoriteStories = emptyList())),
        ProfilePreviewScenario("بارگذاری دانلودها", content.copy(downloadedStories = null)),
        ProfilePreviewScenario("بارگذاری محبوب‌ها", content.copy(favoriteStories = null)),
        ProfilePreviewScenario("خطای دانلودها", content.copy(downloadedStories = null, hasDownloadsError = true)),
        ProfilePreviewScenario("خطای محبوب‌ها", content.copy(favoriteStories = null, hasFavoritesError = true)),
        ProfilePreviewScenario(
            "بارگذاری ادامهٔ شنیدن",
            content.copy(lastListenedStories = null),
        ),
        ProfilePreviewScenario(
            "مخفی بودن ادامهٔ شنیدن",
            content.copy(lastListenedStories = emptyList()),
        ),
        ProfilePreviewScenario(
            "دانلود در صف و در حال پیشرفت",
            empty.copy(
                downloadedStories = listOf(
                    downloads[0].copy(status = Status.Queued),
                    downloads[1].copy(status = Status.Downloading, progress = 45),
                    downloads[2].copy(status = Status.Downloading),
                ),
            ),
        ),
        ProfilePreviewScenario(
            "دانلود متوقف، ناموفق و کامل",
            empty.copy(
                downloadedStories = listOf(
                    downloads[0].copy(status = Status.Paused),
                    downloads[1].copy(status = Status.Failed),
                    downloads[2],
                ),
            ),
        ),
        ProfilePreviewScenario("بارگذاری فرزندان", accountsOpen.copy(authorizedChildren = null)),
        ProfilePreviewScenario("بدون فرزند دیگر", accountsOpen.copy(authorizedChildren = emptyList())),
        ProfilePreviewScenario("انتخاب فرزند", accountsOpen),
        ProfilePreviewScenario("در حال تغییر پروفایل", accountsOpen.copy(accountActionInProgress = true)),
        ProfilePreviewScenario(
            "تأیید تغییر پروفایل",
            accountsOpen.copy(confirmation = Confirmation.SwitchChild(otherChildren.first())),
        ),
        ProfilePreviewScenario("تأیید خروج", empty.copy(confirmation = Confirmation.Logout)),
        ProfilePreviewScenario("در حال خروج", empty.copy(accountActionInProgress = true)),
        ProfilePreviewScenario(
            "تأیید حذف دانلود",
            content.copy(confirmation = Confirmation.Download(downloads.first().id)),
        ),
        ProfilePreviewScenario(
            "تأیید حذف قصه محبوب",
            content.copy(confirmation = Confirmation.Favorite(favorites.first().id)),
        ),
    )

    override fun getDisplayName(index: Int): String = values.elementAt(index).name
}
