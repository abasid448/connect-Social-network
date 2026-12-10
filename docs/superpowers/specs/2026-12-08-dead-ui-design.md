# Giving the dead UI a job — design

Date: 2026-12-08 · Status: implemented (device-checked 2026-12-09)

## Goal

Every control in Connect that looks tappable does something, and every screen in the
graph can be reached. Nothing new is added that does not answer a dead control.

Decisions already made:

- **Data:** an in-memory store, seeded with demo data, that resets on restart. Its models
  follow the Ktor server in `../connect-Social-networkServer` (field names from
  `PostResponse`, `ProfileResponse`, `UserResponseItem`, `CommentResponse`,
  `ActivityResponse`, `ChatDto`, `Message`), so connecting the server later means
  replacing the repositories, not the screens. The server is not touched.
- **Messaging:** a real inbox and conversation screen. A post's Send button opens a
  "Send to" sheet.
- **Dead code:** deleted. The app launches through Splash.

## The dead controls and what each will do

| Where | Control | Today | Will do |
|---|---|---|---|
| Feed | Story circle | nothing | Open the story viewer at that person |
| Feed | "Your story" | nothing | No story yet: photo picker, which adds one. Has a story: viewer. The **+** badge always adds one |
| Feed | Author avatar/name | nothing | That person's profile |
| Feed | `⋯` | nothing | Options sheet: Follow/Unfollow, Share, Delete (own posts, after a confirm dialog) |
| Feed | Send | `{}` | "Send to" sheet |
| Feed | "N likes" | nothing | Liked-by list |
| Feed | "View all N comments" | nothing | Post detail |
| Feed | Comment icon | opens detail | Opens detail with the comment field focused |
| Feed | Any post | always the same hardcoded post | The post that was tapped |
| Feed | — | no way into Chat | A paper-plane icon beside the heart opens the inbox |
| Post detail | Author name | `{}` | Profile |
| Post detail | Like / comment / share | `{}` | Toggle like / focus comment field / "Send to" sheet |
| Post detail | "Liked by N" | nothing | Liked-by list |
| Post detail | Comment heart | never toggles | Toggles, count follows |
| Post detail | Comment author | nothing | Profile |
| Post detail | — | no way to comment | Comment field pinned to the bottom, above the keyboard |
| Profile | Pencil | never wired | Edit profile |
| Profile | Followers / Following | nothing | Person list |
| Profile | Posts count | nothing | Scrolls to the first post |
| Profile | GitHub / Instagram / LinkedIn | `{}` | Open the saved link. Own profile, link not set: opens Edit profile. Someone else's: only set links show |
| Profile | Post like / comment / share | `{}` | Same as the feed |
| Profile | Follow (others) | unreachable | Follow/Unfollow, plus a Message button and a back arrow |
| Edit profile | Save ✓ | `{}` | Validate, save, go back |
| Edit profile | Skill chips | random on every recomposition, taps ignored | Toggle, at most 3; the rest dim at 3 |
| Edit profile | Banner / avatar | nothing | Photo picker; a camera badge marks each as tappable |
| Edit profile | Fields | blank | Prefilled with the profile |
| Create post | Image box | `{}` | Photo picker, then shows the picked image |
| Create post | Post | `/*TODO*/` | Needs an image; adds the post, clears the form, switches to Home |
| Search | Field | filters nothing | Filters people by username |
| Search | Row / add-person icon | `{}` | Profile / Follow-Unfollow |
| Activity | Rows | nothing; action re-randomised every recomposition | Like or comment: the post. Follow: the profile |
| Register | Register | valid input goes nowhere | Sets your username and enters the app |
| Graph | Chat, Message, Person list | unreachable or placeholder | Built (below) |
| Graph | Splash | unreachable | Start destination |

## Data layer

New package `data/`:

- `DemoDatabase` (`@Singleton`): every table in one `DemoTables` value held as Compose
  snapshot state, replaced whole on each write: users, follows, posts, comments, likes,
  saved, activities, messages, stories, seen stories. ViewModels read the repositories
  through `derivedStateOf`, so a write recomposes every screen that shows it. It is seeded from
  `DemoData.kt`, the one home for every demo literal: the current feed's three posts
  and five story people, plus a few more people, comments, chats and activities.
- Repositories, `@Singleton`, one per server area. Each joins the tables into the
  server's response shapes:
  - `ProfileRepository`: profile, search, followers, following, follow/unfollow, update
    profile, register.
  - `PostRepository`: feed, profile posts, post, create/delete, like, likes,
    comments, comment like, save.
  - `ActivityRepository`.
  - `ChatRepository`: chats, messages, send text, send post.
  - `StoryRepository`.
- The feed is posts from people you follow, plus your own, as on the server, so
  unfollowing someone takes their posts out of it.
- Counts are derived from the tables: followers, following, posts, likes and comments.
  The profile's 234 / 534 / 65 become the real number of demo followers, following and
  posts.
- **App-only, not on the server:** stories, saved posts, followers/following lists
  (the server has no such routes), a post shared into a chat (server messages are text
  only), and a post timestamp (`PostResponse` has none). Each is marked where it is
  declared.

Models in `domain/models` are replaced by server-shaped ones: `Post`, `Profile`,
`UserItem`, `Comment`, `Activity` (adds `LikedComment`, which the server has), `Chat`,
`Message`, `Skill`, `StoryItem`/`UserStories`.

## Images

Every image is a URL string, as on the server. Demo images are
`android.resource://<package>/<id>` URLs; picked images are the photo picker's
`content://` URIs; a server would supply `http(s)://`. One composable,
`RemoteImage(url, …)`, loads all three with Coil, which is already a dependency (1.3.2).

**Verified:** Coil 1.3.2 loads `android.resource://` and picked `content://` images on
Android 10 (Poco F1) and API 37 (emulator), so it stays. Picked images are held only for
the session, like everything else.

## Navigation

Routes gain arguments. Each argument name is a constant, and each route has a
`createRoute(...)` helper:

- `post_detail_screen/{postId}?focusComment={focusComment}`
- `user_profile_screen/{userId}`: someone else's profile. The Profile tab keeps
  `profile_screen`, so tab matching is unchanged.
- `person_list_screen/{kind}/{subjectId}`: `kind` is followers, following or likes.
  This replaces `PersonalListScreen`.
- `message_screen/{remoteUserId}`
- `story_screen/{userId}`

The bottom bar shows on the four tabs, Chat (as today) and other people's profiles.

## New screens and sheets

- **Story viewer:** full-screen black, with light status-bar icons. Segmented progress
  bars along the top, then avatar, name, time and close. Each item shows for 5s:
  - tap the right two-thirds for the next item, the left third for the previous;
  - press and hold to pause;
  - swipe down, or press close, to dismiss.
  After someone's last item it moves to the next person with stories, and after the
  last person it closes. Viewing an item marks it seen, and the ring turns grey when
  all of that person's items are seen.
- **Inbox** (the existing ChatScreen): conversations newest first, each with avatar,
  name, last message ("You: …" when it's yours, "Sent a post" for a shared post) and
  time. An empty state when there are none.
- **Conversation** (MessageScreen):
  - Toolbar: back, avatar and name; the name opens the profile.
  - Bubbles: yours on the right in `primaryContainer`, theirs on the left in
    `surfaceContainerHigh`. A shared post is a card that opens the post.
  - Composer above the keyboard. Send is disabled while it's blank.
  - No auto-replies.
- **Person list:** titled "Followers", "Following" or "Liked by". Rows use
  `UserProfileItem`: tap opens the profile, and the icon follows or unfollows (hidden
  on your own row).
- **Send-to sheet:** the people you follow plus your chat partners. Each row's Send
  becomes "Sent" once tapped. "More apps" opens Android's share sheet with the
  author and caption as text.
- **Options sheet** (`⋯`): as in the table.

Colours come from `MaterialTheme.colorScheme` / `ConnectTheme.colors`, text from
`MaterialTheme.typography`, and new sizes go in `Dimensions.kt`. Each screen draws its
own top edge behind the status bar.

## Existing behaviour that changes

So that none of it is a surprise:

- Launch shows the splash logo for its 2s animation before Login.
- Profile counts become real and small (see Data layer).
- Times read "2 hours ago" (Android's relative format) instead of "2h ago".
- The profile lists that person's own posts instead of 20 copies of one post.
- `StandardTextField` honours its `singleLine` argument (today it always forces one
  line), and the caption, bio and URL fields get their own limits. Today 25 characters
  caps every field, which cuts a GitHub URL short. The default stays 25, so its test
  holds.
- `ProfileViewModel` stops printing a line on every scroll frame.

## Removed

`StandardBottomNavItem.kt` and `HintGray` (only it read the colour), Connect's own
`presentation/components/LiquidGlass.kt` (`AppleGradeLiquidGlass`, `LiquidGlassCard`,
`NOISE_SHADER`; the tab bar uses the library), `BottomSheetDrawer.kt` (all comments),
the hardcoded `Post` in `Navigation.kt`, and the empty
`ActivityViewModel.timestampToFormattedString`. `ActivityViewModel` becomes the
Activity screen's real ViewModel.

## Edge cases

- A post that no longer exists (deleted, or a stale link in a chat) shows "This post
  isn't available".
- A cancelled photo picker changes nothing.
- A link with no app to open it is ignored. Links without a scheme get `https://`.
- Search with no matches, an empty inbox, an empty person list and a profile with no
  posts each show a one-line empty state.

## Testing

- **JVM unit tests** (`app/src/test`), against the real in-memory repositories:
  - like and unlike change the count;
  - a comment raises the count;
  - follow and unfollow change both users' counts and the feed;
  - a created post shows in the feed and on the profile;
  - a deleted post takes its comments and likes with it;
  - a story is marked seen;
  - the first message to someone creates a chat;
  - register renames you;
  - search filters;
  - Edit profile validation and the 3-skill cap;
  - Create post requires an image;
  - a liked-comment activity resolves to its post.
- **On a device:** tap every row of the table on the emulator, and on the Poco F1 if
  it's connected.

## Found on the device, and fixed

- Returning to a post opened from a comment icon raised the keyboard again. The focus
  argument is now consumed once (`PostDetailViewModel.consumeFocusRequest`).
- "Liked by 0 people", "0 likes" and "0 comments" are hidden at zero, on the feed, in
  post detail, on comments and on profile cards, as "View all" already was.
- Under a minute, times read "Just now" instead of Android's "0 minutes ago".
- Autocorrect is off on link and password fields: the keyboard turned "github.com" into
  "GitHub.com".
- A skill without a bundled logo shows a logo-sized badge with a short name ("Dart",
  "TS", "Py"), not a full-name pill, which ran in under the profile picture. Logos are
  sized as before skills came from the profile, so three fit beside the picture.
- The back arrow on someone else's profile sits on a scrim: a white arrow alone was lost
  on a light banner.
- My own story circle is announced as "Add to your story" (or "Your story"), not "Your
  story's story".

## Out of scope

- Connecting the server.
- Persistence.
- Login validation (Login still enters with any input, as now).
- Double-tap to like.
- Story replies.
- Unread counts.
- Notifications.
