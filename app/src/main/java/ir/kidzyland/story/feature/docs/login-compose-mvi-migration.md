# Parande Login migration: Vidzy behavior with Parande UI

This document is the implementation guide for rebuilding Parande Login in Compose + MVI. Use
Vidzy's current Login feature as the presentation and event-flow reference, while keeping
Parande's existing domain/data contracts and the new Parande design.

## Source-of-truth order

When requirements are unclear, use this order:

1. Current migration branch and its shared foundations: `core/ui`, `AppRoute.kt`,
   `ParandeNavigation.kt`, and `app/src/main/AGENTS.md`.
2. New Parande design/Figma for layout, copy hierarchy, spacing, assets, and interaction styling.
3. Vidzy's current `app/.../feature/login/` for Compose + MVI structure and login orchestration.
4. Parande `develop` for deleted behavior, entry points, resource names, and edge cases.

Inspect deleted code without restoring it wholesale:

```shell
rtk git show develop:app/src/main/java/ir/kidzyland/story/viewmodel/LoginViewModel.kt
rtk git show develop:app/src/main/java/ir/kidzyland/story/view/activity/LoginActivity.kt
rtk git grep -n "LoginActivity" develop -- app/src/main/java
```

Do not copy the old Fragment/Data Binding/LiveData UI back into the migration branch. Port its
behavior into Vidzy-style contracts, ViewModels, roots, and pure Compose screens.

### Reference files

Vidzy implementation:

- `app/src/main/java/ir/vidzy/app/feature/login/LoginActivity.kt`
- `app/src/main/java/ir/vidzy/app/feature/login/{phonenumber,otp,selectchild}/`
- `data/src/main/java/ir/vidzy/data/{api,datasource,repository}/`
- `domain/src/main/java/ir/vidzy/domain/usecase/{authentication,profile}/`

Parande behavior and infrastructure:

- current `data/.../AuthApiService.kt`, `AuthRemoteDataSource.kt`, `AuthLocalDataSource.kt`, and
  `AuthRepository.kt`
- current `domain/.../usecases/auth/` and `IAuthRepository.kt`
- deleted `develop:app/.../LoginViewModel.kt`, `LoginActivity.kt`, and Login Fragments

## What already exists in Parande

The UI reset deleted legacy Login Activities, Fragments, adapters, layouts, drawables, and
`LoginViewModel`. It intentionally retained the working authentication stack:

- Retrofit services, DTOs/bodies, remote/local data sources, repositories, Hilt modules;
- parent and child domain models plus authentication use cases;
- Room user persistence and `StoryPreferences` token storage;
- Firebase Messaging, analytics events, remote config, and generic `Error.toUiText()`;
- shared `MviContract`, `MviViewModel`, `CollectSideEffect`, `UiText`, `Modifier.conditional`,
  `ProvideParandeTheme`, and Parande design-system components;
- Navigation 3 with `AppRoute`, `rememberNavBackStack`, and `NavDisplay`.

Therefore, the Login migration should primarily add presentation code and navigation wiring. Do
not rewrite repositories or API models merely to make them look identical to Vidzy.

## Recommended feature structure

```text
app/src/main/java/ir/kidzyland/story/feature/login/
├── LoginDestination.kt
├── LoginFlowScreen.kt
├── phonenumber/
│   ├── PhoneNumberContract.kt
│   ├── PhoneNumberViewModel.kt
│   └── PhoneNumberScreen.kt
├── otp/
│   ├── OtpContract.kt
│   ├── OtpViewModel.kt
│   ├── OtpScreen.kt
│   └── receiver/
│       ├── OtpRetrieverDelegate.kt
│       └── SmsRetrieverReceiver.kt
├── selectchild/
│   ├── SelectChildContract.kt
│   ├── SelectChildViewModel.kt
│   └── SelectChildScreen.kt
└── component/                  # only Login-specific reusable UI
```

Register one top-level `LoginRoute` in Parande's existing Navigation 3 graph. Inside that entry,
`LoginFlowScreen` can own a small in-memory `LoginDestination` state, mirroring Vidzy's
`LoginActivity` orchestration:

```kotlin
sealed interface LoginDestination {
    data object PhoneNumber : LoginDestination
    data class Otp(val phoneNumber: String) : LoginDestination
    data class SelectChild(val authorizedChildren: List<User>) : LoginDestination
}
```

This keeps app navigation in Navigation 3 without introducing a separate legacy-style Activity or
forcing domain `User` objects into serializable app routes. Keep tokens, OTP values, and child
objects out of persisted routes. If process-death restoration becomes a requirement, reload safe
identifiers instead of serializing credentials.

## End-to-end behavior

### 1. Enter phone number

Vidzy's `PhoneNumberViewModel` is the model:

- load the saved parent mobile number with `GetSavesMobileNumberUseCase`;
- check the Login feature flag with Parande's existing `GetRemoteConfigUseCase` and
  `RemoteConfig.loginEnable`; default to enabled on remote-config failure, matching `develop`;
- accept at most 11 characters;
- validate non-empty, exactly 11 digits, digits only, and prefix `09`;
- prevent duplicate submission while loading;
- invoke Parande's existing `RequestOTPForParentUseCase`;
- on success, emit navigation to OTP and start the 120-second session;
- map failures through `Error.toUiText()` and emit `ShowMessage`.

Vidzy remembers a successful request for the same phone number for 120 seconds, preventing an
unnecessary second request when returning from OTP. Reuse that small monotonic-time guard if the
Parande flow allows back navigation from OTP.

### 2. Request OTP and persist `keyId`

Parande's existing chain must remain authoritative:

```text
PhoneNumberViewModel
  -> RequestOTPForParentUseCase(mobileNumber)
  -> IAuthRepository.requestOTPForParent
  -> AuthRepository
  -> AuthRemoteDataSource
  -> AuthApiService
```

The request body contains a generated `deviceUid` and `mobileNumber`. A successful response returns
`keyId` and `expiresIn`; `AuthRepository` persists `keyId` through `AuthLocalDataSource`. The UI must
not hold or recreate `keyId`.

Parande `develop` used backend `expiresIn` for the countdown. Vidzy currently uses a fixed 120
seconds. Prefer Parande's returned expiry when available, with 120 seconds only as the established
fallback.

### 3. OTP screen

Follow Vidzy's separate `OtpContract` and `OtpViewModel`:

- initialize from the phone number passed by `LoginDestination.Otp`;
- redirect back to phone entry if the number is blank;
- accept digits only and cap input at 6 characters;
- auto-submit when the sixth digit arrives, while retaining an explicit submit action for IME/UI;
- block concurrent confirmation with `isLoading`;
- expose `remainingSeconds`, `isLoading`, and validation state in `State`;
- enable resend only when the timer reaches zero and loading is false;
- resend through the same `RequestOTPForParentUseCase`, reset the timer, clear OTP state, and
  restart SMS listening.

Confirmation uses Parande's existing `VerifyOtpForParentUseCase(code, mobileNumber)`. The data
layer reads the saved `keyId`; the ViewModel must not accept it as an action or route argument.

### 4. Persist the verified parent session

On successful parent OTP verification, Parande already persists:

- current parent `accessToken` and `refreshToken`;
- `parentRefreshToken` for later parent-context operations;
- the parent verification response's `parentIdToken`;
- parent `UserEntity`, including SSO ID and mobile number;
- token expiry time.

This happens in `AuthRepository.verifyOtpForParent()` and `AuthLocalDataSource`; do not duplicate
these writes in a ViewModel. Current Parande child login refreshes `parentRefreshToken` and uses the
fresh response's `idToken`; it does not read the stored `parentIdToken` for that request.

### 5. Resolve parent versus child login

After parent verification, immediately call `GetAuthorizedChildrenUseCase`.

That use case/repository chain:

1. refreshes the saved parent refresh token;
2. uses the resulting parent access token to fetch authorized children;
3. reads the locally active user's SSO ID;
4. filters that SSO ID from the returned children;
5. converts an empty result into `Error.EmptyResult`.

The presentation branch must be:

| Result | Next step |
| --- | --- |
| `Error.EmptyResult` or filtered list size `0` | Parent login is complete |
| Exactly `1` child | Automatically log in that child |
| More than `1` child | Navigate to child selection |
| Any other error | Stop loading and show mapped error |

Do not treat `Error.EmptyResult` as a login failure. In this flow it means the verified parent
remains the active user.

### 6. Child selection and SSO

Use a dedicated `SelectChildContract` and `SelectChildViewModel`. State should hold presentation
models only:

```kotlin
data class AuthorizedChildUiModel(
    val ssoId: Long,
    val name: String,
    val avatar: String?,
)
```

Use `ssoId` as the stable list key and selected identity. Display `name` when non-blank, otherwise
fall back to `username`. A tap only selects; the confirm button calls
`LoginAuthorizedChildUseCase`. Disable selection and submission while loading.

Child login sends:

- `childSSOId`: selected child's SSO identity;
- `mobile`: saved parent phone number;
- `keyId`: saved OTP request key;
- `parentIdToken`: refreshed/current parent identity token;
- `deviceId`: Firebase Messaging token.

Parande's current domain contract requires a non-null `String` device ID; preserve it and pass
`deviceId.orEmpty()` if Firebase has not completed. Vidzy allows null. Both implementations load
FCM asynchronously, so device ID must not block authentication unless the backend contract changes.

On child-login success, Parande's repository saves the child access/refresh tokens, replaces the
local user row with the selected child, and refreshes favourites. Keep this behavior. Vidzy also
updates subscription status in its child-login use case; do not add that to Parande unless its
domain behavior/product requirements call for it.

### 7. Complete Login

Successful parent or child login emits one `FinishLogin` effect. The flow/navigation owner should:

- show the localized success message once;
- remove/replace the Login destination so Back cannot reopen a completed OTP/child screen;
- return to the intended destination or Home according to the entry point;
- preserve any existing "finish current screen after login" behavior when those entry points are
  migrated from `develop`.

Do not keep success as a replayable navigation boolean in `State`.

## API names: similar behavior, different paths

Do not copy Vidzy Retrofit paths into Parande. Current Parande data code remains the source of
truth.

| Purpose | Parande current endpoint | Vidzy current endpoint |
| --- | --- | --- |
| Request parent OTP | `POST api/account/request-for-otp-parent` | `POST api/account/requestForOTPParent` |
| Verify/login parent | `POST api/account/login-parent` | `POST api/account/loginParent` |
| Fetch authorized children | `GET api/account/authorized-children-based-on-token-type` | Same path |
| Login authorized child | `POST api/account/login-authorized-child` | Same path |
| Refresh parent token | `POST api/account/refresh-token` | `POST api/account/refreshToken` |

Parande fetches children through `AuthApiService`; Vidzy places the method in `ProfileApiService`.
This package placement is not a reason to move Parande code during UI migration.

Vidzy also sends a global `ssoId` request header. Parande currently does not. Do not add that header
based only on Vidzy similarity; Parande's SSO ID is currently used in child-login bodies and local
user identity.

## MVI contracts

Use the shared Parande `MviViewModel` and the established trio for every screen:

```kotlin
object PhoneNumberContract {
    data class State(
        val phoneNumber: String = "",
        val errorLabel: UiText? = null,
        val isLoading: Boolean = false,
        val isSubmitEnabled: Boolean = false,
        val isLoginEnabled: Boolean? = null,
    )

    sealed interface Action {
        data class PhoneNumberChanged(val phoneNumber: String) : Action
        data object SubmitClicked : Action
        data object BackClicked : Action
    }

    sealed interface Effect {
        data class NavigateToOtp(val phoneNumber: String) : Effect
        data object NavigateBack : Effect
        data class ShowMessage(val message: UiText) : Effect
    }
}
```

Rules:

- `State` owns durable input, selection, timer, loading, validation, and dialog visibility.
- `Action` is the only UI entry point; use event names such as `SubmitClicked`, not `OnSubmit`.
- `Effect` owns navigation, messages, SMS-listener start, and completion.
- ViewModels depend on use cases, never repositories/data sources or Android navigation classes.
- Root composables use `hiltViewModel()`, `collectAsStateWithLifecycle()`, and
  `CollectSideEffect`.
- Private pure screens receive only `state` and `onAction` and are the preview targets.
- Host arguments enter through one keyed `LaunchedEffect`, such as
  `InitializeOtpSession(phoneNumber)`.
- Guard every network submit/resend/child-login action against duplicate taps while loading.

## SMS Retriever ownership

Keep the SMS receiver outside the ViewModel. Follow Vidzy's `OtpRetrieverDelegate` pattern:

- the flow/platform owner starts and stops `SmsRetriever`;
- received six-digit codes enter Compose through `Flow<String>`;
- `OtpScreenRoot` converts each code into `OtpCodeChanged`;
- receiver registration uses `Context.RECEIVER_EXPORTED` on Android 13+ and is always unregistered;
- timeout/error stops the receiver without turning SMS retrieval into an authentication failure.

The UI reset removed Parande's old Java `SMSReceiver` and the app no longer declares the
`libs.play.services.auth` dependency. The version-catalog alias still exists. Restore that existing
alias only when implementing SMS Retriever; do not hardcode a dependency version.

## Analytics and feature flag

Preserve the events used by both apps:

- `StartLogin(LoginType.MANUAL)` when the user starts the Login journey;
- `RequestOtp` after a successful OTP request;
- `VerifyOtp` after successful parent verification;
- `SelectChild(SourceScreens.LOGIN)` when a child is selected;
- `LoginResult(userType, isSuccess, errorMessage)` for parent/child completion.

Do not send success before token/user persistence completes. For failed child login, include the
domain error message as current code does.

Parande `develop` checked `RemoteConfig.loginEnable` inside Login and also at entry points. Preserve
both protections as entry points are migrated. A disabled flag should exit/redirect through a
one-time effect or navigation callback, not remain as a repeated composable side effect.

## Parande UI implementation

Reuse the current design system before adding components:

- `ParandeInput` / `ParandeTextField` for phone and OTP presentation when their APIs satisfy the
  required editable behavior;
- `ParandeButton` and `ParandeIconButton` for actions;
- `ParandeAppBar` for back/edit navigation;
- `ParandeAvatar`, `UserBadge`, or the selection mechanics from `ParandeProfileSelector` for child
  identity;
- `ParandeDialog`, `ParandeLinearProgress`, `ParandeTheme`, and `Modifier.conditional` as needed.

Do not force a non-editable component into an editable use case. If the new design requires input
behavior missing from `core/ui`, extend or add the smallest generic Parande component there, then
use it from Login.

The old Login strings and UI assets were deleted. Add only resources required by the new design.
When copy is unspecified, recover the relevant string from `develop`; do not restore all legacy
layouts/drawables. ViewModels use `UiText.StringResource`; composables use `stringResource()`.

Each pure screen needs Parande-themed previews for its meaningful states: normal, validation error,
loading, resend enabled, and child selected. Previews must not resolve Hilt, Firebase, navigation,
or runtime configuration.

## Legacy Parande behavior requiring an explicit decision

Parande `develop` opened with a Login-information page and exposed About Us and Privacy Policy
inside the Login flow. Vidzy's current Login begins directly at phone entry and does not include
those destinations.

If the new Parande design specifies them, migrate them as Compose destinations. If the design is
silent, preserve the `develop` behavior as requested, but keep informational content separate from
phone/OTP/child authentication ViewModels. Do not silently drop or silently invent these screens.

## Do / don't

Do:

- copy Vidzy's three-screen MVI separation and event flow;
- keep Parande's exact use cases, persistence, endpoint paths, and Navigation 3 foundation;
- use parent tokens for authorized-child discovery/login and child SSO ID for selection;
- treat zero children as successful parent login and one child as automatic child login;
- recover unclear behavior from `develop` with `git show`/`git grep`;
- verify phone, OTP, zero/one/many-child, error, resend, Back, and feature-disabled paths.

Don't:

- restore the deleted XML/Fragment/Data Binding presentation layer;
- create one large replacement `LoginViewModel` like the legacy implementation;
- pass `keyId`, tokens, or credentials through Compose state or navigation routes;
- copy Vidzy endpoint spelling, global `ssoId` header, or subscription sync into Parande blindly;
- perform repository persistence in ViewModels;
- let asynchronous Firebase token retrieval block Login;
- mix the visual redesign with unrelated domain/data refactors.

## Minimum verification for implementation

- Unit-test phone and OTP validation, resend timing, duplicate-submit guards, and effect routing.
- Unit-test zero, one, and multiple authorized-child results, including `Error.EmptyResult`.
- Unit-test child selection by SSO ID and failure state reset.
- Preview each pure screen without Hilt/runtime dependencies.
- Run focused app compilation first, then the relevant unit tests and `git diff --check`.
- Manually verify SMS autofill/receiver cleanup and Navigation 3 Back behavior on a device or
  emulator; Gradle compilation cannot prove either lifecycle path.
