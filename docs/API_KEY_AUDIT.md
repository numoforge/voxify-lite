# Embedded API key and credential audit

Audit date: 18 December 2026. Scope: the published source tree of the final
v1.2.4 tree. **No key values are reproduced in this document.** Nothing was
removed, replaced, or disabled; any change needs the maintainer's explicit
approval after the feature impact is known.

## Findings

| Location | Item | Classification |
|---|---|---|
| `innertube/.../InnerTube.kt` (2 occurrences, same value) | `AIza...` literal sent as the `key` query parameter to the InnerTube (`youtubei/v1`) endpoints | Public YouTube/InnerTube **client key**, inherited from upstream |
| `app/.../utils/potoken/PoTokenWebView.kt` (1 occurrence) | `AIza...` literal (`GOOGLE_API_KEY`) used by the PoToken/BotGuard web flow | Public Google client key, inherited from upstream |
| `app/.../utils/potoken/PoTokenWebView.kt` | `REQUEST_KEY` constant for the BotGuard request | Public client request key, inherited from upstream |
| `app/build.gradle.kts` | Signing passwords read from local properties/environment; a literal password only for the local persistent **debug** keystore (the standard Android debug convention) | Not a secret; the debug keystore file itself is not in this repository and must never be published |
| DeepL / Mistral / OpenRouter / OpenAI / Anthropic / xAI / Perplexity / Gemini services | API keys are **user-supplied** through in-app settings; no values are embedded in source | No embedded credential |

No private keys, GitHub/AWS tokens, bearer literals, JWTs, credentialed
URLs, literal cookies, machine paths, or keystore files were found in the
source tree.

## Why the InnerTube literals are public client keys

InnerTube (`youtubei`) is YouTube's undocumented internal API, used by every
official YouTube surface; for YouTube Music the host is `music.youtube.com`
with the `WEB_REMIX` client. Community documentation describes the InnerTube
API key explicitly as a **public, non-rotating key embedded in YouTube's web
pages**, sent as the `?key=...` query parameter, with a different key per
client category (WEB, ANDROID, IOS, TVHTML5, WEB_REMIX). The same key serves
every user of that client category; personal authentication (library,
history, recommendations) comes from the user's own login cookies, not from
this key.

Sources:

- https://github.com/iarchep/meetube/blob/HEAD/docs/INNERTUBE_API.md
- https://github.com/sigma67/ytmusicapi (mirrors the web client; auth via the
  user's own cookies, no developer API key)

Consequences for this fork:

- The literals are Google/YouTube client identifiers already delivered to
  every YouTube Music web session. They are not the maintainer's or the
  upstream project's secret credentials and do not unlock anyone's account.
- They are not registered in any Google Cloud project owned by this fork, so
  the fork **cannot restrict, rotate, delete, or inspect quota** for them.
  Only Google can rotate or revoke them. Usage is not billed to the fork.
- Real risks are different: Google may change or disable a client/key at any
  time (features break), server-side throttling/bot checks (the reason the
  PoToken flow exists), the terms-of-service status of using an undocumented
  API, and false alarms from secret scanners that flag any `AIza...`
  literal.
- Replacing the literal with a self-owned Google Cloud API key is **not** an
  equivalent option: there is no official key for the undocumented InnerTube
  endpoints. Google's general guidance (never embed your own API key in
  source, restrict it, rotate it) applies in full to self-owned keys — of
  which this project embeds none.
  Source: https://support.google.com/googleapi/answer/6310037

## How comparable projects handle this

- InnerTune, Metrolist, and Blazify are public GPL-3.0 YouTube Music clients
  whose public repositories contain the `innertube` module with the same
  embedded client-key approach.
  Source: https://github.com/rajendra7169/blazify
- NewPipe and yt-dlp reportedly no longer send an API key at all;
  requests authenticate via the `context.client` block and client headers,
  and the key is described as optional. That makes key removal a testable
  option, but only if proven per endpoint (including the PoToken flow) not
  to break search/playback.
  Source: https://github.com/iarchep/meetube/blob/HEAD/docs/INNERTUBE_API.md

## Recommendation (approved by the maintainer)

1. Publish as upstream does, documenting in `SECURITY.md` that these
   literals are public YouTube/InnerTube client keys inherited from
   upstream, not project credentials.
2. Add a narrow secret-scanner allowlist for exactly these literals/files so
   they do not become recurring false alarms.
3. Optionally, in a separate, explicitly approved change, test whether the
   key parameter can be omitted (NewPipe/yt-dlp approach) without breaking
   search, playback, or PoToken. Do not change the final v1.2.4 for this.

Approved by the maintainer: publish as upstream, with the SECURITY.md note and the narrow `.gitleaks.toml` allowlist included in this repository. The key itself is unchanged, and the final v1.2.4 app is untouched.
